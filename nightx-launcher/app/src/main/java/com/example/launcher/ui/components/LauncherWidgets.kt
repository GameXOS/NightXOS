package com.example.launcher.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WbCloudy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.model.DeviceTelemetryState
import com.example.launcher.model.LauncherSettings
import com.example.launcher.model.MiniAppType
import com.example.launcher.model.WidgetData
import com.example.launcher.model.WidgetStyle
import com.example.launcher.model.WidgetType
import com.example.ui.theme.LocalNightXOSGlass
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DemoTrack(val title: String, val artist: String, val startHex: Long, val endHex: Long)

val nightXOSTracks = listOf(
    DemoTrack("Midnight Orbit", "NightXOS Radio", 0xFF312E81, 0xFF06B6D4),
    DemoTrack("Glass Horizon", "Lumen Echo", 0xFF831843, 0xFFF43F5E),
    DemoTrack("Velvet Static", "Aether Pulse", 0xFF14532D, 0xFF10B981),
    DemoTrack("Silver Drift", "Kestrel FM", 0xFF4C1D95, 0xFFA855F7),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherWidgetCard(
    widget: WidgetData,
    settings: LauncherSettings,
    telemetry: DeviceTelemetryState,
    quickNote: String,
    isMediaPlaying: Boolean,
    trackIndex: Int,
    isEditMode: Boolean,
    jiggleSeed: Int,
    onTogglePlay: () -> Unit,
    onStepTrack: (Int) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenMiniApp: (MiniAppType) -> Unit,
    onLongClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    val jiggle = rememberJiggleAngle(isEditMode && !settings.reduceMotion, jiggleSeed) * 0.45f
    val widgetShape = RoundedCornerShape(24.dp)

    val bgBrush = when (settings.widgetStyle) {
        WidgetStyle.SOLID -> Brush.verticalGradient(
            listOf(
                if (glass.isDark) Color(0xFF141824) else Color(0xFFFFFFFF),
                if (glass.isDark) Color(0xFF0D101A) else Color(0xFFF1F5F9),
            )
        )
        WidgetStyle.TINTED -> Brush.linearGradient(
            listOf(
                glass.accent.copy(alpha = (settings.widgetOpacity * 0.52f).coerceIn(0.2f, 0.7f)),
                (if (glass.isDark) Color(0xFF0B1020) else Color(0xFFEFF6FF)).copy(alpha = settings.widgetOpacity.coerceIn(0.45f, 0.92f)),
            )
        )
        WidgetStyle.OUTLINE -> Brush.verticalGradient(
            listOf(
                (if (glass.isDark) Color.Black else Color.White).copy(alpha = 0.22f),
                (if (glass.isDark) Color.Black else Color.White).copy(alpha = 0.14f),
            )
        )
        WidgetStyle.FROSTED -> Brush.verticalGradient(
            listOf(
                glass.surfaceWidget.copy(alpha = settings.widgetOpacity.coerceIn(0.32f, 0.94f)),
                glass.surfaceWidget.copy(alpha = (settings.widgetOpacity * 0.88f).coerceIn(0.26f, 0.90f)),
            )
        )
    }

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = jiggle }
            .combinedClickable(
                onClick = {
                    when (widget.type) {
                        WidgetType.CLOCK -> onOpenMiniApp(MiniAppType.CLOCK)
                        WidgetType.WEATHER -> onOpenMiniApp(MiniAppType.WEATHER)
                        WidgetType.NOTES -> onOpenMiniApp(MiniAppType.NOTES)
                        WidgetType.CALENDAR -> onOpenMiniApp(MiniAppType.CLOCK)
                        WidgetType.BATTERY -> onOpenStudio()
                        else -> Unit
                    }
                },
                onLongClick = onLongClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(widgetShape)
                    .background(bgBrush)
                    .border(
                        width = if (settings.widgetStyle == WidgetStyle.OUTLINE) 1.2.dp else 0.75.dp,
                        color = if (settings.widgetStyle == WidgetStyle.OUTLINE) glass.accent.copy(alpha = 0.5f) else glass.borderGlass,
                        shape = widgetShape,
                    )
                    .padding(14.dp),
            ) {
                when (widget.type) {
                    WidgetType.CLOCK -> ClockWidgetContent()
                    WidgetType.WEATHER -> WeatherWidgetContent()
                    WidgetType.BATTERY -> BatteryTelemetryWidgetContent(telemetry)
                    WidgetType.CALENDAR -> CalendarWidgetContent()
                    WidgetType.MEDIA -> MediaWidgetContent(
                        isPlaying = isMediaPlaying,
                        trackIndex = trackIndex,
                        onTogglePlay = onTogglePlay,
                        onStepTrack = onStepTrack,
                    )
                    WidgetType.QUICK_TOGGLES -> QuickTogglesWidgetContent(
                        isDark = glass.isDark,
                        focusOn = settings.focusModeEnabled,
                        flashlightOn = telemetry.flashlightOn,
                        onToggleDarkMode = onToggleDarkMode,
                        onToggleFocus = onToggleFocus,
                        onToggleFlashlight = onToggleFlashlight,
                        onOpenStudio = onOpenStudio,
                    )
                    WidgetType.NOTES -> QuickNoteWidgetContent(quickNote)
                    WidgetType.SMART_STACK -> SmartStackWidgetContent(
                        telemetry = telemetry,
                        quickNote = quickNote,
                        isPlaying = isMediaPlaying,
                        trackIndex = trackIndex,
                        onTogglePlay = onTogglePlay,
                        onStepTrack = onStepTrack,
                    )
                }
            }

            if (isEditMode && onRemove != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .minimumInteractiveComponentSize()
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6D1D5DB))
                        .border(0.75.dp, Color(0x66000000), CircleShape)
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove ${widget.type.label} widget",
                        tint = Color(0xFF111827),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        if (settings.showLabels) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = widget.type.label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                color = glass.textOnWallpaper.copy(alpha = 0.9f),
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ClockWidgetContent() {
    val glass = LocalNightXOSGlass.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }
    val timeStr = remember(nowMillis / 1000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val secStr = remember(nowMillis / 1000L) {
        SimpleDateFormat("ss", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateStr = remember(nowMillis / 60_000L) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMillis))
    }
    val secProgress = remember(nowMillis / 1000L) {
        Calendar.getInstance().get(Calendar.SECOND) / 60f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * 0.48f
            drawCircle(
                color = glass.accent.copy(alpha = 0.14f),
                radius = radius,
                style = Stroke(width = 6f),
            )
            drawArc(
                color = glass.accent,
                startAngle = -90f,
                sweepAngle = secProgress * 360f,
                useCenter = false,
                style = Stroke(width = 6f, cap = StrokeCap.Round),
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
            )
        }
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = timeStr,
                fontFamily = MonoFontFamily,
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = glass.textPrimary,
                letterSpacing = (-1).sp,
            )
            Text(
                text = ":$secStr · $dateStr",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun WeatherWidgetContent() {
    val glass = LocalNightXOSGlass.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "NightXOS",
                style = MaterialTheme.typography.labelLarge,
                color = glass.textPrimary,
                maxLines = 1,
            )
            Icon(
                imageVector = Icons.Rounded.WbCloudy,
                contentDescription = "Partly cloudy",
                tint = glass.accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = "21°",
            fontSize = 40.sp,
            fontWeight = FontWeight.Light,
            color = glass.textPrimary,
            letterSpacing = (-1.5).sp,
        )
        Column {
            Text(
                text = "Clear Breeze",
                style = MaterialTheme.typography.labelMedium,
                color = glass.textPrimary,
            )
            Text(
                text = "H:24°  L:15°",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textSecondary,
            )
        }
    }
}

