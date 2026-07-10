package com.deepseed.safeher

import android.app.Application
import com.cloudinary.android.MediaManager

class SafeHerApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Cloudinary with the credentials from your onboarding setup
        val config = mapOf(
            "cloud_name" to "dmkf4khnr",
            "api_key" to "148193942751511",
            "api_secret" to "YvLCVv_zNKiKQoxspAM2cxVAPh4"
        )
        
        try {
            MediaManager.init(this, config)
        } catch (e: Exception) {
            // Already initialized or other error
        }
    }
}
