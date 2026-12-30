package org.gamexos.nightchat

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Before
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.KeyStore

@RunWith(AndroidJUnit4::class)
class SessionVaultTest {
    // Use instrumentation's own package storage and UID, not the target app.
    private val context = InstrumentationRegistry.getInstrumentation().context
    private val file = File(context.noBackupFilesDir, "nightid.session")
    private val vault = SessionVault(context)
    private val sample = "synthetic-session-regression-value"

    @Before fun prepare() {
        vault.clear()
    }

    @After fun cleanup() {
        vault.clear()
    }

    @Test fun encryptedRoundTripAcrossInstances() {
        vault.save(sample)
        assertTrue(file.exists())
        assertFalse(file.readBytes().toString(Charsets.UTF_8).contains(sample))
        assertEquals(sample, SessionVault(context).read())
    }

    @Test fun tamperedCiphertextIsRejectedAndRemoved() {
        vault.save(sample)
        val bytes = file.readBytes()
        bytes[bytes.lastIndex] = (bytes.last().toInt() xor 1).toByte()
        file.writeBytes(bytes)
        assertNull(vault.read())
        assertFalse(file.exists())
    }

    @Test fun truncatedSessionIsRejectedAndRemoved() {
        vault.save(sample)
        file.writeBytes(byteArrayOf(1, 2, 3))
        assertNull(vault.read())
        assertFalse(file.exists())
    }

    @Test fun clearRemovesSessionAndPreventsOldCiphertextRecovery() {
        vault.save(sample)
        val old = file.readBytes()
        vault.clear()
        assertFalse(file.exists())
        assertNull(vault.read())
        file.writeBytes(old)
        assertNull(vault.read())
        assertFalse(file.exists())
    }
}