@Composable
private fun BatteryTelemetryWidgetContent(telemetry: DeviceTelemetryState) {
    val glass = LocalNightXOSGlass.current
    val batteryColor = when {
        telemetry.isCharging -> Color(0xFF10B981)
        telemetry.batteryPercent <= 20 -> Color(0xFFFF3B30)
        else -> glass.accent
    }
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Health",
                style = MaterialTheme.typography.labelLarge,
                color = glass.textPrimary,
            )
            Icon(
                imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                contentDescription = "Battery status",
                tint = batteryColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = "${telemetry.batteryPercent}%",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = MonoFontFamily,
            color = glass.textPrimary,
        )
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            MiniGaugeRow("RAM", (telemetry.ramUsedGb / telemetry.ramTotalGb).coerceIn(0f, 1f), glass.accent)
            MiniGaugeRow("Disk", (telemetry.storageUsedGb / telemetry.storageTotalGb).coerceIn(0f, 1f), Color(0xFF818CF8))
        }
    }
}

@Composable
private fun MiniGaugeRow(label: String, progress: Float, color: Color) {
    val glass = LocalNightXOSGlass.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textSecondary,
            modifier = Modifier.width(28.dp),
        )
        LinearProgressIndicator(
            progress = { progress },
            color = color,
            trackColor = glass.textSecondary.copy(alpha = 0.2f),
            modifier = Modifier
                .weight(1f)
                .height(5.dp)
                .clip(CircleShape),
        )
    }
}

