package com.example.launcher.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.model.CustomAppOverride
import com.example.launcher.model.DeviceTelemetryState
import com.example.launcher.model.FolderData
import com.example.launcher.model.HomeSlot
import com.example.launcher.model.HomeSlotKind
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherPage
import com.example.launcher.model.LauncherSettings
import com.example.launcher.model.MiniAppType
import com.example.launcher.model.WidgetData
import com.example.ui.theme.LocalNightXOSGlass
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TodayViewPage(
    todayWidgets: List<WidgetData>,
    settings: LauncherSettings,
    telemetry: DeviceTelemetryState,
    quickNote: String,
    isMediaPlaying: Boolean,
    trackIndex: Int,
    onTogglePlay: () -> Unit,
    onStepTrack: (Int) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenWidgetPicker: () -> Unit,
    onOpenMiniApp: (MiniAppType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    val dateLabel = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = dateLabel.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = glass.textOnWallpaper.copy(alpha = 0.72f),
                    letterSpacing = 1.0.sp,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.displayMedium,
                        color = glass.textOnWallpaper,
                    )
                    if (settings.focusModeEnabled) {
                        GlassSurface(shape = CircleShape, tintColor = Color(0x55A855F7)) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NightlightRound,
                                    contentDescription = "Focus active",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "Focus On",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pair small widgets cleanly side-by-side, wide widgets full width
        val rows = buildWidgetRows(todayWidgets)
        items(rows, key = { it.joinToString("_") { w -> w.id } }) { row ->
            if (row.size == 1 && row.first().type.isWide) {
                LauncherWidgetCard(
                    widget = row.first(),
                    settings = settings,
                    telemetry = telemetry,
                    quickNote = quickNote,
                    isMediaPlaying = isMediaPlaying,
                    trackIndex = trackIndex,
                    isEditMode = false,
                    jiggleSeed = 0,
                    onTogglePlay = onTogglePlay,
                    onStepTrack = onStepTrack,
                    onToggleDarkMode = onToggleDarkMode,
                    onToggleFocus = onToggleFocus,
                    onToggleFlashlight = onToggleFlashlight,
                    onOpenStudio = onOpenStudio,
                    onOpenMiniApp = onOpenMiniApp,
                    onLongClick = onOpenWidgetPicker,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    row.forEach { w ->
                        LauncherWidgetCard(
                            widget = w,
                            settings = settings,
                            telemetry = telemetry,
                            quickNote = quickNote,
                            isMediaPlaying = isMediaPlaying,
                            trackIndex = trackIndex,
                            isEditMode = false,
                            jiggleSeed = 0,
                            onTogglePlay = onTogglePlay,
                            onStepTrack = onStepTrack,
                            onToggleDarkMode = onToggleDarkMode,
                            onToggleFocus = onToggleFocus,
                            onToggleFlashlight = onToggleFlashlight,
                            onOpenStudio = onOpenStudio,
                            onOpenMiniApp = onOpenMiniApp,
                            onLongClick = onOpenWidgetPicker,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                GlassSurface(
                    shape = CircleShape,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenWidgetPicker)
                        .testTag("today_add_widget_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Customize widgets",
                            tint = glass.textPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "Customize Home",
                            style = MaterialTheme.typography.labelLarge,
                            color = glass.textPrimary,
                        )
                    }
                }
            }
        }
    }
}

private fun buildWidgetRows(widgets: List<WidgetData>): List<List<WidgetData>> {
    val result = mutableListOf<List<WidgetData>>()
    var pending: WidgetData? = null
    for (w in widgets) {
        if (w.type.isWide) {
            pending?.let { result.add(listOf(it)); pending = null }
            result.add(listOf(w))
        } else {
            if (pending == null) {
                pending = w
            } else {
                result.add(listOf(pending, w))
                pending = null
            }
        }
    }
    pending?.let { result.add(listOf(it)) }
    return result
}

private sealed class GridRow {
    data class WideWidget(val slot: HomeSlot, val widget: WidgetData) : GridRow()
    data class MixedRow(val slots: List<HomeSlot>, val weights: List<Int>) : GridRow()
}

private fun packSlotsIntoRows(
    slots: List<HomeSlot>,
    widgets: Map<String, WidgetData>,
): List<GridRow> {
    val rows = mutableListOf<GridRow>()
    var currentSlots = mutableListOf<HomeSlot>()
    var currentWeights = mutableListOf<Int>()
    var used = 0

    fun flush() {
        if (currentSlots.isNotEmpty()) {
            rows.add(GridRow.MixedRow(currentSlots.toList(), currentWeights.toList()))
            currentSlots = mutableListOf()
            currentWeights = mutableListOf()
            used = 0
        }
    }

    for (slot in slots) {
        if (slot.kind == HomeSlotKind.WIDGET) {
            val w = widgets[slot.refId] ?: continue
            if (w.type.isWide) {
                flush()
                rows.add(GridRow.WideWidget(slot, w))
            } else {
                if (used + 2 > 4) flush()
                currentSlots.add(slot)
                currentWeights.add(2)
                used += 2
                if (used == 4) flush()
            }
        } else {
            if (used + 1 > 4) flush()
            currentSlots.add(slot)
            currentWeights.add(1)
            used += 1
            if (used == 4) flush()
        }
    }
    flush()
    return rows
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeGridPage(
    pageIndex: Int,
    page: LauncherPage,
    appMap: Map<String, LauncherApp>,
    folders: Map<String, FolderData>,
    widgets: Map<String, WidgetData>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    telemetry: DeviceTelemetryState,
    quickNote: String,
    isMediaPlaying: Boolean,
    trackIndex: Int,
    isEditMode: Boolean,
    getNativeIcon: (String) -> Drawable?,
    resolveBadge: (LauncherApp) -> Int,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongClickApp: (LauncherApp) -> Unit,
    onOpenFolder: (String) -> Unit,
    onEnterEditMode: () -> Unit,
    onExitEditMode: () -> Unit,
    onRemoveSlot: (Int, String) -> Unit,
    onMoveSlotDelta: (Int, String, Int) -> Unit,
    onMoveSlotToNextPage: (Int, String) -> Unit,
    onRemoveBlankPage: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onStepTrack: (Int) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenMiniApp: (MiniAppType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    var selectedSlotId by remember(isEditMode) { mutableStateOf<String?>(null) }
    val rows = remember(page.slots, widgets) { packSlotsIntoRows(page.slots, widgets) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (isEditMode) selectedSlotId = null },
                onLongClick = onEnterEditMode,
            ),
    ) {
        if (page.slots.isEmpty()) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = glass.textOnWallpaper.copy(alpha = 0.65f),
                    modifier = Modifier.size(40.dp),
                )
                Text(
                    text = "Blank Home Page",
                    style = MaterialTheme.typography.titleLarge,
                    color = glass.textOnWallpaper,
                )
                Text(
                    text = "Add widgets or move apps from another page",
                    style = MaterialTheme.typography.bodyMedium,
                    color = glass.textOnWallpaper.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
                if (pageIndex > 0) {
                    GlassSurface(
                        shape = CircleShape,
                        modifier = Modifier.clickable { onRemoveBlankPage(pageIndex) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = glass.textPrimary, modifier = Modifier.size(16.dp))
                            Text("Remove Page", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 580.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = if (isEditMode) 54.dp else 14.dp, bottom = 148.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                items(rows.size) { rowIdx ->
                    when (val row = rows[rowIdx]) {
                        is GridRow.WideWidget -> {
                            val isSelected = selectedSlotId == row.slot.id && isEditMode
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                LauncherWidgetCard(
                                    widget = row.widget,
                                    settings = settings,
                                    telemetry = telemetry,
                                    quickNote = quickNote,
                                    isMediaPlaying = isMediaPlaying,
                                    trackIndex = trackIndex,
                                    isEditMode = isEditMode,
                                    jiggleSeed = row.slot.id.hashCode(),
                                    onTogglePlay = onTogglePlay,
                                    onStepTrack = onStepTrack,
                                    onToggleDarkMode = onToggleDarkMode,
                                    onToggleFocus = onToggleFocus,
                                    onToggleFlashlight = onToggleFlashlight,
                                    onOpenStudio = onOpenStudio,
                                    onOpenMiniApp = onOpenMiniApp,
                                    onLongClick = {
                                        onEnterEditMode()
                                        selectedSlotId = row.slot.id
                                    },
                                    onRemove = { onRemoveSlot(pageIndex, row.slot.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (isSelected) {
                                    EditMoveStrip(
                                        onMoveLeft = { onMoveSlotDelta(pageIndex, row.slot.id, -1) },
                                        onMoveRight = { onMoveSlotDelta(pageIndex, row.slot.id, 1) },
                                        onMoveNextPage = { onMoveSlotToNextPage(pageIndex, row.slot.id) },
                                        onDelete = { onRemoveSlot(pageIndex, row.slot.id); selectedSlotId = null },
                                    )
                                }
                            }
                        }
                        is GridRow.MixedRow -> {
                            val totalWeight = row.weights.sum()
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    row.slots.forEachIndexed { idx, slot ->
                                        val weight = row.weights[idx].toFloat()
                                        Box(
                                            modifier = Modifier.weight(weight),
                                            contentAlignment = Alignment.TopCenter,
                                        ) {
                                            when (slot.kind) {
                                                HomeSlotKind.WIDGET -> {
                                                    val w = widgets[slot.refId]
                                                    if (w != null) {
                                                        LauncherWidgetCard(
                                                            widget = w,
                                                            settings = settings,
                                                            telemetry = telemetry,
                                                            quickNote = quickNote,
                                                            isMediaPlaying = isMediaPlaying,
                                                            trackIndex = trackIndex,
                                                            isEditMode = isEditMode,
                                                            jiggleSeed = slot.id.hashCode(),
                                                            onTogglePlay = onTogglePlay,
                                                            onStepTrack = onStepTrack,
                                                            onToggleDarkMode = onToggleDarkMode,
                                                            onToggleFocus = onToggleFocus,
                                                            onToggleFlashlight = onToggleFlashlight,
                                                            onOpenStudio = onOpenStudio,
                                                            onOpenMiniApp = onOpenMiniApp,
                                                            onLongClick = {
                                                                onEnterEditMode()
                                                                selectedSlotId = slot.id
                                                            },
                                                            onRemove = { onRemoveSlot(pageIndex, slot.id) },
                                                            modifier = Modifier.fillMaxWidth(),
                                                        )
                                                    }
                                                }
                                                HomeSlotKind.APP -> {
                                                    val app = appMap[slot.refId]
                                                    if (app != null) {
                                                        AppIconItem(
                                                            app = app,
                                                            settings = settings,
                                                            override = overrides[app.id],
                                                            nativeIcon = getNativeIcon(app.id),
                                                            badgeCount = resolveBadge(app),
                                                            isEditMode = isEditMode,
                                                            jiggleSeed = slot.id.hashCode(),
                                                            showLabel = true,
                                                            iconSize = 58.dp,
                                                            onClick = {
                                                                if (isEditMode) {
                                                                    selectedSlotId = if (selectedSlotId == slot.id) null else slot.id
                                                                } else {
                                                                    onLaunchApp(app)
                                                                }
                                                            },
                                                            onLongClick = {
                                                                if (isEditMode) {
                                                                    selectedSlotId = slot.id
                                                                } else {
                                                                    onLongClickApp(app)
                                                                }
                                                            },
                                                            onRemove = { onRemoveSlot(pageIndex, slot.id) },
                                                        )
                                                    }
                                                }
                                                HomeSlotKind.FOLDER -> {
                                                    val folder = folders[slot.refId]
                                                    if (folder != null) {
                                                        val badgeSum = folder.appIds.mapNotNull { appMap[it] }.sumOf { resolveBadge(it) }
                                                        FolderIconTile(
                                                            folder = folder,
                                                            appMap = appMap,
                                                            settings = settings,
                                                            overrides = overrides,
                                                            getNativeIcon = getNativeIcon,
                                                            badgeSum = badgeSum,
                                                            isEditMode = isEditMode,
                                                            jiggleSeed = slot.id.hashCode(),
                                                            onClick = {
                                                                if (isEditMode) {
                                                                    selectedSlotId = if (selectedSlotId == slot.id) null else slot.id
                                                                } else {
                                                                    onOpenFolder(folder.id)
                                                                }
                                                            },
                                                            onLongClick = {
                                                                onEnterEditMode()
                                                                selectedSlotId = slot.id
                                                            },
                                                            onRemove = { onRemoveSlot(pageIndex, slot.id) },
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    // Fill remaining columns to keep icons aligned in a crisp 4-col grid
                                    if (totalWeight < 4) {
                                        Spacer(modifier = Modifier.weight((4 - totalWeight).toFloat()))
                                    }
                                }
                                val selectedInRow = row.slots.firstOrNull { it.id == selectedSlotId }
                                if (isEditMode && selectedInRow != null) {
                                    EditMoveStrip(
                                        onMoveLeft = { onMoveSlotDelta(pageIndex, selectedInRow.id, -1) },
                                        onMoveRight = { onMoveSlotDelta(pageIndex, selectedInRow.id, 1) },
                                        onMoveNextPage = { onMoveSlotToNextPage(pageIndex, selectedInRow.id) },
                                        onDelete = { onRemoveSlot(pageIndex, selectedInRow.id); selectedSlotId = null },
                                    )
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
private fun EditMoveStrip(
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onMoveNextPage: () -> Unit,
    onDelete: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    GlassSurface(
        shape = CircleShape,
        strong = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onMoveLeft)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Move earlier", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onMoveRight)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Move later", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                }
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onMoveNextPage)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text("Next Page", style = MaterialTheme.typography.labelSmall, color = glass.accent)
                }
            }
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onDelete)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = Color(0xFFFF453A), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun EditModeTopBar(
    visible: Boolean,
    onAddWidget: () -> Unit,
    onAddPage: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.92f),
        exit = fadeOut() + scaleOut(targetScale = 0.92f),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GlassSurface(
                    shape = CircleShape,
                    strong = true,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onAddWidget)
                        .testTag("edit_add_widget_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add Widget", tint = glass.textPrimary, modifier = Modifier.size(18.dp))
                        Text("Widget", style = MaterialTheme.typography.labelLarge, color = glass.textPrimary)
                    }
                }
                GlassSurface(
                    shape = CircleShape,
                    strong = true,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onAddPage)
                        .testTag("edit_add_page_button"),
                ) {
                    Text(
                        text = "+ Page",
                        style = MaterialTheme.typography.labelLarge,
                        color = glass.textPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                    )
                }
            }
            GlassSurface(
                shape = CircleShape,
                tintColor = glass.accent,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onDone)
                    .testTag("edit_done_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = "Done editing", tint = Color(0xFF04070F), modifier = Modifier.size(16.dp))
                    Text("Done", style = MaterialTheme.typography.labelLarge, color = Color(0xFF04070F))
                }
            }
        }
    }
}

@Composable
fun DockAndSearchFooter(
    totalPagerPages: Int,
    currentPagerPage: Int,
    isScrolling: Boolean,
    dockApps: List<LauncherApp>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    resolveBadge: (LauncherApp) -> Int,
    isEditMode: Boolean,
    showDock: Boolean,
    onSelectPage: (Int) -> Unit,
    onOpenSearch: () -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongClickApp: (LauncherApp) -> Unit,
    onSwipeUpFromBottom: (Boolean) -> Unit, // true = deep drag (Recent Apps), false = flick (Home)
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onVerticalDrag = { _, dragAmount -> dragAccum += dragAmount },
                    onDragEnd = {
                        if (dragAccum < -95f) {
                            onSwipeUpFromBottom(true) // deep swipe -> Recent Apps Switcher
                        } else if (dragAccum < -35f) {
                            onSwipeUpFromBottom(false) // quick flick -> Home
                        }
                        dragAccum = 0f
                    },
                    onDragCancel = { dragAccum = 0f },
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Dynamic iOS Search Pill <-> Page Dots crossfade
        AnimatedContent(
            targetState = isScrolling || !settings.showSearchPill || !showDock,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "search_or_dots",
        ) { showDots ->
            if (showDots) {
                GlassSurface(
                    shape = CircleShape,
                    alphaOverride = if (glass.isDark) 0.42f else 0.56f,
                    modifier = Modifier.padding(bottom = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        for (i in 0 until totalPagerPages) {
                            val active = i == currentPagerPage
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(if (active) 7.5.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (active) glass.textOnWallpaper else glass.textOnWallpaper.copy(alpha = 0.35f)
                                    )
                                    .clickable { onSelectPage(i) }
                            )
                        }
                    }
                }
            } else {
                GlassSurface(
                    shape = CircleShape,
                    alphaOverride = if (glass.isDark) 0.48f else 0.65f,
                    modifier = Modifier
                        .padding(bottom = 10.dp)
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onOpenSearch)
                        .testTag("home_search_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Spotlight Search",
                            tint = glass.textOnWallpaper.copy(alpha = 0.85f),
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Search",
                            style = MaterialTheme.typography.labelMedium,
                            color = glass.textOnWallpaper.copy(alpha = 0.9f),
                        )
                    }
                }
            }
        }

        // Translucent iOS Floating Dock
        AnimatedVisibility(visible = showDock) {
            GlassSurface(
                shape = RoundedCornerShape(30.dp),
                alphaOverride = settings.dockOpacity.coerceIn(0.28f, 0.92f),
                tintColor = glass.surfaceDock,
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("home_dock"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dockApps.take(4).forEach { app ->
                        AppIconItem(
                            app = app,
                            settings = settings,
                            override = overrides[app.id],
                            nativeIcon = getNativeIcon(app.id),
                            badgeCount = resolveBadge(app),
                            isEditMode = isEditMode,
                            jiggleSeed = app.id.hashCode(),
                            showLabel = false,
                            iconSize = 56.dp,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongClickApp(app) },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Subtle iOS Home Gesture Indicator Handle
        Box(
            modifier = Modifier
                .width(126.dp)
                .height(4.5.dp)
                .clip(CircleShape)
                .background(glass.textOnWallpaper.copy(alpha = 0.42f))
                .clickable { onSwipeUpFromBottom(true) }
                .testTag("home_gesture_bar"),
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}
