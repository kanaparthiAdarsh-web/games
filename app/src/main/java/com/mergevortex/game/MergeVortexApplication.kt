package com.mergevortex.game

import android.app.Application
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MergeVortexApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        val backgroundScope = CoroutineScope(Dispatchers.IO)
        backgroundScope.launch {
            val ctx = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                this@MergeVortexApplication.createAttributionContext("default_tag")
            } else {
                this@MergeVortexApplication
            }
            MobileAds.initialize(ctx) {}
        }
    }
}
