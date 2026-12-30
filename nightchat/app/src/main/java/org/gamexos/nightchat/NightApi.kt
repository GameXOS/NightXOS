package org.gamexos.nightchat

import org.json.JSONObject
import org.json.JSONArray
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.util.UUID

internal class NightApi(private val vault: SessionVault? = null) {
 private val base = "https://kkzgkqxxnyqmkxeisgtm.supabase.co"
 private val key = "sb_publishable_i84E858hDTfwcM3-y8pJ7A_alWeOIHV"
 private var token: String? = null
 private var refreshToken: String? = null
 private var expiresAt = 0L
 var userId: String? = null
  private set
 private fun request(path: String, body: JSONObject? = null): String {
  val c = URL(base + path).openConnection() as HttpsURLConnection
  try {
   c.connectTimeout = 15000
   c.readTimeout = 15000
   c.instanceFollowRedirects = false
   c.setRequestProperty("apikey", key)
   c.useCaches = false
   c.setRequestProperty("Cache-Control", "no-store")
   // Auth endpoints must not receive an expired access token during refresh.
   if (path.startsWith("/rest/v1/") || path.startsWith("/auth/v1/logout") || path == "/auth/v1/user") {
    c.setRequestProperty("Authorization", "Bearer " + checkNotNull(token))
   }
   if (body != null) {
    c.requestMethod = "POST"
    c.doOutput = true
    c.setRequestProperty("Content-Type", "application/json")
    c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
   }
   val status = c.responseCode
   if (status !in 200..299) {
    val code = if (path == "/auth/v1/token?grant_type=refresh_token" && status in 400..401) {
     try { c.errorStream?.bufferedReader()?.use { JSONObject(it.readText()).optString("error_code") } }
     catch (_: Exception) { null }
    } else null
    throw NightHttpException(status, code)
   }
   return c.inputStream.bufferedReader().use { it.readText() }
  } finally { c.disconnect() }
 }
 @Synchronized
 fun requestCode(email: String, createAccount: Boolean = false) {
  signOut()
  request("/auth/v1/otp", JSONObject().put("email",email).put("create_user",createAccount))
 }
 @Synchronized
 fun verifyCode(email: String, code: String) {
  require(code.matches(Regex("[0-9]{6}")))
  signOut()
  val result = JSONObject(request("/auth/v1/verify", JSONObject().put("email",email).put("token",code).put("type","email")))
  acceptSession(result)
 }
 @Synchronized
 fun signIn(email: String, password: String) {
  signOut()
  val result = JSONObject(request("/auth/v1/token?grant_type=password", JSONObject().put("email",email).put("password",password)))
  acceptSession(result)
 }
 private fun acceptSession(result: JSONObject) {
  val id = try {
   UUID.fromString(result.getJSONObject("user").getString("id")).toString()
  } catch (_: Exception) {
   signOut()
   error("Invalid session account identity")
  }
  val (access, refresh, lifetime) = try {
   val access = result.get("access_token") as String
   val refresh = result.get("refresh_token") as String
   val lifetime = when (val raw = result.get("expires_in")) {
    is Int -> raw.toLong()
    is Long -> raw
    else -> error("Invalid session lifetime type")
   }
   require(access.isNotBlank() && refresh.isNotBlank() && lifetime in 1..604800)
   Triple(access, refresh, lifetime)
  } catch (_: Exception) {
   signOut()
   error("Invalid session credentials")
  }
  if (userId != null && userId != id) {
   signOut()
   error("Session account mismatch")
  }
  try {
   vault?.save(JSONObject().put("user_id", id).put("refresh_token", refresh).toString())
  } catch (e: Exception) {
   // A rotated refresh token must never leave the previous session active.
   try { signOut() } catch (cleanup: Exception) { e.addSuppressed(cleanup) }
   throw e
  }
  token = access
  refreshToken = refresh
  expiresAt = android.os.SystemClock.elapsedRealtime() + lifetime * 1000
  userId = id
 }
 private fun acceptRefreshResponse(response: String) {
  val result = try {
   JSONObject(response)
  } catch (_: org.json.JSONException) {
   signOut()
   error("Invalid session response")
  }
  acceptSession(result)
 }
 private fun ensureSession() {
  checkNotNull(token)
  if (android.os.SystemClock.elapsedRealtime() >= expiresAt - 60000) {
   val refresh = checkNotNull(refreshToken)
   try {
    acceptRefreshResponse(request("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refresh)))
   } catch (e: NightHttpException) {
    if (e.invalidRefreshSession) signOut()
    throw e
   }
  }
 }
 @Synchronized
 fun signOut() {
  token = null; refreshToken = null; expiresAt = 0L; userId = null
  vault?.clear()
 }
 @Synchronized
 fun restoreSession(): Boolean {
  try {
   val saved = vault?.read() ?: return false
   val refresh = try {
    val data = JSONObject(saved)
    val id = UUID.fromString(data.get("user_id") as String).toString()
    val credential = data.get("refresh_token") as String
    require(credential.isNotBlank())
    userId = id
    credential
   } catch (_: Exception) {
    signOut()
    error("Invalid saved session")
   }
   acceptRefreshResponse(request("/auth/v1/token?grant_type=refresh_token", JSONObject().put("refresh_token", refresh)))
   return true
  } catch (e: Exception) {
   // Fail closed in memory, but retain the encrypted refresh token on transient
   // failures. Malformed local data and definitive server rejection invalidate the saved session.
   token = null; refreshToken = null; expiresAt = 0L; userId = null
   if (e is NightHttpException && e.invalidRefreshSession) vault?.clear()
   throw e
  }
 }
 @Synchronized
 fun revokeSession() {
  try {
   if (token != null) {
    ensureSession()
    request("/auth/v1/logout?scope=local", JSONObject())
   }
  } finally {
   signOut()
  }
 }
 @Synchronized
 fun accountEmail(): String {
  ensureSession()
  val account = JSONObject(request("/auth/v1/user"))
  val accountId = try {
   UUID.fromString(account.getString("id")).toString()
  } catch (_: Exception) {
   signOut()
   error("Invalid session account identity")
  }
  if (accountId != userId) {
   signOut()
   error("Session account mismatch")
  }
  return account.getString("email")
 }
 @Synchronized
 fun contacts(): JSONArray {
  ensureSession()
  val uid = UUID.fromString(checkNotNull(userId)).toString()
  return JSONArray(request("/rest/v1/contacts?accepted=eq.true&or=(sender_id.eq.$uid,recipient_id.eq.$uid)&select=id,sender_id,recipient_id"))
 }
 private fun requireAcceptedContact(contact: String): String {
  val id = UUID.fromString(contact).toString()
  val uid = UUID.fromString(checkNotNull(userId)).toString()
  val rows = JSONArray(request("/rest/v1/contacts?id=eq.$id&accepted=eq.true&or=(sender_id.eq.$uid,recipient_id.eq.$uid)&select=id,sender_id,recipient_id,accepted&limit=2"))
  check(rows.length() == 1) { "Contact is not available" }
  val row = rows.getJSONObject(0)
  check(row.getString("id") == id && row.getBoolean("accepted") && (row.getString("sender_id") == uid || row.getString("recipient_id") == uid)) { "Contact is not available" }
  return id
 }
 @Synchronized
 fun messages(contact: String): JSONArray {
  ensureSession()
  val id = requireAcceptedContact(contact)
  return JSONArray(request("/rest/v1/messages?contact_id=eq.$id&select=id,sender_id,body,created_at&order=created_at.desc&limit=100"))
 }
 @Synchronized
 fun send(contact: String, body: String) {
  require(body.isNotBlank() && body.length <= 2000)
  ensureSession()
  request("/rest/v1/messages", JSONObject().put("contact_id",requireAcceptedContact(contact)).put("sender_id",checkNotNull(userId)).put("body",body))
 }
}

internal class NightHttpException(status: Int, code: String?) :
 IllegalStateException("Server request failed ($status)") {
 val invalidRefreshSession = status in 400..401 && code in setOf(
  "refresh_token_not_found", "refresh_token_already_used", "session_not_found", "session_expired"
 )
}
