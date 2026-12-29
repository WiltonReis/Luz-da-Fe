package br.com.fatcatstudio.luzdafe.android

import android.app.Application
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.platform.createAndroidAppContainer

class PalavraApplication : Application() {
    val container: AppContainer by lazy { createAndroidAppContainer(this) }
}
