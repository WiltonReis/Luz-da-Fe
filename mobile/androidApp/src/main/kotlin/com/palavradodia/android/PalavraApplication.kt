package com.palavradodia.android

import android.app.Application
import com.palavradodia.app.AppContainer
import com.palavradodia.platform.createAndroidAppContainer

class PalavraApplication : Application() {
    val container: AppContainer by lazy { createAndroidAppContainer(this) }
}
