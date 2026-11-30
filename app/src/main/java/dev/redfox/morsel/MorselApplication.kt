package dev.redfox.morsel

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import dev.redfox.morsel.data.seed.FoodImporter
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class MorselApplication : Application() {
    @Inject lateinit var foodImporter: FoodImporter

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch { foodImporter.ensureImported() }
    }
}