@Composable
private fun CalendarWidgetContent() {
    val glass = LocalNightXOSGlass.current
    val cal = remember { Calendar.getInstance() }
    val weekday = remember {
        cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault())?.uppercase() ?: "FRIDAY"
    }
    val dayNum = remember { cal.get(Calendar.DAY_OF_MONTH).toString() }
    val month = remember {
        cal.getDisplayName(Calendar.MONTH, Calendar.SHORT, Locale.getDefault()) ?: "Dec"
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = weekday,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFFFF453A),
                letterSpacing = 0.8.sp,
            )
            Text(
                text = dayNum,
                fontSize = 38.sp,
                fontWeight = FontWeight.Light,
                color = glass.textPrimary,
                lineHeight = 40.sp,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(glass.accent.copy(alpha = 0.16f))
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Text(
                text = "$month · NightXOS Build",
                style = MaterialTheme.typography.labelSmall,
                color = glass.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MediaWidgetContent(
    isPlaying: Boolean,
    trackIndex: Int,
    onTogglePlay: () -> Unit,
    onStepTrack: (Int) -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    val track = nightXOSTracks[trackIndex % nightXOSTracks.size]
    val inf = rememberInfiniteTransition(label = "eq")
    val barAnim by inf.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520, easing = LinearEasing), RepeatMode.Reverse),
        label = "eq_bar",
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(Color(track.startHex), Color(track.endHex)))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = "Album art",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = glass.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textSecondary,
                    maxLines = 1,
                )
            }
            // Equalizer indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier.height(18.dp),
            ) {
                listOf(0.6f, 1.0f, 0.45f).forEachIndexed { i, mult ->
                    val h = if (isPlaying) ((barAnim * mult + i * 0.15f) % 1f).coerceAtLeast(0.2f) else 0.2f
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .fillMaxHeight(h)
                            .clip(CircleShape)
                            .background(glass.accent)
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onStepTrack(-1) }) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track", tint = glass.textPrimary)
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(glass.accent)
                    .clickable(onClick = onTogglePlay),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color(0xFF04070F),
                    modifier = Modifier.size(24.dp),
                )
            }
            IconButton(onClick = { onStepTrack(1) }) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next track", tint = glass.textPrimary)
            }
        }
    }
}

@Composable
private fun QuickTogglesWidgetContent(
    isDark: Boolean,
    focusOn: Boolean,
    flashlightOn: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenStudio: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "NightXOS Quick Control",
            style = MaterialTheme.typography.labelLarge,
            color = glass.textPrimary,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            QuickWidgetPill(
                label = if (isDark) "Dark" else "Light",
                icon = if (isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                active = isDark,
                activeColor = Color(0xFF6366F1),
                onClick = onToggleDarkMode,
                modifier = Modifier.weight(1f),
            )
            QuickWidgetPill(
                label = "Focus",
                icon = Icons.Rounded.NightlightRound,
                active = focusOn,
                activeColor = Color(0xFFA855F7),
                onClick = onToggleFocus,
                modifier = Modifier.weight(1f),
            )
            QuickWidgetPill(
                label = "Torch",
                icon = if (flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                active = flashlightOn,
                activeColor = Color(0xFFF59E0B),
                onClick = onToggleFlashlight,
                modifier = Modifier.weight(1f),
            )
            QuickWidgetPill(
                label = "Studio",
                icon = Icons.Rounded.AutoAwesome,
                active = true,
                activeColor = glass.accent,
                onClick = onOpenStudio,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickWidgetPill(
    label: String,
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (active) activeColor.copy(alpha = 0.24f) else glass.textSecondary.copy(alpha = 0.14f))
            .border(
                width = 0.75.dp,
                color = if (active) activeColor.copy(alpha = 0.65f) else glass.borderGlass,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else glass.textPrimary,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = glass.textPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun QuickNoteWidgetContent(note: String) {
    val glass = LocalNightXOSGlass.current
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Description,
                contentDescription = "Quick Note",
                tint = Color(0xFFFACC15),
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = "Quick Notes",
                style = MaterialTheme.typography.labelLarge,
                color = glass.textPrimary,
            )
        }
        Text(
            text = note.ifBlank { "Tap to write a note…" },
            style = MaterialTheme.typography.bodyMedium,
            color = glass.textSecondary,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = "Tap to edit",
            style = MaterialTheme.typography.labelSmall,
            color = glass.accent,
        )
    }
}

@Composable
private fun SmartStackWidgetContent(
    telemetry: DeviceTelemetryState,
    quickNote: String,
    isPlaying: Boolean,
    trackIndex: Int,
    onTogglePlay: () -> Unit,
    onStepTrack: (Int) -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    var stackIndex by remember { mutableIntStateOf(0) }
    val count = 3

    Box(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clickable { stackIndex = (stackIndex + 1) % count }
                    .testTag("smart_stack_cycle"),
            ) {
                AnimatedContent(
                    targetState = stackIndex,
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn()) togetherWith (slideOutVertically { -it / 2 } + fadeOut())
                    },
                    label = "smart_stack_anim",
                ) { idx ->
                    when (idx) {
                        0 -> MediaWidgetContent(isPlaying, trackIndex, onTogglePlay, onStepTrack)
                        1 -> BatteryTelemetryWidgetContent(telemetry)
                        else -> QuickNoteWidgetContent(quickNote)
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                repeat(count) { i ->
                    Box(
                        modifier = Modifier
                            .size(width = 4.dp, height = if (i == stackIndex) 14.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (i == stackIndex) glass.accent else glass.textSecondary.copy(alpha = 0.4f))
                    )
                }
            }
        }
    }
}
