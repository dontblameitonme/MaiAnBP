package io.maian.bp

import android.app.Application
import io.maian.bp.data.BpDatabase
import io.maian.bp.data.SettingsStore
import io.maian.bp.ocr.HybridBpOcr

class MaiAnApp : Application() {
    val database by lazy { BpDatabase.getInstance(this) }
    val settingsStore by lazy { SettingsStore(this) }
    val hybridOcr by lazy { HybridBpOcr(this) }

    override fun onTerminate() {
        hybridOcr.close()
        super.onTerminate()
    }
}
