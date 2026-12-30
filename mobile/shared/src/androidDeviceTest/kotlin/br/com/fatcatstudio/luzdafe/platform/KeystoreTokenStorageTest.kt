package br.com.fatcatstudio.luzdafe.platform

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

@RunWith(AndroidJUnit4::class)
class KeystoreTokenStorageTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val storage = KeystoreTokenStorage(context)
    private val file = File(context.noBackupFilesDir, "session.bin")

    @AfterTest
    fun tearDown() = runBlocking { storage.clear() }

    @Test
    fun aNewInstanceReadsWhatWasWritten() = runBlocking {
        storage.write("first")
        storage.write("refresh-token-ção")

        assertEquals("refresh-token-ção", KeystoreTokenStorage(context).read())
    }

    @Test
    fun theFileDoesNotContainTheToken() = runBlocking {
        storage.write("refresh-token")

        assertFalse("refresh-token" in file.readBytes().decodeToString())
    }

    @Test
    fun aTamperedOrTruncatedFileIsTreatedAsNoSession() = runBlocking {
        storage.write("refresh-token")
        val bytes = file.readBytes()

        file.writeBytes(bytes.also { it[it.lastIndex] = (it.last() + 1).toByte() })
        assertNull(storage.read())
        file.writeBytes(byteArrayOf(1, 2, 3))
        assertNull(storage.read())
        file.writeBytes(byteArrayOf())
        assertNull(storage.read())
    }

    @Test
    fun clearForgetsTheSession() = runBlocking {
        storage.write("refresh-token")

        storage.clear()

        assertNull(storage.read())
    }
}
