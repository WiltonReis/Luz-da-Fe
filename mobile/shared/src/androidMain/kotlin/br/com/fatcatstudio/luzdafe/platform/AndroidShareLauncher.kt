package br.com.fatcatstudio.luzdafe.platform

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import br.com.fatcatstudio.luzdafe.core.platform.ShareLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class AndroidShareLauncher(private val context: Context) : ShareLauncher {

    override fun shareText(text: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        startChooser(send)
    }

    override suspend fun shareImage(image: ImageBitmap, text: String) {
        val file = withContext(Dispatchers.IO) { writePng(image) }
        // Autoridade declarada no manifesto do androidApp (FileProvider, pasta cache/shared_images).
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, text)
            clipData = ClipData.newRawUri(null, uri) // miniatura no Sharesheet
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startChooser(send)
    }

    /** Sempre o mesmo arquivo: a imagem anterior é substituída, nada se acumula no cache. */
    private fun writePng(image: ImageBitmap): File {
        val dir = File(context.cacheDir, "shared_images").apply { mkdirs() }
        val file = File(dir, "palavra-do-dia.png")
        val bitmap = image.asAndroidBitmap().let {
            if (it.config == Bitmap.Config.HARDWARE) it.copy(Bitmap.Config.ARGB_8888, false) else it
        }
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        return file
    }

    private fun startChooser(send: Intent) {
        val chooser = Intent.createChooser(send, null).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }
}
