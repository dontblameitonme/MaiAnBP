package io.maian.bp.ocr

import android.graphics.Bitmap
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.min

class VisionApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun recognize(
        bitmap: Bitmap,
        baseUrl: String,
        model: String,
        apiKey: String
    ): Result<BpOcrResult> = withContext(Dispatchers.IO) {
        runCatching {
            require(apiKey.isNotBlank()) { "请先在设置中填写 API Key" }
            require(baseUrl.isNotBlank()) { "请先填写 API Base URL" }
            val jpegBytes = compressJpeg(bitmap)
            val dataUrl = "data:image/jpeg;base64," + Base64.encodeToString(jpegBytes, Base64.NO_WRAP)

            val contentArr = JSONArray().apply {
                put(JSONObject().apply {
                    put("type", "text")
                    put(
                        "text",
                        "读取这张电子血压计屏幕照片上的收缩压(高压)、舒张压(低压)和心率(脉搏)。仅返回严格 JSON，不要包含解释：{\"sys\":整数,\"dia\":整数,\"pulse\":整数}"
                    )
                })
                put(JSONObject().apply {
                    put("type", "image_url")
                    put("image_url", JSONObject().put("url", dataUrl))
                })
            }

            val payload = JSONObject().apply {
                put("model", model.ifBlank { "gemini-2.5-flash" })
                put("temperature", 0)
                put("messages", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", contentArr)
                }))
            }

            val endpoint = baseUrl.trimEnd('/') + "/chat/completions"
            val req = Request.Builder()
                .url(endpoint)
                .addHeader("Authorization", "Bearer ${apiKey.trim()}")
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(req).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    error("API 请求失败 (${resp.code})")
                }
                val text = JSONObject(body)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
                val jsonMatch = Regex("""\{[\s\S]*?\}""").find(text)
                    ?: error("模型返回格式无法解析")
                val parsed = JSONObject(jsonMatch.value)
                val sys = parsed.optInt("sys", -1).takeIf { it in 60..250 }
                val dia = parsed.optInt("dia", -1).takeIf { it in 30..160 }
                val pulse = parsed.optInt("pulse", -1).takeIf { it in 30..220 }
                BpOcrResult(
                    systolic = sys,
                    diastolic = dia,
                    pulse = pulse,
                    confidence = if (sys != null && dia != null && pulse != null) 0.96f else 0.55f,
                    engineLabel = "AI Vision · ${model.ifBlank { "API" }}",
                    usedApi = true,
                    rawText = text.trim(),
                    warning = if (sys == null || dia == null) "未能完整解析血压数值，请手动核对" else null
                )
            }
        }
    }

    private fun compressJpeg(bitmap: Bitmap): ByteArray {
        val maxSide = 1024f
        val scale = min(1f, maxSide / max(bitmap.width, bitmap.height).toFloat())
        val target = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * scale).toInt().coerceAtLeast(1),
                (bitmap.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else bitmap
        val out = ByteArrayOutputStream()
        target.compress(Bitmap.CompressFormat.JPEG, 82, out)
        if (target !== bitmap) target.recycle()
        return out.toByteArray()
    }
}
