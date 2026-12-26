package com.example.launcher.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.model.CustomAppOverride
import com.example.launcher.model.DeviceTelemetryState
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherSettings
import com.example.launcher.model.RecentAppItem
import com.example.launcher.model.WidgetType
import com.example.ui.theme.LocalNightXOSGlass
import java.util.Locale

@Composable
fun SpotlightSearchOverlay(
    visible: Boolean,
    query: String,
    allApps: List<LauncherApp>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    resolveBadge: (LauncherApp) -> Int,
    onQueryChange: (String) -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onToggleDarkMode: () -> Unit,
    onOpenStudio: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenWidgetPicker: () -> Unit,
    onSearchWeb: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            initialOffsetY = { -it / 6 },
            animationSpec = spring(dampingRatio = settings.animationFeel.damping, stiffness = settings.animationFeel.stiffness),
        ),
        exit = fadeOut() + slideOutVertically { -it / 6 },
    ) {
        val suggestions = remember(allApps) { allApps.take(8) }
        val results = remember(query, allApps, overrides) {
            val q = query.trim().lowercase(Locale.getDefault())
            if (q.isEmpty()) emptyList()
            else allApps.filter { app ->
                val lbl = overrides[app.id]?.customLabel ?: app.label
                lbl.lowercase(Locale.getDefault()).contains(q) || app.category.title.lowercase(Locale.getDefault()).contains(q)
            }.take(18)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.scrim)
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        strong = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("spotlight_input"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.textSecondary, modifier = Modifier.size(20.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (query.isEmpty()) {
                                    Text("Search apps & actions", style = MaterialTheme.typography.bodyLarge, color = glass.textSecondary)
                                }
                                BasicTextField(
                                    value = query,
                                    onValueChange = onQueryChange,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                                    singleLine = true,
                                    cursorBrush = SolidColor(glass.accent),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = glass.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 8.dp, vertical = 12.dp),
                    )
                }

                if (query.isBlank()) {
                    // NightXOS Suggestions Card
                    GlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        strong = true,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text("Suggestions", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                            for (rowStart in listOf(0, 4)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround,
                                ) {
                                    suggestions.drop(rowStart).take(4).forEach { app ->
                                        AppIconItem(
                                            app = app,
                                            settings = settings,
                                            override = overrides[app.id],
                                            nativeIcon = getNativeIcon(app.id),
                                            badgeCount = resolveBadge(app),
                                            isEditMode = false,
                                            jiggleSeed = 0,
                                            showLabel = true,
                                            iconSize = 50.dp,
                                            onClick = { onLaunchApp(app) },
                                            onLongClick = {},
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Actions
                    GlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        strong = true,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Quick Actions",
                                style = MaterialTheme.typography.labelLarge,
                                color = glass.textSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                            )
                            SpotlightActionRow(Icons.Rounded.AutoAwesome, "Customize NightXOS Studio", "Icons, badges, gestures & theme") {
                                onDismiss(); onOpenStudio()
                            }
                            SpotlightActionRow(
                                if (glass.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                if (glass.isDark) "Switch to Light Mode" else "Switch to Dark Mode",
                                "Updates theme and matched glass surfaces",
                            ) { onToggleDarkMode(); onDismiss() }
                            SpotlightActionRow(Icons.Rounded.FlashlightOn, "Toggle Flashlight", "Control device torch hardware") {
                                onToggleFlashlight()
                            }
                            SpotlightActionRow(Icons.Rounded.Add, "Add Home Screen Widget", "Clock, Health, Media, Smart Stack") {
                                onDismiss(); onOpenWidgetPicker()
                            }
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(results, key = { it.id }) { app ->
                            GlassSurface(
                                shape = RoundedCornerShape(18.dp),
                                strong = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onLaunchApp(app) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    AppIconGlyphTile(
                                        app = app, style = settings.iconStyle, shape = settings.iconShape,
                                        override = overrides[app.id], nativeIcon = getNativeIcon(app.id),
                                        accentColor = glass.accent, size = 42.dp,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(overrides[app.id]?.customLabel ?: app.label, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                                        Text(app.category.title, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                                    }
                                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = glass.textSecondary, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        item {
                            GlassSurface(
                                shape = RoundedCornerShape(18.dp),
                                strong = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSearchWeb(query) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(Icons.Rounded.Search, contentDescription = null, tint = glass.accent)
                                    Text("Search web for \"$query\"", style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpotlightActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(glass.accent.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
        }
    }
}

@Composable
fun ControlCenterOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    telemetry: DeviceTelemetryState,
    isMediaPlaying: Boolean,
    trackIndex: Int,
    onTogglePlay: () -> Unit,
    onStepTrack: (Int) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenDefaultHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(
            initialOffsetY = { -it / 4 },
            animationSpec = spring(dampingRatio = settings.animationFeel.damping, stiffness = settings.animationFeel.stiffness),
        ),
        exit = fadeOut() + slideOutVertically { -it / 4 },
    ) {
        val track = nightXOSTracks[trackIndex % nightXOSTracks.size]
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.scrim)
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Header status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Control Center",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                    GlassSurface(shape = CircleShape, strong = true) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                                contentDescription = "Battery",
                                tint = if (telemetry.isCharging) Color(0xFF10B981) else glass.textPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Text("${telemetry.batteryPercent}%", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
                        }
                    }
                }

                // Connectivity + Media row
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        strong = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                CCOrbToggle(Icons.Rounded.Wifi, "Wi-Fi", true, Color(0xFF0A84FF), onOpenWifi)
                                CCOrbToggle(Icons.Rounded.Bluetooth, "Bluetooth", true, Color(0xFF0A84FF), onOpenBluetooth)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                CCOrbToggle(
                                    if (glass.isDark) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    "Theme",
                                    glass.isDark,
                                    Color(0xFF6366F1),
                                    onToggleDarkMode,
                                )
                                CCOrbToggle(
                                    Icons.Rounded.NightlightRound,
                                    "Focus",
                                    settings.focusModeEnabled,
                                    Color(0xFFA855F7),
                                    onToggleFocus,
                                )
                            }
                        }
                    }

                    GlassSurface(
                        shape = RoundedCornerShape(26.dp),
                        strong = true,
                        modifier = Modifier
                            .weight(1f)
                            .height(152.dp),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(track.title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 1)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { onStepTrack(-1) }) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = glass.textPrimary)
                                }
                                IconButton(onClick = onTogglePlay) {
                                    Icon(if (isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, contentDescription = "Play/Pause", tint = glass.accent, modifier = Modifier.size(30.dp))
                                }
                                IconButton(onClick = { onStepTrack(1) }) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = glass.textPrimary)
                                }
                            }
                        }
                    }
                }

                // Brightness & Volume Sliders
                GlassSurface(
                    shape = RoundedCornerShape(26.dp),
                    strong = true,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Brightness6, contentDescription = "Display Brightness", tint = glass.textPrimary, modifier = Modifier.size(20.dp))
                            Slider(
                                value = telemetry.brightnessPreview,
                                onValueChange = onBrightnessChange,
                                valueRange = 0.2f..1f,
                                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = glass.accent),
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Media Volume", tint = glass.textPrimary, modifier = Modifier.size(20.dp))
                            Slider(
                                value = telemetry.volumeFraction,
                                onValueChange = onVolumeChange,
                                colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = glass.accent),
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Bottom Utility Pills
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CCWideActionButton(
                        icon = if (telemetry.flashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        label = if (telemetry.flashlightOn) "Torch On" else "Torch",
                        active = telemetry.flashlightOn,
                        activeColor = Color(0xFFF59E0B),
                        onClick = onToggleFlashlight,
                        modifier = Modifier.weight(1f),
                    )
                    CCWideActionButton(
                        icon = Icons.Rounded.AutoAwesome,
                        label = "Studio",
                        active = true,
                        activeColor = glass.accent,
                        onClick = { onDismiss(); onOpenStudio() },
                        modifier = Modifier.weight(1f),
                    )
                    CCWideActionButton(
                        icon = Icons.Rounded.Home,
                        label = if (telemetry.isDefaultHome) "Default" else "Set Home",
                        active = telemetry.isDefaultHome,
                        activeColor = Color(0xFF10B981),
                        onClick = onOpenDefaultHome,
                        modifier = Modifier.weight(1f),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                ) {
                    Text("Close", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
    }
}

@Composable
private fun CCOrbToggle(
    icon: ImageVector,
    contentDesc: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(54.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else glass.textSecondary.copy(alpha = 0.22f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = if (active) Color.White else glass.textPrimary,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun CCWideActionButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    GlassSurface(
        shape = RoundedCornerShape(22.dp),
        strong = true,
        tintColor = if (active) activeColor.copy(alpha = 0.28f) else null,
        modifier = modifier
            .height(68.dp)
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = if (active) activeColor else glass.textPrimary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = glass.textPrimary, maxLines = 1)
        }
    }
}

@Composable
fun RecentAppsSwitcherOverlay(
    visible: Boolean,
    recentApps: List<RecentAppItem>,
    appMap: Map<String, LauncherApp>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    onLaunchRecent: (RecentAppItem) -> Unit,
    onDismissRecent: (String) -> Unit,
    onClearAll: () -> Unit,
    onGoHome: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(
            initialScale = 1.08f,
            animationSpec = spring(dampingRatio = settings.animationFeel.damping, stiffness = settings.animationFeel.stiffness),
        ),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xB803060E))
                .statusBarsPadding()
                .navigationBarsPadding()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onGoHome,
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Recent Apps",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                    )
                    if (recentApps.isNotEmpty()) {
                        GlassSurface(
                            shape = CircleShape,
                            tintColor = Color(0x40FFFFFF),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable(onClick = onClearAll)
                                .testTag("clear_recents_button"),
                        ) {
                            Text(
                                text = "Clear All",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            )
                        }
                    }
                }

                if (recentApps.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text("No Recent Apps", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Text(
                            "Apps you launch appear here for instant switching",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center,
                        )
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 36.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        items(recentApps, key = { it.appId }) { item ->
                            var dragY by remember { mutableFloatStateOf(0f) }
                            val animatedOffsetY by animateFloatAsState(
                                targetValue = dragY,
                                animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                                label = "recent_card_drag",
                            )
                            val cardAlpha = (1f - (-animatedOffsetY / 380f).coerceIn(0f, 0.85f))
                            val app = appMap[item.appId]
                            val accent = Color(item.accentHex)

                            Column(
                                modifier = Modifier
                                    .width(238.dp)
                                    .graphicsLayer {
                                        translationY = animatedOffsetY
                                        alpha = cardAlpha
                                        val s = (1f - (-animatedOffsetY / 900f).coerceIn(0f, 0.2f))
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .pointerInput(item.appId) {
                                        detectVerticalDragGestures(
                                            onVerticalDrag = { _, dy ->
                                                if (dragY + dy <= 10f) dragY += dy
                                            },
                                            onDragEnd = {
                                                if (dragY < -140f) {
                                                    onDismissRecent(item.appId)
                                                }
                                                dragY = 0f
                                            },
                                            onDragCancel = { dragY = 0f },
                                        )
                                    }
                                    .clickable { onLaunchRecent(item) },
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    if (app != null) {
                                        AppIconGlyphTile(
                                            app = app,
                                            style = settings.iconStyle,
                                            shape = settings.iconShape,
                                            override = overrides[app.id],
                                            nativeIcon = getNativeIcon(app.id),
                                            accentColor = glass.accent,
                                            size = 34.dp,
                                        )
                                    }
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(onClick = { onDismissRecent(item.appId) }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Close ${item.label}", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                    }
                                }
                                // App card preview snapshot surface
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(390.dp)
                                        .clip(RoundedCornerShape(30.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    accent.copy(alpha = 0.36f),
                                                    Color(0xFF0E1322),
                                                    Color(0xFF060911),
                                                )
                                            )
                                        )
                                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(30.dp))
                                        .padding(20.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(68.dp)
                                                    .height(10.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.28f))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(10.dp)
                                                    .clip(CircleShape)
                                                    .background(accent)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(0.75f)
                                                    .height(14.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White.copy(alpha = 0.2f))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(64.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(Color.White.copy(alpha = 0.08f))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(0.9f)
                                                    .height(64.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(Color.White.copy(alpha = 0.06f))
                                            )
                                        }
                                        Column {
                                            Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                                            Text("Swipe up to close", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Home indicator
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Tap outside to return Home",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.58f),
                    )
                    Box(
                        modifier = Modifier
                            .width(126.dp)
                            .height(4.5.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.55f))
                            .clickable(onClick = onGoHome)
                    )
                }
            }
        }
    }
}

@Composable
fun WidgetPickerOverlay(
    visible: Boolean,
    settings: LauncherSettings,
    onAddWidget: (WidgetType) -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.BottomCenter,
        ) {
            GlassSurface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                strong = true,
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.72f)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("Widget Gallery", style = MaterialTheme.typography.headlineMedium, color = glass.textPrimary)
                            Text("Tap any widget to add it to this page", style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close widget picker", tint = glass.textPrimary)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(WidgetType.entries) { type ->
                            GlassSurface(
                                shape = RoundedCornerShape(22.dp),
                                tintColor = glass.textSecondary.copy(alpha = 0.1f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onAddWidget(type) }
                                    .testTag("pick_widget_${type.name.lowercase()}"),
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = if (type.isWide) "4×2 Wide" else "2×2 Small",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.accent,
                                        )
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = glass.accent, modifier = Modifier.size(18.dp))
                                    }
                                    Text(type.label, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
                                    Text(type.description, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary, maxLines = 2)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
