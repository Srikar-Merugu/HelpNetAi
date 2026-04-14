package com.niraj.helpnetai

import android.app.Application
import com.google.firebase.FirebaseApp

class HelpNetApp : Application() {

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
    }
}
