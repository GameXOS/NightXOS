package org.gamexos.nightchat

import android.os.Bundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.PasswordVisualTransformation
import org.json.JSONObject
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  // Keep private conversations out of screenshots and recent-task previews.
  window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
  setContent {
   val api = remember { NightApi(SessionVault(applicationContext)) }
   val scope = rememberCoroutineScope()
   var email by remember { mutableStateOf("") }
   var otpSent by remember { mutableStateOf(false) }
   var createAccount by remember { mutableStateOf(false) }
   var resendUntil by remember { mutableStateOf(0L) }
   var clock by remember { mutableStateOf(android.os.SystemClock.elapsedRealtime()) }
   LaunchedEffect(Unit) {
    while (true) { clock = android.os.SystemClock.elapsedRealtime(); delay(1000) }
   }
   val resendSeconds = ((resendUntil - clock + 999) / 1000).coerceAtLeast(0)
   var otp by remember { mutableStateOf("") }
   var connected by remember { mutableStateOf(false) }
   var busy by remember { mutableStateOf(true) }
   var error by remember { mutableStateOf("") }
   var contacts by remember { mutableStateOf(emptyList<JSONObject>()) }
   var messages by remember { mutableStateOf(emptyList<JSONObject>()) }
   var selected by remember { mutableStateOf("") }
   var draft by remember { mutableStateOf("") }
   fun runRequest(action: suspend () -> Unit) {
    if (busy) return
    busy = true
    error = ""
    scope.launch {
     try { action() } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (e: Exception) { error = "Request failed. Check connection or sign in again." } finally { busy = false }
    }
   }
   LaunchedEffect(connected, selected) {
    while (connected && selected.isNotEmpty()) {
     try {
      val contact = selected
      val data = withContext(Dispatchers.IO) { api.messages(contact) }
      if (connected && selected == contact) messages = (0 until data.length()).map { data.getJSONObject(it) }.reversed()
     } catch (e: kotlinx.coroutines.CancellationException) { throw e }
       catch (e: Exception) {
        if (connected && selected.isNotEmpty()) {
         messages = emptyList()
         error = "Message refresh failed. Messages hidden until access is confirmed."
        }
       }
     delay(5000)
    }
   }
   var tab by remember { mutableStateOf("Chats") }
   var preview by remember { mutableStateOf(false) }
   LaunchedEffect(Unit) {
    try {
     if (withContext(Dispatchers.IO) { api.restoreSession() }) {
      connected = true
      preview = true
      tab = "Chats"
      val data = withContext(Dispatchers.IO) { api.contacts() }
      contacts = (0 until data.length()).map { data.getJSONObject(it) }
     }
    } catch (e: kotlinx.coroutines.CancellationException) { throw e }
      catch (e: Exception) { error = "Session or contacts could not be restored. Check connection or sign in again." }
    finally { busy = false }
   }
   var sapphire by remember { mutableStateOf(true) }
   var attachments by remember { mutableStateOf(false) }
   val accent = if (sapphire) Color(0xFF9BAEFF) else Color(0xFFD0AAFF)
   MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = Color(0xFF10162B), surface = Color(0xFF202A46), onSurface = Color(0xFFF2F4FF), onBackground = Color(0xFFF2F4FF))) {
    CompositionLocalProvider(LocalContentColor provides Color(0xFFF2F4FF)) {
    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding().background(Brush.verticalGradient(listOf(Color(0xFF10162B), Color(0xFF252044)))).padding(16.dp)) {
     Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(R.drawable.nightchat_logo), contentDescription = "NightChat logo", modifier = Modifier.size(48.dp))
      Text("NightChat", style = MaterialTheme.typography.headlineLarge)
     }
     Text("Experimental • No end-to-end encryption", color = accent)
     if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
     Spacer(Modifier.height(20.dp))
     if (attachments) {
      AlertDialog(onDismissRequest = { attachments = false }, title = { Text("Attachments") }, text = {
       Column {
        Text("Media upload is not connected yet.")
        listOf("Photos", "Videos", "Documents", "Audio").forEach { kind ->
         OutlinedButton({}, enabled = false) { Text(kind) }
        }
       }
      }, confirmButton = { TextButton({ attachments = false }) { Text("Close") } })
     }
     if (!preview) {
      Text("NightID", style = MaterialTheme.typography.headlineMedium)
      Text(if (createAccount) "Create a NightID account" else "Sign in with an existing NightID account.")
      if (!otpSent) Row {
       TextButton({ createAccount = false }, enabled = !busy && createAccount) { Text("Sign in") }
       TextButton({ createAccount = true }, enabled = !busy && !createAccount) { Text("Create account") }
      }
      OutlinedTextField(email, { email = it }, enabled = !busy && !otpSent, label = { Text("Email") })
      if (!otpSent) {
       Button({ runRequest {
        withContext(Dispatchers.IO) { api.requestCode(email.trim(), createAccount) }
        resendUntil = android.os.SystemClock.elapsedRealtime() + 60000
        otpSent = true
       } }, enabled = !busy && resendSeconds == 0L && android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) { Text("Send verification code") }
      } else {
       Text("Check your email for your six-digit code.")
       OutlinedTextField(otp, { otp = it.filter { ch -> ch in '0'..'9' }.take(6) }, enabled = !busy, label = { Text("6-digit code") }, keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword), visualTransformation = PasswordVisualTransformation())
       Button({ runRequest {
        withContext(Dispatchers.IO) { api.verifyCode(email.trim(), otp) }
        otp = ""
        otpSent = false
        connected = true
        preview = true
        tab = "Chats"
        val data = withContext(Dispatchers.IO) { api.contacts() }
        contacts = (0 until data.length()).map { data.getJSONObject(it) }
       } }, enabled = !busy && otp.length == 6) { Text("Verify and sign in") }
       OutlinedButton({ runRequest {
        withContext(Dispatchers.IO) { api.requestCode(email.trim(), createAccount) }
        otp = ""
        resendUntil = android.os.SystemClock.elapsedRealtime() + 60000
       } }, enabled = !busy && resendSeconds == 0L) { Text(if (resendSeconds > 0) "Resend in ${resendSeconds}s" else "Resend code") }
       OutlinedButton({ otp = ""; otpSent = false }, enabled = !busy) { Text("Change email") }
      }
      OutlinedButton({ preview = true }, enabled = !busy) { Text("Explore interface") }
     } else {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
       Text(tab, style = MaterialTheme.typography.headlineMedium)
       when(tab) {
        "Chats" -> {
         OutlinedTextField("", {}, enabled = false, label = { Text("Search chats") }, modifier = Modifier.fillMaxWidth())
         if (connected) {
          OutlinedButton({ runRequest {
           val data = withContext(Dispatchers.IO) { api.contacts() }
           contacts = (0 until data.length()).map { data.getJSONObject(it) }
          } }, enabled = !busy) { Text("Refresh contacts") }
          if (contacts.isEmpty()) Text("No accepted contacts.")
          contacts.forEach { contact ->
           val other = if (contact.getString("sender_id") == api.userId) contact.getString("recipient_id") else contact.getString("sender_id")
           OutlinedButton({ messages = emptyList(); draft = ""; selected = contact.getString("id"); tab = "Conversation" }, enabled = !busy) { Text("Contact " + other.take(8)) }
          }
         } else Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFF303B60)) {
          Column(Modifier.fillMaxWidth().padding(20.dp)) {
           Text("No connected account")
           Text("Real conversations will appear after NightID sign-in.")
           OutlinedButton({ tab = "Conversation" }) { Text("Preview conversation") }
          }
         }
        }
        "Conversation" -> {
         if (connected && selected.isNotEmpty()) {
          Text("Private contact • not E2EE")
          Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
           messages.forEach { msg ->
            val mine = msg.getString("sender_id") == api.userId
            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
             Surface(shape = RoundedCornerShape(20.dp), color = if (mine) Color(0xFF494477) else Color(0xFF303B60)) {
              Text(msg.getString("body"), Modifier.padding(12.dp))
             }
            }
           }
          }
          OutlinedTextField(draft, { if (it.length <= 2000) draft = it }, label = { Text("Message") }, modifier = Modifier.fillMaxWidth(), enabled = !busy)
          Button({ runRequest {
           val body = draft
           withContext(Dispatchers.IO) { api.send(selected, body) }
           draft = ""
           val data = withContext(Dispatchers.IO) { api.messages(selected) }
           messages = (0 until data.length()).map { data.getJSONObject(it) }.reversed()
          } }, enabled = !busy && draft.isNotBlank()) { Text("Send") }
         } else {
         Text("Conversation layout • no messages sent")
         Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF303B60)) { Text("Incoming message preview", Modifier.padding(16.dp)) }
         Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
          Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFF494477)) { Text("Outgoing message preview", Modifier.padding(16.dp)) }
         }
         Spacer(Modifier.weight(1f))
         Row {
          OutlinedButton({ attachments = true }) { Text("+") }
          OutlinedTextField("", {}, enabled = false, label = { Text("Message") }, modifier = Modifier.weight(1f))
          Button({}, enabled = false) { Text("Send") }
         }
         }
        }
        "Contacts" -> {
         if (connected) {
          Text("Accepted contacts only")
          OutlinedButton({ runRequest {
           val data = withContext(Dispatchers.IO) { api.contacts() }
           contacts = (0 until data.length()).map { data.getJSONObject(it) }
          } }, enabled = !busy) { Text("Refresh contacts") }
          Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
           if (contacts.isEmpty()) Text("No accepted contacts.")
           contacts.forEach { contact ->
            val other = if (contact.getString("sender_id") == api.userId) contact.getString("recipient_id") else contact.getString("sender_id")
            OutlinedButton({
             messages = emptyList(); draft = ""; selected = contact.getString("id"); tab = "Conversation"
            }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Contact " + other.take(8)) }
           }
          }
         } else Text("Sign in to view accepted contacts.")
         Text("New contact requests are not implemented yet.")
        }
        "Profile" -> {
         Text("NightID profile")
         Text(if (connected) email.ifBlank { "Signed in with NightID" } else "No connected account")
         if (connected) OutlinedButton({ runRequest {
          email = withContext(Dispatchers.IO) { api.accountEmail() }
         } }, enabled = !busy) { Text("Refresh account details") }
         OutlinedButton({}, enabled = false) { Text("Edit profile") }
        }
        "Privacy" -> {
         Text("Contact requests require approval.")
         Text("Blocking and reporting will be available after sign-in.")
         Text("End-to-end encryption is not implemented.")
         OutlinedButton({}, enabled = false) { Text("Blocked accounts") }
        }
        "Calls" -> Text("Voice and video calls are not implemented.")
        "Settings" -> {
         Text("Appearance")
         OutlinedButton({ tab = "Profile" }) { Text("Profile") }
         OutlinedButton({ tab = "Privacy" }) { Text("Privacy and safety") }
         Row { Text("Sapphire"); Switch(sapphire, { sapphire = it }) }
         Text("Private by default. Blocking and reporting require a connected account.")
         OutlinedButton({ runRequest {
          connected = false; selected = ""; messages = emptyList(); contacts = emptyList(); draft = ""
          otp = ""; otpSent = false; email = ""; preview = false
          try { withContext(Dispatchers.IO) { api.revokeSession() } }
          catch (e: kotlinx.coroutines.CancellationException) { throw e }
          catch (e: Exception) { error = "Signed out locally. Server session revocation could not be confirmed." }
         } }, enabled = !busy) { Text("Sign out / Return to NightID") }
        }
       }
      }
      NavigationBar(containerColor = Color(0xFF202A46)) {
       listOf("Chats", "Contacts", "Calls", "Settings").forEach { item ->
        NavigationBarItem(selected = tab == item, onClick = { if (!busy) { selected = ""; messages = emptyList(); draft = ""; tab = item } }, icon = { Icon(when(item) { "Chats" -> Icons.Filled.Email; "Contacts" -> Icons.Filled.Person; "Calls" -> Icons.Filled.Call; else -> Icons.Filled.Settings }, contentDescription = item) }, label = { Text(item) })
       }
      }
     }
    }
   }
  }
 }
 }
}
