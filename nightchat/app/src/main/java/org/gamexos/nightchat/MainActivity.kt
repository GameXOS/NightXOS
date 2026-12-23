package org.gamexos.nightchat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent {
   MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFF9BAEFF), background = Color(0xFF10162B))) {
    Surface(modifier = Modifier.fillMaxSize()) {
     Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
      Text("NightChat", style = MaterialTheme.typography.headlineLarge)
      Text("NightID • Experimental 0.1")
      Text("Account access is not available in this build. No credentials are collected.")
      OutlinedTextField(value = "", onValueChange = {}, enabled = false, label = { Text("Email") })
      OutlinedTextField(value = "", onValueChange = {}, enabled = false, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation())
      Button(onClick = {}, enabled = false) { Text("Sign in") }
      Text("Private by default. Messaging requires accepted contacts.")
     }
    }
   }
  }
 }
}
