package com.halabja.admin

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

class AdminApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApiKey(getString(R.string.firebase_api_key))
                .setApplicationId(getString(R.string.firebase_app_id))
                .setProjectId(getString(R.string.firebase_project_id))
                .setStorageBucket(getString(R.string.firebase_storage_bucket))
                .build()
            FirebaseApp.initializeApp(this, options)
        }
    }
}
