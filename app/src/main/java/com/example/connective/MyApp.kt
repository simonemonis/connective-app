package com.example.connective

import android.app.Application
import com.cloudinary.android.MediaManager

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            MediaManager.get() // Check if already initialized
        } catch (e: Exception) {
            val config: HashMap<String, String> = HashMap()
            config["cloud_name"] = "dwkr5mcvh"
            config["api_key"] = "678441747972417"
            config["api_secret"] = "r5STNyLTuyLkVbdMHHBiyU2iQ7Q"
            config["secure"] = "true"
            MediaManager.init(this, config)
        }
    }
}
