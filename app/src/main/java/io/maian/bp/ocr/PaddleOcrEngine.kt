package io.maian.bp.ocr

import ai.onnxruntime.OnnxJavaType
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
import java.nio.ByteBuffer
import java.nio.FloatBuffer
import java.util.ArrayDeque
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * 3-stage offline blood pressure monitor OCR engine (no OpenCV required):
 * 1. Morphological 7-segment gap bridging + auto dark-OLED inversion + PP-OCRv4 Mobile DBNet row detection
 * 2. DigitNet v2 (MIT, 41 KB, trained on 150k BP monitor 7-seg digits) per-digit classification via Otsu + vertical slicing
 * 3. PP-OCRv4 Mobile recognition fallback for labels (SYS/DIA/PUL) and printed non-7-seg displays
 */
class PaddleOcrEngine(private val context: Context) {
    private val mutex = Mutex()
    private var env: OrtEnvironment? = null
    private var detSession: OrtSession? = null
    private var recSession: OrtSession? = null
    private var digitNetSession: OrtSession? = null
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
        if (detSession != null && recSession != null && digitNetSession != null && keys.isNotEmpty()) return
        val ortEnv = OrtEnvironment.getEnvironment()
        val opts = OrtSession.SessionOptions().apply {
            setIntraOpNumThreads(Runtime.getRuntime().availableProcessors().coerceIn(2, 4))
            setOptimizationLevel(OrtSession.SessionOptions.OptLevel.ALL_OPT)
        }
        val keyLines = context.assets.open("ocr/$KEYS_FILE").bufferedReader(Charsets.UTF_8).use {
            it.readLines()
        }
        keys = buildList(keyLines.size + 2) {
            add("")
            addAll(keyLines)
            add(" ")
        }
        env = ortEnv
        detSession = ortEnv.createSession(ensureModelFile(DET_MODEL).absolutePath, opts)
        recSession = ortEnv.createSession(ensureModelFile(REC_MODEL).absolutePath, opts)
        digitNetSession = ortEnv.createSession(ensureModelFile(DIGITNET_MODEL).absolutePath, opts)
    }

    suspend fun recognize(source: Bitmap): BpOcrResult = withContext(Dispatchers.Default) {
        mutex.withLock {
            ensureInitialized()
            // Downscale very large photos for speed and consistent kernel sizing
            val maxWorkSide = 1280f
            val workScale = min(1f, maxWorkSide / max(source.width, source.height).toFloat())
            val workBmp = if (workScale < 1f) {
                Bitmap.createScaledBitmap(
                    source,
                    (source.width * workScale).roundToInt().coerceAtLeast(1),
                    (source.height * workScale).roundToInt().coerceAtLeast(1),
                    true
                )
            } else source

            try {
                val w = workBmp.width
                val h = workBmp.height
                val pixels = IntArray(w * h)
                workBmp.getPixels(pixels, 0, w, 0, 0, w, h)
                val gray = IntArray(w * h) { i ->
                    val px = pixels[i]
                    ((Color.red(px) * 299 + Color.green(px) * 587 + Color.blue(px) * 114) / 1000)
                }
                val darkBg = detectDarkBackground(gray, w, h)

                // Pass 1: morphologically bridged 7-seg image for DBNet + DigitNet v2 + PP-OCRv4 fallback
                val bridgedBmp = buildBridgedBitmap(gray, w, h, darkBg)
                val pass1 = runPass(workBmp, bridgedBmp, gray, w, h, darkBg, "PP-OCRv4 + DigitNet v2")
                bridgedBmp.recycle()

                if (pass1.isComplete && pass1.confidence >= 0.78f) return@withLock pass1

                // Pass 2: raw unbridged image (helps crisp printed/LED screens or tight digits)
                val pass2 = runPass(workBmp, workBmp, gray, w, h, darkBg, "PP-OCRv4 + DigitNet v2")
                pickBetter(pass1, pass2)
            } finally {
                if (workBmp !== source) workBmp.recycle()
            }
        }
    }

    private fun pickBetter(a: BpOcrResult, b: BpOcrResult): BpOcrResult {
        val countA = listOf(a.systolic, a.diastolic, a.pulse).count { it != null }
        val countB = listOf(b.systolic, b.diastolic, b.pulse).count { it != null }
        return when {
            countB > countA -> b
            countA > countB -> a
            b.confidence > a.confidence -> b
            else -> a
        }
    }

    private fun runPass(
        origBmp: Bitmap,
        detBmp: Bitmap,
        origGray: IntArray,
        w: Int,
        h: Int,
        darkBg: Boolean,
        label: String
    ): BpOcrResult {
        val detBoxes = mergeHorizontalBoxes(runDetection(detBmp))
        val lines = ArrayList<OcrLine>(detBoxes.size)
        for (box in detBoxes) {
            val dnRes = readRowWithDigitNet(origGray, w, h, box, darkBg)
            if (dnRes != null && dnRes.first.length in 1..3 && dnRes.second >= 0.56f) {
                lines.add(
                    OcrLine(
                        text = dnRes.first,
                        confidence = dnRes.second,
                        left = box.left.toFloat(),
                        top = box.top.toFloat(),
                        right = box.right.toFloat(),
                        bottom = box.bottom.toFloat()
                    )
                )
            } else {
                val cw = (box.right - box.left).coerceAtLeast(1)
                val ch = (box.bottom - box.top).coerceAtLeast(1)
                val crop = Bitmap.createBitmap(
                    origBmp,
                    box.left.coerceIn(0, origBmp.width - 1),
                    box.top.coerceIn(0, origBmp.height - 1),
                    cw.coerceAtMost(origBmp.width - box.left.coerceIn(0, origBmp.width - 1)),
                    ch.coerceAtMost(origBmp.height - box.top.coerceIn(0, origBmp.height - 1))
                )
                val (text, conf) = runRecognitionWithPadding(crop)
                if (crop !== origBmp) crop.recycle()
                val trimmed = text.trim()
                if (trimmed.isNotEmpty() && conf >= 0.35f) {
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
        }
        val sorted = lines.sortedWith(compareBy({ (it.top / 32f).toInt() }, { it.left }))
        return BpReadingParser.parse(sorted, engineLabel = label, usedApi = false)
    }

    private fun detectDarkBackground(gray: IntArray, w: Int, h: Int): Boolean {
        val hist = IntArray(256)
        var total = 0
        val y0 = h / 5; val y1 = (h * 4) / 5
        val x0 = w / 5; val x1 = (w * 4) / 5
        for (y in y0 until y1 step 2) {
            val rowOff = y * w
            for (x in x0 until x1 step 2) {
                hist[gray[rowOff + x]]++
                total++
            }
        }
        var acc = 0
        var med = 128
        for (v in 0..255) {
            acc += hist[v]
            if (acc >= total / 2) { med = v; break }
        }
        return med < 105
    }

    /**
     * Bridges thin 7-segment LCD gaps via fast separable min/max morphological filter
     * and stretches contrast to [2%, 98%]. Inverts dark-OLED displays to dark-on-light.
     */
    private fun buildBridgedBitmap(gray: IntArray, w: Int, h: Int, darkBg: Boolean): Bitmap {
        val radius = max(1, (min(w, h) * 0.0045f).roundToInt()).coerceAtMost(5)
        val tmp = IntArray(w * h)
        val morphed = IntArray(w * h)

        // Horizontal pass (dilate bright for darkBg, erode dark for light LCD)
        for (y in 0 until h) {
            val off = y * w
            for (x in 0 until w) {
                var best = gray[off + x]
                val l = max(0, x - radius)
                val r = min(w - 1, x + radius)
                for (nx in l..r) {
                    val v = gray[off + nx]
                    best = if (darkBg) max(best, v) else min(best, v)
                }
                tmp[off + x] = best
            }
        }
        // Vertical pass
        for (y in 0 until h) {
            val t = max(0, y - radius)
            val b = min(h - 1, y + radius)
            val off = y * w
            for (x in 0 until w) {
                var best = tmp[off + x]
                for (ny in t..b) {
                    val v = tmp[ny * w + x]
                    best = if (darkBg) max(best, v) else min(best, v)
                }
                morphed[off + x] = if (darkBg) 255 - best else best
            }
        }

        // Percentile [2%, 98%] contrast stretch
        val hist = IntArray(256)
        for (v in morphed) hist[v]++
        val lowTarget = (w * h * 0.02).toInt()
        val highTarget = (w * h * 0.98).toInt()
        var p2 = 0; var p98 = 255; var acc = 0
        for (i in 0..255) {
            acc += hist[i]
            if (acc >= lowTarget) { p2 = i; break }
        }
        acc = 0
        for (i in 0..255) {
            acc += hist[i]
            if (acc >= highTarget) { p98 = i; break }
        }
        val span = (p98 - p2).coerceAtLeast(1)
        val outPixels = IntArray(w * h) { i ->
            val v = if (p98 - p2 > 15) ((morphed[i] - p2) * 255 / span).coerceIn(0, 255) else morphed[i]
            Color.rgb(v, v, v)
        }
        return Bitmap.createBitmap(outPixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun mergeHorizontalBoxes(rawBoxes: List<Box>): List<Box> {
        val boxes = rawBoxes.toMutableList()
        var changed = true
        while (changed) {
            changed = false
            boxes.sortWith(compareBy({ it.top }, { it.left }))
            val merged = ArrayList<Box>(boxes.size)
            val used = BooleanArray(boxes.size)
            for (i in boxes.indices) {
                if (used[i]) continue
                var a = boxes[i]
                used[i] = true
                for (j in i + 1 until boxes.size) {
                    if (used[j]) continue
                    val b = boxes[j]
                    val ha = (a.bottom - a.top).coerceAtLeast(1)
                    val hb = (b.bottom - b.top).coerceAtLeast(1)
                    val ovY = min(a.bottom, b.bottom) - max(a.top, b.top)
                    val gapX = max(0, max(a.left, b.left) - min(a.right, b.right))
                    val similarH = max(ha, hb).toFloat() <= 1.9f * min(ha, hb).toFloat()
                    if (ovY > 0.35f * min(ha, hb) && similarH && gapX <= 0.85f * max(ha, hb)) {
                        a = Box(
                            left = min(a.left, b.left),
                            top = min(a.top, b.top),
                            right = max(a.right, b.right),
                            bottom = max(a.bottom, b.bottom),
                            score = max(a.score, b.score)
                        )
                        used[j] = true
                        changed = true
                    }
                }
                merged.add(a)
            }
            boxes.clear()
            boxes.addAll(merged)
        }
        return boxes
    }

    /**
     * Classifies a detected row box using DigitNet v2 (MIT, 41 KB, uint8 [N,1,32,24] -> [N,11]).
     * Returns null if row contains non-digit text (e.g., SYS/DIA/PUL labels).
     */
    private fun readRowWithDigitNet(
        gray: IntArray,
        imgW: Int,
        imgH: Int,
        box: Box,
        darkBg: Boolean
    ): Pair<String, Float>? {
        val ortEnv = env ?: return null
        val session = digitNetSession ?: return null

        val l = box.left.coerceIn(0, imgW - 1)
        val t = box.top.coerceIn(0, imgH - 1)
        val r = box.right.coerceIn(l + 1, imgW)
        val b = box.bottom.coerceIn(t + 1, imgH)
        val cw = r - l
        val ch = b - t
        if (cw < 12 || ch < 12) return null

        val crop = IntArray(cw * ch) { idx ->
            val x = idx % cw
            val y = idx / cw
            val v = gray[(t + y) * imgW + (l + x)]
            if (darkBg) 255 - v else v
        }
        val thresh = otsuThreshold(crop)
        val colCounts = IntArray(cw)
        for (y in 0 until ch) {
            val rowOff = y * cw
            for (x in 0 until cw) {
                if (crop[rowOff + x] <= thresh) colCounts[x]++
            }
        }

        val minColHits = max(1, (ch * 0.05f).roundToInt())
        val minColWidth = max(3, (ch * 0.06f).roundToInt())
        val cols = ArrayList<Pair<Int, Int>>()
        var inCol = false
        var startX = 0
        for (x in 0 until cw) {
            if (colCounts[x] >= minColHits && !inCol) {
                inCol = true; startX = x
            } else if (colCounts[x] < minColHits && inCol) {
                inCol = false
                if (x - startX >= minColWidth) cols.add(startX to x)
            }
        }
        if (inCol && cw - startX >= minColWidth) cols.add(startX to cw)
        if (cols.isEmpty() || cols.size > 6) return null

        val patches = ArrayList<ByteArray>(cols.size)
        for ((c0, c1) in cols) {
            var minY = ch
            var maxY = -1
            for (y in 0 until ch) {
                val off = y * cw
                for (x in c0 until c1) {
                    if (crop[off + x] <= thresh) {
                        if (y < minY) minY = y
                        if (y > maxY) maxY = y
                        break
                    }
                }
            }
            if (maxY < minY) continue
            val dh = maxY - minY + 1
            if (dh < ch * 0.45f) continue
            val pad = max(2, (dh * 0.05f).roundToInt())
            val pl = max(0, c0 - pad)
            val pr = min(cw, c1 + pad)
            val pt = max(0, minY - pad)
            val pb = min(ch, maxY + 1 + pad)
            val patch = buildDigitPatch(crop, cw, pl, pt, pr - pl, pb - pt) ?: continue
            patches.add(patch)
        }
        if (patches.isEmpty()) return null

        val n = patches.size
        val buf = ByteBuffer.allocateDirect(n * 32 * 24)
        patches.forEach { buf.put(it) }
        buf.rewind()

        val inputName = session.inputNames.firstOrNull() ?: "ink"
        val tensor = OnnxTensor.createTensor(ortEnv, buf, longArrayOf(n.toLong(), 1L, 32L, 24L), OnnxJavaType.UINT8)
        return tensor.use {
            session.run(mapOf(inputName to it)).use { output ->
                @Suppress("UNCHECKED_CAST")
                val probs = output[0].value as Array<FloatArray>
                val sb = StringBuilder()
                var sumConf = 0f
                for (p in probs) {
                    var bestIdx = 0
                    var bestP = p[0]
                    for (k in 1 until p.size) {
                        if (p[k] > bestP) { bestP = p[k]; bestIdx = k }
                    }
                    if (bestIdx == 10 || bestP < 0.52f) return null
                    sb.append(bestIdx)
                    sumConf += bestP
                }
                sb.toString() to (sumConf / n)
            }
        }
    }

    private fun otsuThreshold(values: IntArray): Int {
        val hist = IntArray(256)
        for (v in values) hist[v]++
        val total = values.size.toFloat()
        var sumAll = 0f
        for (i in 0..255) sumAll += i * hist[i]
        var sumB = 0f
        var wB = 0f
        var maxVar = -1f
        var bestT = 128
        for (t in 0..255) {
            wB += hist[t]
            if (wB == 0f) continue
            val wF = total - wB
            if (wF == 0f) break
            sumB += t * hist[t]
            val mB = sumB / wB
            val mF = (sumAll - sumB) / wF
            val between = wB * wF * (mB - mF) * (mB - mF)
            if (between > maxVar) { maxVar = between; bestT = t }
        }
        return bestT
    }

    /**
     * Maps patch to 32x24 uint8 where 0 = background, 255 = darkest ink (DigitNet v2 contract).
     */
    private fun buildDigitPatch(src: IntArray, srcStride: Int, x0: Int, y0: Int, w: Int, h: Int): ByteArray? {
        if (w < 2 || h < 2) return null
        val hist = IntArray(256)
        for (y in 0 until h) {
            val off = (y0 + y) * srcStride + x0
            for (x in 0 until w) hist[src[off + x]]++
        }
        val n = w * h
        var p4 = 0; var p96 = 255; var acc = 0
        for (i in 0..255) { acc += hist[i]; if (acc >= n * 0.04) { p4 = i; break } }
        acc = 0
        for (i in 0..255) { acc += hist[i]; if (acc >= n * 0.96) { p96 = i; break } }
        val span = (p96 - p4).toFloat()
        if (span < 10f) return null

        val scale = min(22f / w.toFloat(), 30f / h.toFloat())
        val nw = max(1, (w * scale).roundToInt()).coerceAtMost(24)
        val nh = max(1, (h * scale).roundToInt()).coerceAtMost(32)
        val ox = (24 - nw) / 2
        val oy = (32 - nh) / 2
        val out = ByteArray(32 * 24)

        for (dy in 0 until nh) {
            val sy = min(h - 1, (dy / scale).toInt())
            val srcRow = (y0 + sy) * srcStride + x0
            val dstRow = (oy + dy) * 24 + ox
            for (dx in 0 until nw) {
                val sx = min(w - 1, (dx / scale).toInt())
                val v = src[srcRow + sx]
                val ink = (((p96 - v) * 255f) / span).roundToInt().coerceIn(0, 255)
                out[dstRow + dx] = ink.toByte()
            }
        }
        return out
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
            data[i] = (Color.red(px) / 255f - mean[0]) / std[0]
            data[plane + i] = (Color.green(px) / 255f - mean[1]) / std[1]
            data[2 * plane + i] = (Color.blue(px) / 255f - mean[2]) / std[2]
        }

        val inputName = session.inputNames.firstOrNull() ?: "x"
        val tensor = OnnxTensor.createTensor(
            ortEnv,
            FloatBuffer.wrap(data),
            longArrayOf(1L, 3L, dstH.toLong(), dstW.toLong())
        )
        return tensor.use {
            session.run(mapOf(inputName to it)).use { output ->
                @Suppress("UNCHECKED_CAST")
                val raw = output[0].value as Array<Array<Array<FloatArray>>>
                extractBoxes(raw[0][0], dstW, dstH, bitmap.width, bitmap.height)
            }
        }
    }

    private fun extractBoxes(
        probMap: Array<FloatArray>,
        mapW: Int,
        mapH: Int,
        origW: Int,
        origH: Int
    ): List<Box> {
        val threshold = 0.25f
        val boxScoreThresh = 0.35f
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
                var minX = x; var maxX = x; var minY = y; var maxY = y
                var sumProb = 0f; var area = 0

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
                        if (!visited[n] && probMap[cy][cx - 1] >= threshold) { visited[n] = true; queue.add(n) }
                    }
                    if (cx + 1 < mapW) {
                        val n = cur + 1
                        if (!visited[n] && probMap[cy][cx + 1] >= threshold) { visited[n] = true; queue.add(n) }
                    }
                    if (cy > 0) {
                        val n = cur - mapW
                        if (!visited[n] && probMap[cy - 1][cx] >= threshold) { visited[n] = true; queue.add(n) }
                    }
                    if (cy + 1 < mapH) {
                        val n = cur + mapW
                        if (!visited[n] && probMap[cy + 1][cx] >= threshold) { visited[n] = true; queue.add(n) }
                    }
                }

                val bw = maxX - minX + 1
                val bh = maxY - minY + 1
                val meanScore = sumProb / max(area, 1)
                if (area < 12 || bw < 4 || bh < 6 || meanScore < boxScoreThresh) continue

                // Generous DBNet unclip expansion so trailing '1'/'4' digits are never clipped
                val padX = max(5, max(min(bw, bh) * 0.72f, bh * 0.65f).roundToInt())
                val padY = max(4, (min(bw, bh) * 0.58f).roundToInt())
                val l = ((minX - padX) * scaleX).roundToInt().coerceIn(0, origW - 1)
                val t = ((minY - padY) * scaleY).roundToInt().coerceIn(0, origH - 1)
                val r = ((maxX + padX + 1) * scaleX).roundToInt().coerceIn(l + 1, origW)
                val b = ((maxY + padY + 1) * scaleY).roundToInt().coerceIn(t + 1, origH)
                result.add(Box(l, t, r, b, meanScore))
            }
        }
        return result.sortedWith(compareBy({ it.top }, { it.left })).take(32)
    }

    private fun runRecognitionWithPadding(crop: Bitmap): Pair<String, Float> {
        val ortEnv = env ?: return "" to 0f
        val session = recSession ?: return "" to 0f

        val targetH = 48
        val ratio = crop.width.toFloat() / max(crop.height, 1).toFloat()
        val innerW = (targetH * ratio).roundToInt().coerceIn(24, 592)
        val padW = 12
        val targetW = innerW + padW * 2

        val inner = Bitmap.createScaledBitmap(crop, innerW, targetH, true)
        val innerPx = IntArray(innerW * targetH)
        inner.getPixels(innerPx, 0, innerW, 0, 0, innerW, targetH)
        if (inner !== crop) inner.recycle()

        // Fill horizontal border using edge pixel average so leading/trailing digits aren't clipped
        val edgeR = (Color.red(innerPx[0]) + Color.red(innerPx[innerW - 1])) / 2
        val edgeG = (Color.green(innerPx[0]) + Color.green(innerPx[innerW - 1])) / 2
        val edgeB = (Color.blue(innerPx[0]) + Color.blue(innerPx[innerW - 1])) / 2

        val plane = targetW * targetH
        val data = FloatArray(3 * plane)
        val padRn = (edgeR / 255f - 0.5f) / 0.5f
        val padGn = (edgeG / 255f - 0.5f) / 0.5f
        val padBn = (edgeB / 255f - 0.5f) / 0.5f

        for (y in 0 until targetH) {
            val dstRow = y * targetW
            val srcRow = y * innerW
            for (x in 0 until targetW) {
                val i = dstRow + x
                if (x < padW || x >= padW + innerW) {
                    data[i] = padBn
                    data[plane + i] = padGn
                    data[2 * plane + i] = padRn
                } else {
                    val px = innerPx[srcRow + (x - padW)]
                    // BGR order matching PaddleOCR OpenCV training
                    data[i] = (Color.blue(px) / 255f - 0.5f) / 0.5f
                    data[plane + i] = (Color.green(px) / 255f - 0.5f) / 0.5f
                    data[2 * plane + i] = (Color.red(px) / 255f - 0.5f) / 0.5f
                }
            }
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
                if (step[c] > bestProb) { bestProb = step[c]; bestIdx = c }
            }
            if (bestIdx != 0 && bestIdx != prevIdx && bestIdx < keys.size) {
                sb.append(keys[bestIdx])
                confSum += bestProb
                count++
            }
            prevIdx = bestIdx
        }
        return sb.toString() to (if (count == 0) 0f else confSum / count)
    }

    fun close() {
        detSession?.close()
        recSession?.close()
        digitNetSession?.close()
        detSession = null
        recSession = null
        digitNetSession = null
    }

    companion object {
        const val DET_MODEL = "ch_PP-OCRv4_det_infer.onnx"
        const val REC_MODEL = "ch_PP-OCRv4_rec_infer.onnx"
        const val DIGITNET_MODEL = "digitnet-v2.onnx"
        const val KEYS_FILE = "ppocr_keys_v1.txt"
    }
}
