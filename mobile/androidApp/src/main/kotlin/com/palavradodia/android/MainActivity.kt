package com.palavradodia.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.palavradodia.app.App
import com.palavradodia.platform.AndroidNotificationPermission

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as PalavraApplication).container
        val notificationPermission = AndroidNotificationPermission(this)
        setContent { App(container, notificationPermission) }
    }
}
