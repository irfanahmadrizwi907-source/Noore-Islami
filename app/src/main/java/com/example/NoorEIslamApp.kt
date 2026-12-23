package com.example

import android.app.Application
import com.google.firebase.FirebaseApp

class NoorEIslamApp : Application() {
    override fun onCreate() {
        super.onCreate()
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (e: Exception) {
            // Ignored for tests if default app already initialized
        }
    }
}
