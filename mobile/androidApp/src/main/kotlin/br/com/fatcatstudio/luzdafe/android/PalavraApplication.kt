package br.com.fatcatstudio.luzdafe.android

import android.app.Application
import br.com.fatcatstudio.luzdafe.app.AppContainer
import br.com.fatcatstudio.luzdafe.platform.BackendConfig
import br.com.fatcatstudio.luzdafe.platform.createAndroidAppContainer

class PalavraApplication : Application() {
    lateinit var container: AppContainer
        private set

    // Aqui e não sob demanda: o login precisa acompanhar a Activity desde que ela aparece.
    override fun onCreate() {
        super.onCreate()
        container = createAndroidAppContainer(this, BackendConfig(BuildConfig.API_BASE_URL, BuildConfig.GOOGLE_WEB_CLIENT_ID))
    }
}
