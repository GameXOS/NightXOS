package org.gamexos.nightchat

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class SessionVaultRecoveryTest {
 private lateinit var vault: SessionVault
 private lateinit var base: File

 @Before
 fun setUp() {
  val context = InstrumentationRegistry.getInstrumentation().targetContext
  vault = SessionVault(context)
  base = File(context.noBackupFilesDir, "nightid.session")
  // Never overwrite an existing account session.
  check(!base.exists() && !File(base.path + ".bak").exists() &&
   !File(base.path + ".new").exists())
 }

 @Test
 fun testLegacyBackupRecovery() {
  try {
   vault.save("synthetic-test-session")
   assertTrue(base.renameTo(File(base.path + ".bak")))
   assertEquals("synthetic-test-session", vault.read())
   assertTrue(base.exists())
  } finally {
   vault.clear()
  }
 }

 @Test
 fun testMalformedRecordIsDiscarded() {
  try {
   base.writeBytes(byteArrayOf(1, 2, 3))
   assertNull(vault.read())
   assertFalse(base.exists())
  } finally {
   vault.clear()
  }
 }

 @Test
 fun testMissingRecordReturnsNull() {
  assertNull(vault.read())
 }
}
