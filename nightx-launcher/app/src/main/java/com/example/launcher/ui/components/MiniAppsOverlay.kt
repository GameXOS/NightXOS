package com.example.launcher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.model.MiniAppType
import com.example.ui.theme.LocalNightXOSGlass
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun MiniAppSheetOverlay(
    type: MiniAppType?,
    quickNote: String,
    focusEnabled: Boolean,
    appCount: Int,
    batteryPercent: Int,
    onNoteChange: (String) -> Unit,
    onToggleFocus: () -> Unit,
    onToggleThemeFromTerminal: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = type != null,
        enter = fadeIn() + scaleIn(initialScale = 0.85f, animationSpec = spring(dampingRatio = 0.82f, stiffness = 380f)),
        exit = fadeOut() + scaleOut(targetScale = 0.88f),
    ) {
        if (type != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(glass.scrim)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                GlassSurface(
                    shape = RoundedCornerShape(30.dp),
                    strong = true,
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = when (type) {
                                    MiniAppType.CALCULATOR -> "Calculator"
                                    MiniAppType.NOTES -> "Quick Notes"
                                    MiniAppType.CLOCK -> "World Clock"
                                    MiniAppType.WEATHER -> "Weather"
                                    MiniAppType.TERMINAL -> "NightXOS Shell"
                                    MiniAppType.FOCUS -> "Focus Mode"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = glass.textPrimary,
                            )
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close mini app", tint = glass.textPrimary)
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        when (type) {
                            MiniAppType.CALCULATOR -> CalculatorMiniApp()
                            MiniAppType.NOTES -> NotesMiniApp(quickNote, onNoteChange)
                            MiniAppType.CLOCK -> ClockMiniApp()
                            MiniAppType.WEATHER -> WeatherMiniApp()
                            MiniAppType.TERMINAL -> TerminalMiniApp(appCount, batteryPercent, onToggleThemeFromTerminal)
                            MiniAppType.FOCUS -> FocusMiniApp(focusEnabled, onToggleFocus)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorMiniApp() {
    val glass = LocalNightXOSGlass.current
    var display by remember { mutableStateOf("0") }
    var stored by remember { mutableStateOf<Double?>(null) }
    var op by remember { mutableStateOf<String?>(null) }
    var clearNext by remember { mutableStateOf(false) }

    fun evaluate(a: Double, b: Double, operator: String): Double = when (operator) {
        "+" -> a + b
        "−" -> a - b
        "×" -> a * b
        "÷" -> if (b != 0.0) a / b else 0.0
        else -> b
    }

    fun formatNum(v: Double): String {
        return if (v % 1.0 == 0.0 && kotlin.math.abs(v) < 1e12) v.toLong().toString()
        else String.format(Locale.US, "%.4f", v).trimEnd('0').trimEnd('.')
    }

    fun press(key: String) {
        when (key) {
            "C" -> { display = "0"; stored = null; op = null; clearNext = false }
            "±" -> { val n = display.toDoubleOrNull() ?: 0.0; display = formatNum(-n) }
            "%" -> { val n = display.toDoubleOrNull() ?: 0.0; display = formatNum(n / 100.0) }
            "+", "−", "×", "÷" -> {
                stored = display.toDoubleOrNull() ?: 0.0
                op = key
                clearNext = true
            }
            "=" -> {
                val a = stored ?: return
                val b = display.toDoubleOrNull() ?: 0.0
                val operator = op ?: return
                display = formatNum(evaluate(a, b, operator))
                stored = null
                op = null
                clearNext = true
            }
            "." -> {
                if (clearNext) { display = "0."; clearNext = false }
                else if (!display.contains(".")) display += "."
            }
            else -> {
                display = if (display == "0" || clearNext) {
                    clearNext = false; key
                } else (display + key).take(12)
            }
        }
    }

    val keys = listOf(
        listOf("C", "±", "%", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "−"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "="),
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.CenterEnd) {
            Text(display, fontFamily = MonoFontFamily, fontSize = 42.sp, fontWeight = FontWeight.Light, color = glass.textPrimary, maxLines = 1)
        }
        keys.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { key ->
                    val isOp = key in listOf("÷", "×", "−", "+", "=")
                    val isUtil = key in listOf("C", "±", "%")
                    val bg = when {
                        isOp -> Color(0xFFFF9F0A)
                        isUtil -> glass.textSecondary.copy(alpha = 0.28f)
                        else -> glass.textSecondary.copy(alpha = 0.14f)
                    }
                    Box(
                        modifier = Modifier
                            .weight(if (key == "0") 2f else 1f)
                            .height(58.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .clickable { press(key) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(key, fontSize = 22.sp, fontWeight = FontWeight.Medium, color = if (isOp) Color.White else glass.textPrimary)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesMiniApp(note: String, onNoteChange: (String) -> Unit) {
    val glass = LocalNightXOSGlass.current
    GlassSurface(
        shape = RoundedCornerShape(18.dp),
        tintColor = glass.textSecondary.copy(alpha = 0.1f),
        modifier = Modifier.fillMaxWidth().height(220.dp),
    ) {
        BasicTextField(
            value = note,
            onValueChange = onNoteChange,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary, lineHeight = 24.sp),
            cursorBrush = SolidColor(glass.accent),
            modifier = Modifier.fillMaxSize().padding(16.dp),
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text("Synced instantly with your Quick Notes home widget.", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
}

@Composable
private fun ClockMiniApp() {
    val glass = LocalNightXOSGlass.current
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) { while (true) { now = System.currentTimeMillis(); delay(1000L) } }
    val localTime = remember(now / 1000L) { SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(now)) }
    val zones = listOf("London" to "Europe/London", "New York" to "America/New_York", "Tokyo" to "Asia/Tokyo", "Istanbul" to "Europe/Istanbul")

    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
        Text(localTime, fontFamily = MonoFontFamily, fontSize = 38.sp, fontWeight = FontWeight.Bold, color = glass.accent)
        Canvas(modifier = Modifier.size(110.dp)) {
            val r = size.minDimension / 2f
            drawCircle(color = glass.textSecondary.copy(alpha = 0.16f), radius = r, style = Stroke(4f))
            val cal = Calendar.getInstance()
            val sAngle = Math.toRadians((cal.get(Calendar.SECOND) * 6 - 90).toDouble())
            val mAngle = Math.toRadians((cal.get(Calendar.MINUTE) * 6 - 90).toDouble())
            val hAngle = Math.toRadians(((cal.get(Calendar.HOUR) + cal.get(Calendar.MINUTE) / 60f) * 30 - 90).toDouble())
            drawLine(glass.textPrimary, center, Offset(center.x + (kotlin.math.cos(hAngle) * r * 0.5f).toFloat(), center.y + (kotlin.math.sin(hAngle) * r * 0.5f).toFloat()), strokeWidth = 6f, cap = StrokeCap.Round)
            drawLine(glass.textPrimary, center, Offset(center.x + (kotlin.math.cos(mAngle) * r * 0.72f).toFloat(), center.y + (kotlin.math.sin(mAngle) * r * 0.72f).toFloat()), strokeWidth = 4f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF9F0A), center, Offset(center.x + (kotlin.math.cos(sAngle) * r * 0.85f).toFloat(), center.y + (kotlin.math.sin(sAngle) * r * 0.85f).toFloat()), strokeWidth = 2.5f, cap = StrokeCap.Round)
        }
        zones.forEach { (city, tz) ->
            val fmt = SimpleDateFormat("HH:mm", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone(tz) }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(city, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
                Text(fmt.format(Date(now)), fontFamily = MonoFontFamily, style = MaterialTheme.typography.titleMedium, color = glass.textSecondary)
            }
        }
    }
}

@Composable
private fun WeatherMiniApp() {
    val glass = LocalNightXOSGlass.current
    val hourly = listOf("Now" to "21°", "13:00" to "22°", "16:00" to "24°", "19:00" to "19°", "22:00" to "16°")
    Column(verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("21°", fontSize = 52.sp, fontWeight = FontWeight.Light, color = glass.textPrimary)
                Text("Clear Breeze · H:24° L:15°", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
            }
            Icon(Icons.Rounded.WbCloudy, contentDescription = null, tint = glass.accent, modifier = Modifier.size(52.dp))
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            hourly.forEach { (hour, temp) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(hour, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Text(temp, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassSurface(shape = RoundedCornerShape(16.dp), tintColor = glass.textSecondary.copy(alpha = 0.1f), modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Humidity", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Text("48%", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                }
            }
            GlassSurface(shape = RoundedCornerShape(16.dp), tintColor = glass.textSecondary.copy(alpha = 0.1f), modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Wind", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    Text("12 km/h", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun TerminalMiniApp(appCount: Int, batteryPercent: Int, onThemeSwitch: (Boolean) -> Unit) {
    var input by remember { mutableStateOf("") }
    val lines = remember {
        mutableStateListOf(
            "NightXOS Kernel Shell v2.0",
            "Type 'help' for available commands.",
        )
    }

    fun run(cmd: String) {
        val trimmed = cmd.trim()
        if (trimmed.isEmpty()) return
        lines.add("> $trimmed")
        when (trimmed.lowercase(Locale.getDefault())) {
            "help" -> lines.add("Commands: status, apps, date, theme dark, theme light, clear")
            "status" -> lines.add("OS: NightXOS | Battery: $batteryPercent% | Apps: $appCount")
            "apps" -> lines.add("Indexed $appCount launchable & suite apps.")
            "date" -> lines.add(SimpleDateFormat("EEE, MMM d HH:mm:ss", Locale.getDefault()).format(Date()))
            "theme dark" -> { onThemeSwitch(true); lines.add("Switched to Night Dark mode.") }
            "theme light" -> { onThemeSwitch(false); lines.add("Switched to Daylight mode.") }
            "clear" -> lines.clear()
            else -> lines.add("Unknown command: $trimmed")
        }
        input = ""
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF04070F))
                .padding(12.dp),
        ) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(lines) { line ->
                    Text(
                        text = line,
                        fontFamily = MonoFontFamily,
                        fontSize = 12.sp,
                        color = if (line.startsWith(">")) Color(0xFF38BDF8) else Color(0xFF10B981),
                    )
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0B1120))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White, fontFamily = MonoFontFamily),
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFF38BDF8)),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Button(
                onClick = { run(input) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF38BDF8), contentColor = Color(0xFF04070F)),
            ) {
                Text("Run")
            }
        }
    }
}

@Composable
private fun FocusMiniApp(focusEnabled: Boolean, onToggleFocus: () -> Unit) {
    val glass = LocalNightXOSGlass.current
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (focusEnabled) Color(0xFFA855F7).copy(alpha = 0.28f) else glass.textSecondary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.NightlightRound, contentDescription = null, tint = if (focusEnabled) Color(0xFFA855F7) else glass.textSecondary, modifier = Modifier.size(36.dp))
        }
        Text(
            text = if (focusEnabled) "NightXOS Focus is Active" else "Focus Mode is Off",
            style = MaterialTheme.typography.titleLarge,
            color = glass.textPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Keeps your home screen calm and reflects Focus status across your Today View and Control Center.",
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
            textAlign = TextAlign.Center,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Enable Focus", style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
            Switch(
                checked = focusEnabled,
                onCheckedChange = { onToggleFocus() },
                colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFFA855F7)),
            )
        }
    }
}
