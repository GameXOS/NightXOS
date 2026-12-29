package com.example.launcher.ui.components

import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.launcher.model.AccentPreset
import com.example.launcher.model.AnimationFeel
import com.example.launcher.model.BadgeColorPreset
import com.example.launcher.model.BadgeStyle
import com.example.launcher.model.CustomAppOverride
import com.example.launcher.model.DeviceTelemetryState
import com.example.launcher.model.GestureAction
import com.example.launcher.model.IconShape
import com.example.launcher.model.IconStyle
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherSettings
import com.example.launcher.model.StudioTab
import com.example.launcher.model.ThemeMode
import com.example.launcher.model.WallpaperPreset
import com.example.launcher.model.WidgetStyle
import com.example.ui.theme.LocalNightXOSGlass
import java.util.Locale

@Composable
fun CustomizationStudioOverlay(
    visible: Boolean,
    activeTab: StudioTab,
    settings: LauncherSettings,
    allApps: List<LauncherApp>,
    dockAppIds: List<String>,
    overrides: Map<String, CustomAppOverride>,
    telemetry: DeviceTelemetryState,
    onSelectTab: (StudioTab) -> Unit,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onToggleDockApp: (String) -> Unit,
    onSetBadgeCount: (String, Int) -> Unit,
    onClearAllBadges: () -> Unit,
    onResetBadges: () -> Unit,
    onOpenWidgetPicker: () -> Unit,
    onAddBlankPage: () -> Unit,
    onResetLayout: () -> Unit,
    onOpenDefaultHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onUpdateSettings {
                it.copy(
                    wallpaperId = WallpaperPreset.CUSTOM.id,
                    customWallpaperUri = uri.toString(),
                )
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 3 },
        exit = fadeOut() + slideOutVertically { it / 3 },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(glass.scrim)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter,
        ) {
            GlassSurface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                strong = true,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(0.86f)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding(),
                ) {
                    // Top header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text("NightXOS Studio", style = MaterialTheme.typography.headlineMedium, color = glass.textPrimary)
                            Text("Customize your OS launcher experience", style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("studio_close_button")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close studio", tint = glass.textPrimary)
                        }
                    }

                    // Tab bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StudioTab.entries.forEach { tab ->
                            val selected = tab == activeTab
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(if (selected) glass.accent else glass.textSecondary.copy(alpha = 0.14f))
                                    .clickable { onSelectTab(tab) }
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                                    .testTag("studio_tab_${tab.name.lowercase()}"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF04070F) else glass.textPrimary,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        when (activeTab) {
                            StudioTab.LOOK -> {
                                item {
                                    StudioSection("Appearance Mode") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            ThemeMode.entries.forEach { mode ->
                                                ChipOption(
                                                    label = mode.label,
                                                    selected = settings.themeMode == mode,
                                                    onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        StudioSwitchRow("True AMOLED Black", "Pure black surfaces in dark mode", settings.amoledBlack) { v ->
                                            onUpdateSettings { it.copy(amoledBlack = v) }
                                        }
                                    }
                                }
                                item {
                                    StudioSection("Accent Palette") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            AccentPreset.entries.forEach { preset ->
                                                val selected = settings.accentId == preset.id
                                                Box(
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(40.dp)
                                                        .clip(CircleShape)
                                                        .background(Color(preset.hex))
                                                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.Transparent, CircleShape)
                                                        .clickable { onUpdateSettings { it.copy(accentId = preset.id) } },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (selected) Icon(Icons.Rounded.Check, contentDescription = preset.label, tint = Color.White, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    StudioSection("Wallpaper") {
                                        val isPreview = LocalInspectionMode.current
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            items(WallpaperPreset.entries.filter { it != WallpaperPreset.CUSTOM }) { wp ->
                                                val selected = settings.wallpaperId == wp.id
                                                val resId = wallpaperResFor(wp.id)
                                                val previewPainter = if (isPreview) painterResource(resId) else null
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier.clickable {
                                                        onUpdateSettings { it.copy(wallpaperId = wp.id) }
                                                    },
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(width = 86.dp, height = 136.dp)
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .border(if (selected) 2.5.dp else 1.dp, if (selected) glass.accent else glass.borderGlass, RoundedCornerShape(16.dp)),
                                                    ) {
                                                        AsyncImage(
                                                            model = resId,
                                                            contentDescription = wp.label,
                                                            placeholder = previewPainter,
                                                            error = previewPainter,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize(),
                                                        )
                                                        if (selected) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .align(Alignment.TopEnd)
                                                                    .padding(6.dp)
                                                                    .size(20.dp)
                                                                    .clip(CircleShape)
                                                                    .background(glass.accent),
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color(0xFF04070F), modifier = Modifier.size(13.dp))
                                                            }
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(5.dp))
                                                    Text(wp.label, style = MaterialTheme.typography.labelSmall, color = glass.textPrimary)
                                                }
                                            }
                                            item {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier.clickable {
                                                        photoPicker.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    },
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(width = 86.dp, height = 136.dp)
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .background(glass.textSecondary.copy(alpha = 0.16f))
                                                            .border(1.dp, glass.borderGlass, RoundedCornerShape(16.dp)),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Pick custom photo", tint = glass.accent)
                                                            Text("Photo", style = MaterialTheme.typography.labelSmall, color = glass.textPrimary)
                                                        }
                                                    }
                                                    Spacer(modifier = Modifier.height(5.dp))
                                                    Text("Gallery", style = MaterialTheme.typography.labelSmall, color = glass.textPrimary)
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        StudioSliderRow("Wallpaper Dim", "${(settings.wallpaperDim * 100).toInt()}%", settings.wallpaperDim, 0f..0.6f) { v ->
                                            onUpdateSettings { it.copy(wallpaperDim = v) }
                                        }
                                        StudioSwitchRow("Wallpaper Parallax", "Subtle depth motion when swiping pages", settings.wallpaperParallax) { v ->
                                            onUpdateSettings { it.copy(wallpaperParallax = v) }
                                        }
                                    }
                                }
                                item {
                                    StudioSection("Transition Physics") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            AnimationFeel.entries.forEach { feel ->
                                                ChipOption(
                                                    label = feel.label,
                                                    selected = settings.animationFeel == feel,
                                                    onClick = { onUpdateSettings { it.copy(animationFeel = feel) } },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        StudioSwitchRow("Reduce Motion", "Disable jiggle and parallax effects", settings.reduceMotion) { v ->
                                            onUpdateSettings { it.copy(reduceMotion = v) }
                                        }
                                    }
                                }
                            }

                            StudioTab.ICONS -> {
                                item {
                                    StudioSection("Icon Theme") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            IconStyle.entries.forEach { style ->
                                                val selected = settings.iconStyle == style
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(if (selected) glass.accent.copy(alpha = 0.2f) else glass.textSecondary.copy(alpha = 0.1f))
                                                        .border(1.dp, if (selected) glass.accent else Color.Transparent, RoundedCornerShape(16.dp))
                                                        .clickable { onUpdateSettings { it.copy(iconStyle = style) } }
                                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                ) {
                                                    Column {
                                                        Text(style.label, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
                                                        Text(style.subtitle, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                                                    }
                                                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = glass.accent)
                                                }
                                            }
                                        }
                                    }
                                }
                                item {
                                    StudioSection("Shape & Layout") {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            IconShape.entries.forEach { shape ->
                                                ChipOption(
                                                    label = shape.label,
                                                    selected = settings.iconShape == shape,
                                                    onClick = { onUpdateSettings { it.copy(iconShape = shape) } },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        StudioSliderRow("Icon Size", "${(settings.iconScale * 100).toInt()}%", settings.iconScale, 0.85f..1.15f) { v ->
                                            onUpdateSettings { it.copy(iconScale = v) }
                                        }
                                        StudioSliderRow("Dock Glass Opacity", "${(settings.dockOpacity * 100).toInt()}%", settings.dockOpacity, 0.28f..0.92f) { v ->
                                            onUpdateSettings { it.copy(dockOpacity = v) }
                                        }
                                        StudioSwitchRow("Show App Labels", "Display names under home screen icons", settings.showLabels) { v ->
                                            onUpdateSettings { it.copy(showLabels = v) }
                                        }
                                        StudioSwitchRow("Show Search Pill", "Display Spotlight pill above the dock", settings.showSearchPill) { v ->
                                            onUpdateSettings { it.copy(showSearchPill = v) }
                                        }
                                    }
                                }
                                item {
                                    StudioSection("Dock Shortcuts (up to 4)") {
                                        Text(
                                            text = "Tap any app to pin or unpin from the dock",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.textSecondary,
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            items(allApps.take(16), key = { it.id }) { app ->
                                                val pinned = app.id in dockAppIds
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (pinned) glass.accent.copy(alpha = 0.22f) else Color.Transparent)
                                                        .clickable { onToggleDockApp(app.id) }
                                                        .padding(8.dp),
                                                ) {
                                                    AppIconGlyphTile(
                                                        app = app, style = settings.iconStyle, shape = settings.iconShape,
                                                        override = overrides[app.id], nativeIcon = null, accentColor = glass.accent, size = 44.dp,
                                                    )
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(app.label, style = MaterialTheme.typography.labelSmall, color = glass.textPrimary, maxLines = 1)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            StudioTab.BADGES -> {
                                item {
                                    StudioSection("Custom Notification Badges") {
                                        StudioSwitchRow("Enable Badges", "Show custom badges on app icons", settings.showBadges) { v ->
                                            onUpdateSettings { it.copy(showBadges = v) }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                            BadgeStyle.entries.forEach { st ->
                                                ChipOption(
                                                    label = st.label,
                                                    selected = settings.badgeStyle == st,
                                                    onClick = { onUpdateSettings { it.copy(badgeStyle = st) } },
                                                    modifier = Modifier.weight(1f),
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                            BadgeColorPreset.entries.forEach { preset ->
                                                val color = if (preset == BadgeColorPreset.ACCENT) glass.accent else Color(preset.hex)
                                                val selected = settings.badgeColorId == preset.id
                                                Box(
                                                    modifier = Modifier
                                                        .minimumInteractiveComponentSize()
                                                        .size(36.dp)
                                                        .clip(CircleShape)
                                                        .background(color)
                                                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.Transparent, CircleShape)
                                                        .clickable { onUpdateSettings { it.copy(badgeColorId = preset.id) } },
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    if (selected) Icon(Icons.Rounded.Check, contentDescription = preset.label, tint = Color.White, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(onClick = onClearAllBadges, modifier = Modifier.weight(1f)) { Text("Clear All") }
                                            OutlinedButton(onClick = onResetBadges, modifier = Modifier.weight(1f)) { Text("Defaults") }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Badges are stored locally for privacy without intercepting other apps' notifications.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = glass.textSecondary,
                                        )
                                    }
                                }
                                item {
                                    StudioSection("Per-App Badge Counts") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            allApps.take(12).forEach { app ->
                                                val ov = overrides[app.id]
                                                val count = if (ov?.hideBadge == true) 0 else (ov?.badgeCount ?: app.defaultBadge)
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                ) {
                                                    AppIconGlyphTile(
                                                        app = app, style = settings.iconStyle, shape = settings.iconShape,
                                                        override = ov, nativeIcon = null, accentColor = glass.accent, size = 34.dp,
                                                    )
                                                    Text(app.label, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary, modifier = Modifier.weight(1f))
                                                    IconButton(onClick = { onSetBadgeCount(app.id, (count - 1).coerceAtLeast(0)) }) {
                                                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease badge", tint = glass.textPrimary)
                                                    }
                                                    Text(count.toString(), style = MaterialTheme.typography.titleSmall, color = glass.accent, modifier = Modifier.width(28.dp))
                                                    IconButton(onClick = { onSetBadgeCount(app.id, count + 1) }) {
                                                        Icon(Icons.Rounded.Add, contentDescription = "Increase badge", tint = glass.textPrimary)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            StudioTab.WIDGETS -> {
                                item {
                                    StudioSection("Widget Glass Styling") {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            WidgetStyle.entries.chunked(2).forEach { pair ->
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    pair.forEach { st ->
                                                        ChipOption(
                                                            label = st.label,
                                                            selected = settings.widgetStyle == st,
                                                            onClick = { onUpdateSettings { it.copy(widgetStyle = st) } },
                                                            modifier = Modifier.weight(1f),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        StudioSliderRow("Widget Opacity", "${(settings.widgetOpacity * 100).toInt()}%", settings.widgetOpacity, 0.35f..0.95f) { v ->
                                            onUpdateSettings { it.copy(widgetOpacity = v) }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { onDismiss(); onOpenWidgetPicker() },
                                            colors = ButtonDefaults.buttonColors(containerColor = glass.accent, contentColor = Color(0xFF04070F)),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Open Widget Gallery")
                                        }
                                    }
                                }
                            }

                            StudioTab.GESTURES -> {
                                item {
                                    StudioSection("Gesture Controls") {
                                        GestureMapperRow(
                                            title = "Swipe Down",
                                            subtitle = "Drag downward anywhere on Home",
                                            current = settings.swipeDownAction,
                                            onPick = { a -> onUpdateSettings { it.copy(swipeDownAction = a) } },
                                        )
                                        GestureMapperRow(
                                            title = "Swipe Up (Bottom Bar)",
                                            subtitle = "Quick flick goes Home; deep pull runs this",
                                            current = settings.swipeUpBottomAction,
                                            onPick = { a -> onUpdateSettings { it.copy(swipeUpBottomAction = a) } },
                                        )
                                        GestureMapperRow(
                                            title = "Double Tap",
                                            subtitle = "Double-tap empty wallpaper area",
                                            current = settings.doubleTapAction,
                                            onPick = { a -> onUpdateSettings { it.copy(doubleTapAction = a) } },
                                        )
                                        GestureMapperRow(
                                            title = "Pinch In",
                                            subtitle = "Two-finger pinch on Home Screen",
                                            current = settings.pinchInAction,
                                            onPick = { a -> onUpdateSettings { it.copy(pinchInAction = a) } },
                                        )
                                    }
                                }
                            }

                            StudioTab.SYSTEM -> {
                                item {
                                    StudioSection("NightXOS Launcher") {
                                        Text(
                                            text = if (telemetry.isDefaultHome) "NightXOS is set as your default Home screen."
                                            else "Set NightXOS as your default Android launcher to make it your permanent Home screen.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = glass.textSecondary,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Button(
                                            onClick = onOpenDefaultHome,
                                            colors = ButtonDefaults.buttonColors(containerColor = glass.accent, contentColor = Color(0xFF04070F)),
                                            modifier = Modifier.fillMaxWidth().testTag("set_default_home_button"),
                                        ) {
                                            Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(if (telemetry.isDefaultHome) "Manage Default Home" else "Set as Default Launcher")
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            OutlinedButton(onClick = onAddBlankPage, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Add Page")
                                            }
                                            OutlinedButton(onClick = onResetLayout, modifier = Modifier.weight(1f)) {
                                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Reset Grid")
                                            }
                                        }
                                    }
                                }
                                item {
                                    StudioSection("Live Device Diagnostics") {
                                        DiagnosticRow("Battery", "${telemetry.batteryPercent}%" + if (telemetry.isCharging) " · Charging" else "")
                                        DiagnosticRow("Memory (RAM)", String.format(Locale.US, "%.1f / %.1f GB", telemetry.ramUsedGb, telemetry.ramTotalGb))
                                        DiagnosticRow("Storage", String.format(Locale.US, "%.1f / %.1f GB", telemetry.storageUsedGb, telemetry.storageTotalGb))
                                        DiagnosticRow("Installed Catalog", "${allApps.size} apps indexed")
                                        DiagnosticRow("Launcher Build", "NightXOS 2.0 · Compliant Home")
                                    }
                                }
                            }
                        }
                        item { Spacer(modifier = Modifier.height(20.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioSection(title: String, content: @Composable () -> Unit) {
    val glass = LocalNightXOSGlass.current
    GlassSurface(
        shape = RoundedCornerShape(22.dp),
        tintColor = glass.textSecondary.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = glass.textPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            content()
        }
    }
}

@Composable
private fun ChipOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) glass.accent else glass.textSecondary.copy(alpha = 0.14f))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color(0xFF04070F) else glass.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StudioSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = glass.accent),
        )
    }
}

@Composable
private fun StudioSliderRow(
    title: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
            Text(valueLabel, style = MaterialTheme.typography.labelMedium, color = glass.accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(activeTrackColor = glass.accent, thumbColor = Color.White),
        )
    }
}

@Composable
private fun GestureMapperRow(
    title: String,
    subtitle: String,
    current: GestureAction,
    onPick: (GestureAction) -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall, color = glass.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            GestureAction.entries.forEach { action ->
                val selected = action == current
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(if (selected) glass.accent else glass.textSecondary.copy(alpha = 0.14f))
                        .clickable { onPick(action) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) Color(0xFF04070F) else glass.textPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    val glass = LocalNightXOSGlass.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = glass.textSecondary)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = glass.textPrimary)
    }
}

@Composable
fun AppContextMenuOverlay(
    app: LauncherApp?,
    inDock: Boolean,
    settings: LauncherSettings,
    override: CustomAppOverride?,
    nativeIcon: Drawable?,
    onCustomize: () -> Unit,
    onEnterEditMode: () -> Unit,
    onToggleDock: () -> Unit,
    onAddToHome: () -> Unit,
    onAppInfo: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(visible = app != null, enter = fadeIn(), exit = fadeOut()) {
        if (app != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(glass.scrim)
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 310.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AppIconGlyphTile(
                        app = app,
                        style = settings.iconStyle,
                        shape = settings.iconShape,
                        override = override,
                        nativeIcon = nativeIcon,
                        accentColor = glass.accent,
                        size = 76.dp,
                    )
                    Text(override?.customLabel ?: app.label, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    GlassSurface(shape = RoundedCornerShape(24.dp), strong = true, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            ContextMenuItem(Icons.Rounded.Tune, "Customize Icon & Badge", onCustomize)
                            ContextMenuItem(Icons.Rounded.Apps, "Edit Home Screen (Jiggle)", onEnterEditMode)
                            ContextMenuItem(Icons.Rounded.Home, if (inDock) "Remove from Dock" else "Pin to Dock", onToggleDock)
                            ContextMenuItem(Icons.Rounded.Add, "Add to Home Screen", onAddToHome)
                            ContextMenuItem(Icons.Rounded.Info, "App Info", onAppInfo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    val glass = LocalNightXOSGlass.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = glass.textPrimary)
        Icon(icon, contentDescription = null, tint = glass.accent, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun AppCustomizerDialog(
    app: LauncherApp?,
    settings: LauncherSettings,
    existing: CustomAppOverride?,
    onSave: (CustomAppOverride) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    if (app == null) return

    var customLabel by remember(app.id) { mutableStateOf(existing?.customLabel ?: app.label) }
    var selectedTint by remember(app.id) { mutableStateOf(existing?.customTintHex) }
    var selectedGlyph by remember(app.id) { mutableStateOf(existing?.customGlyphKey ?: app.glyphKey) }
    var badgeCount by remember(app.id) { mutableIntStateOf(if (existing?.hideBadge == true) 0 else (existing?.badgeCount ?: app.defaultBadge)) }

    val tintOptions = listOf(null, 0xFF38BDF8L, 0xFF6366F1L, 0xFFA855F7L, 0xFF10B981L, 0xFFF59E0BL, 0xFFF43F5EL, 0xFF0F172AL)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(glass.scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        GlassSurface(
            shape = RoundedCornerShape(28.dp),
            strong = true,
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AppIconGlyphTile(
                        app = app,
                        style = settings.iconStyle,
                        shape = settings.iconShape,
                        override = CustomAppOverride(customLabel, selectedTint, selectedGlyph, badgeCount, badgeCount == 0),
                        nativeIcon = null,
                        accentColor = glass.accent,
                        size = 56.dp,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Customize Icon", style = MaterialTheme.typography.titleLarge, color = glass.textPrimary)
                        Text(app.category.title, style = MaterialTheme.typography.labelSmall, color = glass.textSecondary)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = glass.textPrimary)
                    }
                }

                // Custom label
                GlassSurface(shape = RoundedCornerShape(14.dp), tintColor = glass.textSecondary.copy(alpha = 0.14f), modifier = Modifier.fillMaxWidth()) {
                    BasicTextField(
                        value = customLabel,
                        onValueChange = { customLabel = it.take(22) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                        singleLine = true,
                        cursorBrush = SolidColor(glass.accent),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    )
                }

                // Custom Tint Row
                Text("Plate Tint", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    tintOptions.forEach { hex ->
                        val color = if (hex == null) Color(app.tileStartHex) else Color(hex)
                        val selected = selectedTint == hex
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color.Transparent, CircleShape)
                                .clickable { selectedTint = hex },
                        )
                    }
                }

                // Custom Glyph Row
                Text("Glyph Symbol", style = MaterialTheme.typography.labelLarge, color = glass.textSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableGlyphKeys) { key ->
                        val selected = selectedGlyph == key
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) glass.accent else glass.textSecondary.copy(alpha = 0.14f))
                                .clickable { selectedGlyph = key },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = glyphVectorFor(key),
                                contentDescription = key,
                                tint = if (selected) Color(0xFF04070F) else glass.textPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Custom Badge Stepper
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Notification Badge", style = MaterialTheme.typography.bodyMedium, color = glass.textPrimary)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { badgeCount = (badgeCount - 1).coerceAtLeast(0) }) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = glass.textPrimary)
                        }
                        Text(badgeCount.toString(), style = MaterialTheme.typography.titleMedium, color = glass.accent)
                        IconButton(onClick = { badgeCount = (badgeCount + 1).coerceAtMost(999) }) {
                            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = glass.textPrimary)
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onReset(); onDismiss() }, modifier = Modifier.weight(1f)) {
                        Text("Reset")
                    }
                    Button(
                        onClick = {
                            onSave(
                                CustomAppOverride(
                                    customLabel = customLabel.trim().takeIf { it.isNotBlank() && it != app.label },
                                    customTintHex = selectedTint,
                                    customGlyphKey = selectedGlyph.takeIf { it != app.glyphKey },
                                    badgeCount = badgeCount,
                                    hideBadge = badgeCount == 0,
                                )
                            )
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = glass.accent, contentColor = Color(0xFF04070F)),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
