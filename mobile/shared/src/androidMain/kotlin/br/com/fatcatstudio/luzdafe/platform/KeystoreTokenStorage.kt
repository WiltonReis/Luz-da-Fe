package br.com.fatcatstudio.luzdafe.platform

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import br.com.fatcatstudio.luzdafe.core.platform.SecureTokenStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Sessão cifrada com AES-256-GCM. A chave nasce e fica no Android Keystore: não sai do aparelho,
 * então copiar o arquivo não serve para nada. Fica fora do backup (`noBackupFilesDir`).
 */
class KeystoreTokenStorage(context: Context) : SecureTokenStorage {

    private val file = AtomicFile(File(context.noBackupFilesDir, "session.bin"))

    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        if (!file.baseFile.exists()) return@withContext null
        try {
            val content = file.readFully()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, content, 0, IV_BYTES))
            cipher.doFinal(content, IV_BYTES, content.size - IV_BYTES).decodeToString()
        } catch (_: GeneralSecurityException) {
            null // Chave perdida ou arquivo alterado: a pessoa entra de novo.
        } catch (_: IllegalArgumentException) {
            null // Arquivo menor que o cabeçalho.
        } catch (_: IOException) {
            null
        }
    }

    override suspend fun write(value: String) = withContext(Dispatchers.IO) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, key()) // O Keystore gera um IV novo a cada gravação.
        val encrypted = cipher.doFinal(value.encodeToByteArray())
        val output = file.startWrite()
        try {
            output.write(cipher.iv)
            output.write(encrypted)
            file.finishWrite(output)
        } catch (e: IOException) {
            file.failWrite(output)
            throw e
        }
    }

    override suspend fun clear() = withContext(Dispatchers.IO) { file.delete() }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "session-key"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_BYTES = 12
        const val TAG_BITS = 128
    }
}
