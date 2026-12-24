package org.gamexos.nightchat

import org.json.JSONObject
import org.json.JSONArray
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import java.util.UUID

internal class NightApi {
 private val base = "https://kkzgkqxxnyqmkxeisgtm.supabase.co"
 private val key = "sb_publishable_i84E858hDTfwcM3-y8pJ7A_alWeOIHV"
 private var token: String? = null
 var userId: String? = null
  private set
 private fun request(path: String, body: JSONObject? = null): String {
  val c = URL(base + path).openConnection() as HttpsURLConnection
  try {
   c.connectTimeout = 15000
   c.readTimeout = 15000
   c.instanceFollowRedirects = false
   c.setRequestProperty("apikey", key)
   token?.let { c.setRequestProperty("Authorization", "Bearer " + it) }
   if (body != null) {
    c.requestMethod = "POST"
    c.doOutput = true
    c.setRequestProperty("Content-Type", "application/json")
    c.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
   }
   val status = c.responseCode
   check(status in 200..299) { "Server request failed ($status)" }
   return c.inputStream.bufferedReader().use { it.readText() }
  } finally { c.disconnect() }
 }
 fun requestCode(email: String, createAccount: Boolean = false) {
  signOut()
  request("/auth/v1/otp", JSONObject().put("email",email).put("create_user",createAccount))
 }
 fun verifyCode(email: String, code: String) {
  require(code.matches(Regex("[0-9]{6}")))
  signOut()
  val result = JSONObject(request("/auth/v1/verify", JSONObject().put("email",email).put("token",code).put("type","email")))
  val id = UUID.fromString(result.getJSONObject("user").getString("id")).toString()
  token = result.getString("access_token")
  userId = id
 }
 fun signIn(email: String, password: String) {
  signOut()
  val result = JSONObject(request("/auth/v1/token?grant_type=password", JSONObject().put("email",email).put("password",password)))
  val id = UUID.fromString(result.getJSONObject("user").getString("id")).toString()
  token = result.getString("access_token")
  userId = id
 }
 fun signOut() { token = null; userId = null }
 fun revokeSession() {
  try {
   if (token != null) request("/auth/v1/logout?scope=local", JSONObject())
  } finally {
   signOut()
  }
 }
 fun contacts(): JSONArray {
  checkNotNull(token)
  return JSONArray(request("/rest/v1/contacts?accepted=eq.true&select=id,sender_id,recipient_id"))
 }
 fun messages(contact: String): JSONArray {
  checkNotNull(token)
  val id = UUID.fromString(contact).toString()
  return JSONArray(request("/rest/v1/messages?contact_id=eq.$id&select=id,sender_id,body,created_at&order=created_at.desc&limit=100"))
 }
 fun send(contact: String, body: String) {
  require(body.isNotBlank() && body.length <= 2000)
  request("/rest/v1/messages", JSONObject().put("contact_id",UUID.fromString(contact).toString()).put("sender_id",checkNotNull(userId)).put("body",body))
 }
}
