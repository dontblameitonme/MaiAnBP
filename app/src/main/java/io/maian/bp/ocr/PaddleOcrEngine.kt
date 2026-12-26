package io.maian.bp.ocr

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.FloatBuffer
import java.util.ArrayDeque
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Pure-Kotlin ONNX Runtime engine running standard PaddleOCR PP-OCRv4 Mobile
 * detection (ch_PP-OCRv4_det_infer.onnx) and recognition (ch_PP-OCRv4_rec_infer.onnx)
 * completely offline on arm64-v8a without OpenCV native bloat.
 */
class PaddleOcrEngine(private val context: Context) {
    private val mutex = Mutex()
    private var env: OrtEnvironment? = null
    private var detSession: OrtSession? = null
    private var recSession: OrtSession? = null
    private var keys: List<String> = emptyList()

    private data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int, val score: Float)

    private fun ensureModelFile(assetName: String): File {
        val dir = File(context.filesDir, "ocr").apply { mkdirs() }
        val target = File(dir, assetName)
        if (!target.exists() || target.length() == 0L) {
            val tmp = File(dir, "$assetName.tmp")
            context.assets.open("ocr/$assetName").use { input ->
                tmp.outputStream().use { out -> input.copyTo(out) }
            }
            if (target.exists()) target.delete()
            tmp.renameTo(target)
        }
        return target
    }

    private fun ensureInitialized() {
        if (detSession != null && recSession != null && keys.isNotEmpty()) return
        val ortEnv = OrtEnvironment.getEnvironment()
        val detFile = ensureModelFile(DET_MODEL)
        val recFile = ensureModelFile(REC_MODEL)
        val opts = OrtSession.SessionOptions().apply {
            setIntraOpNumThreads(Runtime.getRuntime().availableProcessors().coerceIn(2, 4))
            setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
        }
        val keyLines = context.assets.open("ocr/$KEYS_FILE").bufferedReader(Charsets.UTF_8).use {
            it.readLines()
        }
        // Index 0 = CTC blank, 1..N = dictionary keys, N+1 = space (total 6625 for PP-OCRv4)
        keys = buildList(keyLines.size + 2) {
            add("")
            addAll(keyLines)
            add(" ")
        }
        env = ortEnv
        detSession = ortEnv.createSession(detFile.absolutePath, opts)
        recSession = ortEnv.createSession(recFile.absolutePath, opts)
    }

    suspend fun recognize(source: Bitmap): BpOcrResult = withContext(Dispatchers.Default) {
        mutex.withLock {
            ensureInitialized()
            val detBoxes = runDetection(source)
            val lines = ArrayList<OcrLine>(detBoxes.size)
            for (box in detBoxes) {
                val cw = (box.right - box.left).coerceAtLeast(1)
                val ch = (box.bottom - box.top).coerceAtLeast(1)
                val crop = Bitmap.createBitmap(
                    source,
                    box.left.coerceIn(0, source.width - 1),
                    box.top.coerceIn(0, source.height - 1),
                    cw.coerceAtMost(source.width - box.left.coerceIn(0, source.width - 1)),
                    ch.coerceAtMost(source.height - box.top.coerceIn(0, source.height - 1))
                )
                val (text, conf) = runRecognition(crop)
                if (crop !== source) crop.recycle()
                val trimmed = text.trim()
                if (trimmed.isNotEmpty()) {
                    lines.add(
                        OcrLine(
                            text = trimmed,
                            confidence = conf,
                            left = box.left.toFloat(),
                            top = box.top.toFloat(),
                            right = box.right.toFloat(),
                            bottom = box.bottom.toFloat()
                        )
                    )
                }
            }
            val sorted = lines.sortedWith(compareBy({ (it.top / 28f).toInt() }, { it.left }))
            BpReadingParser.parse(sorted, engineLabel = "PaddleOCR PP-OCRv4 Mobile", usedApi = false)
        }
    }

    private fun runDetection(bitmap: Bitmap): List<Box> {
        val ortEnv = env ?: return emptyList()
        val session = detSession ?: return emptyList()

        val maxSide = 736f
        val scale = min(1f, maxSide / max(bitmap.width, bitmap.height).toFloat())
        val dstW = max(32, (ceil((bitmap.width * scale) / 32.0).toInt() * 32))
        val dstH = max(32, (ceil((bitmap.height * scale) / 32.0).toInt() * 32))
        val scaled = Bitmap.createScaledBitmap(bitmap, dstW, dstH, true)

        val pixels = IntArray(dstW * dstH)
        scaled.getPixels(pixels, 0, dstW, 0, 0, dstW, dstH)
        if (scaled !== bitmap) scaled.recycle()

        val mean = floatArrayOf(0.485f, 0.456f, 0.406f)
        val std = floatArrayOf(0.229f, 0.224f, 0.225f)
        val plane = dstW * dstH
        val data = FloatArray(3 * plane)
        for (i in 0 until plane) {
            val px = pixels[i]
            val r = Color.red(px) / 255f
            val g = Color.green(px) / 255f
            val b = Color.blue(px) / 255f
            data[i] = (r - mean[0]) / std[0]
            data[plane + i] = (g - mean[1]) / std[1]
            data[2 * plane + i] = (b - mean[2]) / std[2]
        }

        val inputName = session.inputNames.firstOrNull() ?: "x"
        val tensor = OnnxTensor.createTensor(
            ortEnv,
            FloatBuffer.wrap(data),
            longArrayOf(1L, 3L, dstH.toLong(), dstW.toLong())
        )
        val boxes = tensor.use {
            session.run(mapOf(inputName to it)).use { output ->
                @Suppress("UNCHECKED_CAST")
                val raw = output[0].value as Array<Array<Array<FloatArray>>>
                extractBoxes(raw[0][0], dstW, dstH, bitmap.width, bitmap.height)
            }
        }
        return boxes
    }

    private fun extractBoxes(
        probMap: Array<FloatArray>,
        mapW: Int,
        mapH: Int,
        origW: Int,
        origH: Int
    ): List<Box> {
        val threshold = 0.30f
        val boxScoreThresh = 0.50f
        val visited = BooleanArray(mapW * mapH)
        val queue = ArrayDeque<Int>()
        val result = ArrayList<Box>()
        val scaleX = origW.toFloat() / mapW.toFloat()
        val scaleY = origH.toFloat() / mapH.toFloat()

        for (y in 0 until mapH) {
            val row = probMap[y]
            for (x in 0 until mapW) {
                val startIdx = y * mapW + x
                if (visited[startIdx] || row[x] < threshold) continue

                visited[startIdx] = true
                queue.clear()
                queue.add(startIdx)
                var minX = x
                var maxX = x
                var minY = y
                var maxY = y
                var sumProb = 0f
                var area = 0

                while (queue.isNotEmpty()) {
                    val cur = queue.removeFirst()
                    val cy = cur / mapW
                    val cx = cur % mapW
                    sumProb += probMap[cy][cx]
                    area++
                    if (cx < minX) minX = cx
                    if (cx > maxX) maxX = cx
                    if (cy < minY) minY = cy
                    if (cy > maxY) maxY = cy

                    if (cx > 0) {
                        val n = cur - 1
                        if (!visited[n] && probMap[cy][cx - 1] >= threshold) {
                            visited[n] = true; queue.add(n)
                        }
                    }
                    if (cx + 1 < mapW) {
                        val n = cur + 1
                        if (!visited[n] && probMap[cy][cx + 1] >= threshold) {
                            visited[n] = true; queue.add(n)
                        }
                    }
                    if (cy > 0) {
                        val n = cur - mapW
                        if (!visited[n] && probMap[cy - 1][cx] >= threshold) {
                            visited[n] = true; queue.add(n)
                        }
                    }
                    if (cy + 1 < mapH) {
                        val n = cur + mapW
                        if (!visited[n] && probMap[cy + 1][cx] >= threshold) {
                            visited[n] = true; queue.add(n)
                        }
                    }
                }

                val bw = maxX - minX + 1
                val bh = maxY - minY + 1
                val meanScore = sumProb / max(area, 1)
                if (area < 16 || bw < 6 || bh < 6 || meanScore < boxScoreThresh) continue

                // DBNet unclip expansion approximating polygon unclip ratio ~1.5
                val pad = (min(bw, bh) * 0.45f).roundToInt().coerceAtLeast(3)
                val l = ((minX - pad) * scaleX).roundToInt().coerceIn(0, origW - 1)
                val t = ((minY - pad) * scaleY).roundToInt().coerceIn(0, origH - 1)
                val r = ((maxX + pad + 1) * scaleX).roundToInt().coerceIn(l + 1, origW)
                val b = ((maxY + pad + 1) * scaleY).roundToInt().coerceIn(t + 1, origH)
                result.add(Box(l, t, r, b, meanScore))
            }
        }
        return result.sortedWith(compareBy({ it.top }, { it.left })).take(28)
    }

    private fun runRecognition(crop: Bitmap): Pair<String, Float> {
        val ortEnv = env ?: return "" to 0f
        val session = recSession ?: return "" to 0f

        val targetH = 48
        val ratio = crop.width.toFloat() / max(crop.height, 1).toFloat()
        val targetW = (targetH * ratio).roundToInt().coerceIn(32, 640)
        val scaled = Bitmap.createScaledBitmap(crop, targetW, targetH, true)
        val pixels = IntArray(targetW * targetH)
        scaled.getPixels(pixels, 0, targetW, 0, 0, targetW, targetH)
        if (scaled !== crop) scaled.recycle()

        val plane = targetW * targetH
        val data = FloatArray(3 * plane)
        for (i in 0 until plane) {
            val px = pixels[i]
            // PP-OCR rec normalization: (v/255 - 0.5) / 0.5 (BGR/RGB close enough for monochrome LCD; keep RGB)
            data[i] = (Color.red(px) / 255f - 0.5f) / 0.5f
            data[plane + i] = (Color.green(px) / 255f - 0.5f) / 0.5f
            data[2 * plane + i] = (Color.blue(px) / 255f - 0.5f) / 0.5f
        }

        val inputName = session.inputNames.firstOrNull() ?: "x"
        val tensor = OnnxTensor.createTensor(
            ortEnv,
            FloatBuffer.wrap(data),
            longArrayOf(1L, 3L, targetH.toLong(), targetW.toLong())
        )
        return tensor.use {
            session.run(mapOf(inputName to it)).use { output ->
                @Suppress("UNCHECKED_CAST")
                val probs = output[0].value as Array<Array<FloatArray>>
                decodeCtc(probs[0])
            }
        }
    }

    private fun decodeCtc(seq: Array<FloatArray>): Pair<String, Float> {
        val sb = StringBuilder()
        var prevIdx = -1
        var confSum = 0f
        var count = 0
        for (step in seq) {
            var bestIdx = 0
            var bestProb = step[0]
            for (c in 1 until step.size) {
                if (step[c] > bestProb) {
                    bestProb = step[c]
                    bestIdx = c
                }
            }
            if (bestIdx != 0 && bestIdx != prevIdx && bestIdx < keys.size) {
                sb.append(keys[bestIdx])
                confSum += bestProb
                count++
            }
            prevIdx = bestIdx
        }
        val avgConf = if (count == 0) 0f else confSum / count
        return sb.toString() to avgConf
    }

    fun close() {
        detSession?.close()
        recSession?.close()
        detSession = null
        recSession = null
    }

    companion object {
        const val DET_MODEL = "ch_PP-OCRv4_det_infer.onnx"
        const val REC_MODEL = "ch_PP-OCRv4_rec_infer.onnx"
        const val KEYS_FILE = "ppocr_keys_v1.txt"
    }
}
