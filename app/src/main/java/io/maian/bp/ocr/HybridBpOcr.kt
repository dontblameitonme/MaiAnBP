package io.maian.bp.ocr

import android.content.Context
import android.graphics.Bitmap
import io.maian.bp.data.AppSettings

class HybridBpOcr(context: Context) {
    private val localEngine = PaddleOcrEngine(context)
    private val apiClient = VisionApiClient()

    suspend fun scan(bitmap: Bitmap, settings: AppSettings, forceApi: Boolean = false): BpOcrResult {
        if (forceApi || settings.ocrMode == OcrMode.API) {
            return apiClient.recognize(bitmap, settings.apiBaseUrl, settings.apiModel, settings.apiKey)
                .getOrElse { err ->
                    BpOcrResult(
                        systolic = null,
                        diastolic = null,
                        pulse = null,
                        confidence = 0f,
                        engineLabel = "AI Vision",
                        usedApi = true,
                        rawText = "",
                        warning = err.message ?: "API 调用失败"
                    )
                }
        }

        val localResult = runCatching { localEngine.recognize(bitmap) }.getOrElse { err ->
            BpOcrResult(
                systolic = null,
                diastolic = null,
                pulse = null,
                confidence = 0f,
                engineLabel = "PaddleOCR PP-OCRv4 Mobile",
                usedApi = false,
                rawText = "",
                warning = "离线引擎异常：${err.message}"
            )
        }

        val shouldFallback = settings.ocrMode == OcrMode.HYBRID &&
            settings.apiKey.isNotBlank() &&
            (!localResult.isComplete || localResult.confidence < 0.72f)

        if (shouldFallback) {
            val apiRes = apiClient.recognize(bitmap, settings.apiBaseUrl, settings.apiModel, settings.apiKey)
            if (apiRes.isSuccess) {
                val r = apiRes.getOrThrow()
                if (r.hasBpPair) return r
            }
        }
        return localResult
    }

    fun close() {
        localEngine.close()
    }
}
