package org.gamexos.nightchat

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Stores only encrypted session material outside Android backup directories. */
internal class SessionVault(context: Context) {
 private val file = AtomicFile(File(context.noBackupFilesDir, "nightid.session"))
 private val alias = "nightchat.session.v1"
 private fun store() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
 private fun key(create: Boolean): SecretKey? {
  val existing = store().getKey(alias, null) as? SecretKey
  if (existing != null) return existing
  if (!create) return null
  return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
   init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
    .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
  }.generateKey()
 }
 @Synchronized
 fun save(value: String) {
  val cipher = Cipher.getInstance("AES/GCM/NoPadding")
  cipher.init(Cipher.ENCRYPT_MODE, checkNotNull(key(true)))
  check(cipher.iv.size == 12)
  val bytes = byteArrayOf(1) + cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
  val output = file.startWrite()
  try { output.write(bytes); file.finishWrite(output) }
  catch (e: Exception) { file.failWrite(output); throw e }
 }
 @Synchronized
 fun read(): String? {
  val bytes = try {
   file.readFully()
  } catch (e: java.io.FileNotFoundException) {
   if (file.baseFile.exists() || File(file.baseFile.path + ".bak").exists()) throw e
   return null
  }
  if (bytes.size < 29 || bytes[0] != 1.toByte()) {
   file.delete()
   return null
  }
  val cipher = Cipher.getInstance("AES/GCM/NoPadding")
  return try {
   val existing = key(false)
   if (existing == null) {
    file.delete()
    return null
   }
   cipher.init(Cipher.DECRYPT_MODE, existing, GCMParameterSpec(128, bytes.copyOfRange(1, 13)))
   cipher.doFinal(bytes.copyOfRange(13, bytes.size)).toString(Charsets.UTF_8)
  } catch (_: android.security.keystore.KeyPermanentlyInvalidatedException) {
   clear()
   null
  } catch (_: javax.crypto.AEADBadTagException) {
   file.delete()
   null
  }
 }
 @Synchronized
 fun clear() {
  store().deleteEntry(alias)
  file.delete()
 }
}
