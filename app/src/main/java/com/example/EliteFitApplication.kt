package com.example

import android.app.Application
import android.util.Log
import com.google.firebase.FirebaseApp

class EliteFitApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            val app = FirebaseApp.initializeApp(this)
            if (app == null && FirebaseApp.getApps(this).isEmpty()) {
                Log.w(TAG, "FirebaseApp not initialized: app/google-services.json was not bundled in this build.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize FirebaseApp", e)
        }
    }

    private companion object {
        const val TAG = "EliteFitApp"
    }
}
