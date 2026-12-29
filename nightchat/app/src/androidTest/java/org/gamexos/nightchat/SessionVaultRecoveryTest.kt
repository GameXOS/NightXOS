package org.gamexos.nightchat

import android.test.AndroidTestCase
import java.io.File

@Suppress("DEPRECATION")
class SessionVaultRecoveryTest : AndroidTestCase() {
 private lateinit var vault: SessionVault
 private lateinit var base: File

 override fun setUp() {
  super.setUp()
  vault = SessionVault(context)
  base = File(context.noBackupFilesDir, "nightid.session")
  // Never overwrite an existing account session.
  check(!base.exists() && !File(base.path + ".bak").exists() &&
   !File(base.path + ".new").exists())
 }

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

 fun testMalformedRecordIsDiscarded() {
  try {
   base.writeBytes(byteArrayOf(1, 2, 3))
   assertNull(vault.read())
   assertFalse(base.exists())
  } finally {
   vault.clear()
  }
 }

 fun testMissingRecordReturnsNull() {
  assertNull(vault.read())
 }
}
