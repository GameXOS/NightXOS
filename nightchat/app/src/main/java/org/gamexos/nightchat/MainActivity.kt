package org.gamexos.nightchat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent {
   var tab by remember { mutableStateOf("Chats") }
   var preview by remember { mutableStateOf(false) }
   var sapphire by remember { mutableStateOf(true) }
   var attachments by remember { mutableStateOf(false) }
   val accent = if (sapphire) Color(0xFF9BAEFF) else Color(0xFFD0AAFF)
   MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = Color(0xFF10162B), surface = Color(0xFF202A46))) {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF10162B), Color(0xFF252044)))).padding(16.dp)) {
     Text("NightChat", style = MaterialTheme.typography.headlineLarge)
     Text("Experimental • UI preview", color = accent)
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
      Text("Account access is not available yet.")
      OutlinedTextField("", {}, enabled = false, label = { Text("Email") })
      OutlinedTextField("", {}, enabled = false, label = { Text("Password") })
      Button({}, enabled = false) { Text("Sign in") }
      OutlinedButton({ preview = true }) { Text("Explore interface") }
     } else {
      Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
       Text(tab, style = MaterialTheme.typography.headlineMedium)
       when(tab) {
        "Chats" -> {
         OutlinedTextField("", {}, enabled = false, label = { Text("Search chats") }, modifier = Modifier.fillMaxWidth())
         Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFF303B60)) {
          Column(Modifier.fillMaxWidth().padding(20.dp)) {
           Text("No connected account")
           Text("Real conversations will appear after NightID sign-in.")
           OutlinedButton({ tab = "Conversation" }) { Text("Preview conversation") }
          }
         }
        }
        "Conversation" -> {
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
        "Contacts" -> {
         Text("Accepted contacts will appear here after sign-in.")
         OutlinedButton({}, enabled = false) { Text("Add contact") }
        }
        "Profile" -> {
         Text("NightID profile")
         Text("No connected account")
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
         OutlinedButton({ preview = false }) { Text("Return to NightID") }
        }
       }
      }
      NavigationBar(containerColor = Color(0xFF202A46)) {
       listOf("Chats", "Contacts", "Calls", "Settings").forEach { item ->
        NavigationBarItem(selected = tab == item, onClick = { tab = item }, icon = { Text(item.take(1)) }, label = { Text(item) })
       }
      }
     }
    }
   }
  }
 }
}
