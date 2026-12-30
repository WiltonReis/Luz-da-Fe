import java.util.Properties

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
}

// Ordem: -Pluzdafe.x=… na linha de comando, depois local.properties (docs/google-login-setup.md).
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(::load)
}
fun setting(name: String): String? =
    providers.gradleProperty(name).orNull ?: localProperties.getProperty(name)?.takeIf { it.isNotBlank() }

val googleWebClientId = setting("luzdafe.googleWebClientId").orEmpty()
val releaseApiBaseUrl = setting("luzdafe.apiBaseUrl").orEmpty()

android {
    // D-001: pacote base derivado de fatcatstudio.com.br. O applicationId é imutável após publicar na Play Store.
    namespace = "br.com.fatcatstudio.luzdafe.android"
    compileSdk = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "br.com.fatcatstudio.luzdafe"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0-prototype"
        // Não é segredo: identifica o app para o Google e vai dentro do APK.
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"$googleWebClientId\"")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        debug {
            // 10.0.2.2 é o computador visto pelo emulador. Celular físico: `adb reverse tcp:8080 tcp:8080`
            // e luzdafe.debugApiBaseUrl=http://localhost:8080.
            val url = setting("luzdafe.debugApiBaseUrl") ?: "http://10.0.2.2:8080"
            buildConfigField("String", "API_BASE_URL", "\"$url\"")
        }
        release {
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiBaseUrl\"")
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
}

// Um release sem login configurado ou sem HTTPS não pode ser gerado por engano.
val checkReleaseSettings = tasks.register("checkReleaseSettings") {
    val clientId = googleWebClientId
    val url = releaseApiBaseUrl
    doLast {
        check(clientId.isNotEmpty()) { "Defina luzdafe.googleWebClientId (docs/google-login-setup.md)" }
        check(url.startsWith("https://")) { "Defina luzdafe.apiBaseUrl com https:// (docs/google-login-setup.md)" }
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(checkReleaseSettings) }
