package com.palavradodia.platform

import android.content.Context
import android.content.Intent
import com.palavradodia.core.platform.ShareLauncher

class AndroidShareLauncher(private val context: Context) : ShareLauncher {

    override fun shareText(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, null).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
