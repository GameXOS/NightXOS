package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.launcher.model.ActiveOverlay
import com.example.launcher.model.StudioTab
import com.example.launcher.model.ThemeMode
import com.example.launcher.ui.components.AppContextMenuOverlay
import com.example.launcher.ui.components.AppCustomizerDialog
import com.example.launcher.ui.components.AppLibraryPage
import com.example.launcher.ui.components.ControlCenterOverlay
import com.example.launcher.ui.components.CustomizationStudioOverlay
import com.example.launcher.ui.components.DockAndSearchFooter
import com.example.launcher.ui.components.EditModeTopBar
import com.example.launcher.ui.components.ExpandedCategoryOverlay
import com.example.launcher.ui.components.ExpandedFolderOverlay
import com.example.launcher.ui.components.GlassSurface
import com.example.launcher.ui.components.HomeGridPage
import com.example.launcher.ui.components.MiniAppSheetOverlay
import com.example.launcher.ui.components.NightXOSWallpaperBackground
import com.example.launcher.ui.components.RecentAppsSwitcherOverlay
import com.example.launcher.ui.components.SpotlightSearchOverlay
import com.example.launcher.ui.components.TodayViewPage
import com.example.launcher.ui.components.WidgetPickerOverlay
import com.example.launcher.ui.components.resolveAccentColor
import com.example.launcher.viewmodel.LauncherEvent
import com.example.launcher.viewmodel.LauncherViewModel
import com.example.ui.theme.LocalNightXOSGlass
import com.example.ui.theme.NightXOSTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NightXOSLauncherRoot(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshTelemetry()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NightXOSLauncherRoot(viewModel: LauncherViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val settings = state.persisted.settings
    val systemDark = isSystemInDarkTheme()
    val isDarkTheme = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }
    val accentColor = resolveAccentColor(settings.accentId)

    var toastMessage by remember { mutableStateOf<String?>(null) }
    val homePageCount = state.persisted.pages.size.coerceAtLeast(1)
    // Pager layout: [0] = Today View, [1..homePageCount] = Home Pages, [homePageCount + 1] = App Library
    val totalPagerPages = homePageCount + 2
    val libraryPagerIndex = totalPagerPages - 1
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPagerPages })
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is LauncherEvent.Toast -> toastMessage = event.message
                is LauncherEvent.JumpToPage -> {
                    val target = event.index.coerceIn(0, totalPagerPages - 1)
                    pagerState.animateScrollToPage(
                        page = target,
                        animationSpec = spring(
                            dampingRatio = settings.animationFeel.damping,
                            stiffness = settings.animationFeel.stiffness,
                        ),
                    )
                }
            }
        }
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2100)
            toastMessage = null
        }
    }

    // Back button behavior for launcher
    BackHandler(
        enabled = state.activeOverlay != ActiveOverlay.NONE ||
            state.openFolderId != null ||
            state.expandedCategory != null ||
            state.activeMiniApp != null ||
            state.editingAppId != null ||
            state.actionMenuAppId != null ||
            state.isEditMode ||
            pagerState.currentPage != 1
    ) {
        when {
            state.editingAppId != null -> viewModel.openAppCustomizer(null)
            state.actionMenuAppId != null -> viewModel.openActionMenu(null)
            state.activeMiniApp != null -> viewModel.closeMiniApp()
            state.openFolderId != null -> viewModel.openFolder(null)
            state.expandedCategory != null -> viewModel.expandCategory(null)
            state.activeOverlay != ActiveOverlay.NONE -> viewModel.closeOverlays()
            state.isEditMode -> viewModel.toggleEditMode(false)
            pagerState.currentPage != 1 -> scope.launch { pagerState.animateScrollToPage(1) }
        }
    }

    val currentHomePageIndex = (pagerState.currentPage - 1).coerceIn(0, homePageCount - 1)
    val parallaxFraction = ((pagerState.currentPage + pagerState.currentPageOffsetFraction) / (totalPagerPages - 1).coerceAtLeast(1)) - 0.5f
    val dockApps = remember(state.persisted.dockAppIds, state.appMap) {
        state.persisted.dockAppIds.mapNotNull { state.appMap[it] }
    }

    NightXOSTheme(
        darkTheme = isDarkTheme,
        amoledBlack = settings.amoledBlack,
        accentColor = accentColor,
    ) {
        val glass = LocalNightXOSGlass.current
        var swipeDownAccum by remember { mutableFloatStateOf(0f) }
        var swipeStartX by remember { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                // Global Pinch-In gesture
                .pointerInput(settings.pinchInAction) {
                    detectTransformGestures { _, _, zoom, _ ->
                        if (zoom < 0.84f && state.activeOverlay == ActiveOverlay.NONE) {
                            viewModel.executeGesture(settings.pinchInAction, homePageIndex = 1, libraryPageIndex = libraryPagerIndex)
                        }
                    }
                },
        ) {
            // 1. Live Parallax Wallpaper
            NightXOSWallpaperBackground(
                settings = settings,
                parallaxOffsetFraction = parallaxFraction,
                brightnessPreview = state.telemetry.brightnessPreview,
            )

            // 2. Main Pager (Today View <-> Home Pages <-> App Library)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .pointerInput(settings.swipeDownAction, settings.doubleTapAction, state.activeOverlay, state.isEditMode) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (state.activeOverlay == ActiveOverlay.NONE && !state.isEditMode) {
                                    viewModel.executeGesture(settings.doubleTapAction, 1, libraryPagerIndex)
                                }
                            },
                        )
                    }
                    .pointerInput(settings.swipeDownAction, state.activeOverlay, pagerState.currentPage) {
                        if (pagerState.currentPage in 1..homePageCount && state.activeOverlay == ActiveOverlay.NONE) {
                            detectVerticalDragGestures(
                                onDragStart = { offset ->
                                    swipeDownAccum = 0f
                                    swipeStartX = offset.x / size.width.coerceAtLeast(1)
                                },
                                onVerticalDrag = { _, dy ->
                                    swipeDownAccum += dy
                                },
                                onDragEnd = {
                                    if (swipeDownAccum > 105f) {
                                        if (swipeStartX > 0.68f) {
                                            viewModel.openOverlay(ActiveOverlay.CONTROL_CENTER)
                                        } else {
                                            viewModel.executeGesture(settings.swipeDownAction, 1, libraryPagerIndex)
                                        }
                                    } else if (swipeDownAccum < -120f) {
                                        viewModel.executeGesture(settings.swipeUpBottomAction, 1, libraryPagerIndex)
                                    }
                                    swipeDownAccum = 0f
                                },
                                onDragCancel = { swipeDownAccum = 0f },
                            )
                        }
                    },
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize(),
                ) { pageIdx ->
                    val pageOffset = ((pagerState.currentPage - pageIdx) + pagerState.currentPageOffsetFraction).absoluteValue
                    val scale = if (settings.reduceMotion) 1f else lerp(0.92f, 1f, 1f - pageOffset.coerceIn(0f, 1f))
                    val alpha = lerp(0.68f, 1f, 1f - pageOffset.coerceIn(0f, 1f))

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                this.alpha = alpha
                            },
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        when {
                            pageIdx == 0 -> TodayViewPage(
                                todayWidgets = state.persisted.todayWidgets,
                                settings = settings,
                                telemetry = state.telemetry,
                                quickNote = state.persisted.quickNote,
                                isMediaPlaying = state.isMediaPlaying,
                                trackIndex = state.currentTrackIndex,
                                onTogglePlay = viewModel::toggleMediaPlay,
                                onStepTrack = viewModel::stepTrack,
                                onToggleDarkMode = viewModel::toggleDarkMode,
                                onToggleFocus = { viewModel.updateSettings { it.copy(focusModeEnabled = !it.focusModeEnabled) } },
                                onToggleFlashlight = viewModel::toggleFlashlight,
                                onOpenStudio = { viewModel.openOverlay(ActiveOverlay.CUSTOMIZATION_STUDIO, StudioTab.LOOK) },
                                onOpenWidgetPicker = { viewModel.openOverlay(ActiveOverlay.WIDGET_PICKER) },
                                onOpenMiniApp = { m ->
                                    state.allApps.firstOrNull { it.miniApp == m }?.let(viewModel::launchApp)
                                },
                            )
                            pageIdx == libraryPagerIndex -> AppLibraryPage(
                                allApps = state.allApps,
                                searchQuery = state.librarySearchQuery,
                                settings = settings,
                                overrides = state.persisted.overrides,
                                getNativeIcon = viewModel::getNativeIcon,
                                resolveBadge = viewModel::resolveBadgeCount,
                                onSearchChange = viewModel::setLibrarySearchQuery,
                                onLaunchApp = viewModel::launchApp,
                                onLongClickApp = { viewModel.openActionMenu(it.id) },
                                onExpandCategory = viewModel::expandCategory,
                                onAddToHome = { viewModel.addAppToHome(it.id, currentHomePageIndex) },
                            )
                            else -> {
                                val homeIdx = (pageIdx - 1).coerceIn(0, homePageCount - 1)
                                val pageData = state.persisted.pages.getOrNull(homeIdx)
                                if (pageData != null) {
                                    HomeGridPage(
                                        pageIndex = homeIdx,
                                        page = pageData,
                                        appMap = state.appMap,
                                        folders = state.persisted.folders,
                                        widgets = state.persisted.widgets,
                                        settings = settings,
                                        overrides = state.persisted.overrides,
                                        telemetry = state.telemetry,
                                        quickNote = state.persisted.quickNote,
                                        isMediaPlaying = state.isMediaPlaying,
                                        trackIndex = state.currentTrackIndex,
                                        isEditMode = state.isEditMode,
                                        getNativeIcon = viewModel::getNativeIcon,
                                        resolveBadge = viewModel::resolveBadgeCount,
                                        onLaunchApp = viewModel::launchApp,
                                        onLongClickApp = { viewModel.openActionMenu(it.id) },
                                        onOpenFolder = viewModel::openFolder,
                                        onEnterEditMode = { viewModel.toggleEditMode(true) },
                                        onExitEditMode = { viewModel.toggleEditMode(false) },
                                        onRemoveSlot = viewModel::removeSlot,
                                        onMoveSlotDelta = viewModel::moveSlotByDelta,
                                        onMoveSlotToNextPage = { pIdx, slotId -> viewModel.moveSlotToAdjacentPage(pIdx, slotId, 1) },
                                        onRemoveBlankPage = viewModel::removeBlankPage,
                                        onTogglePlay = viewModel::toggleMediaPlay,
                                        onStepTrack = viewModel::stepTrack,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onToggleFocus = { viewModel.updateSettings { it.copy(focusModeEnabled = !it.focusModeEnabled) } },
                                        onToggleFlashlight = viewModel::toggleFlashlight,
                                        onOpenStudio = { viewModel.openOverlay(ActiveOverlay.CUSTOMIZATION_STUDIO, StudioTab.LOOK) },
                                        onOpenMiniApp = { m ->
                                            state.allApps.firstOrNull { it.miniApp == m }?.let(viewModel::launchApp)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // Subtle top-right Control Center & Studio Quick Pill (visible on Home pages when not editing)
                if (!state.isEditMode && pagerState.currentPage in 1..homePageCount) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 14.dp, top = 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        GlassSurface(
                            shape = CircleShape,
                            alphaOverride = if (glass.isDark) 0.34f else 0.48f,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { viewModel.openOverlay(ActiveOverlay.CONTROL_CENTER) }
                                .testTag("open_control_center_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(Icons.Rounded.Tune, contentDescription = "Control Center", tint = glass.textOnWallpaper, modifier = Modifier.size(13.dp))
                                Text("Control", style = MaterialTheme.typography.labelSmall, color = glass.textOnWallpaper)
                            }
                        }
                    }
                }

                // Edit Mode (Jiggle) Top Bar
                EditModeTopBar(
                    visible = state.isEditMode,
                    onAddWidget = { viewModel.openOverlay(ActiveOverlay.WIDGET_PICKER) },
                    onAddPage = { viewModel.addBlankPage() },
                    onDone = { viewModel.toggleEditMode(false) },
                    modifier = Modifier.align(Alignment.TopCenter),
                )

                // Dock + Search Pill / Page Indicators + Bottom Swipe Gesture Handle
                DockAndSearchFooter(
                    totalPagerPages = totalPagerPages,
                    currentPagerPage = pagerState.currentPage,
                    isScrolling = pagerState.isScrollInProgress,
                    dockApps = dockApps,
                    settings = settings,
                    overrides = state.persisted.overrides,
                    getNativeIcon = viewModel::getNativeIcon,
                    resolveBadge = viewModel::resolveBadgeCount,
                    isEditMode = state.isEditMode,
                    showDock = pagerState.currentPage in 1..homePageCount,
                    onSelectPage = { idx -> scope.launch { pagerState.animateScrollToPage(idx) } },
                    onOpenSearch = { viewModel.openOverlay(ActiveOverlay.SPOTLIGHT) },
                    onLaunchApp = viewModel::launchApp,
                    onLongClickApp = { viewModel.openActionMenu(it.id) },
                    onSwipeUpFromBottom = { isDeepPull ->
                        if (isDeepPull) {
                            viewModel.executeGesture(settings.swipeUpBottomAction, 1, libraryPagerIndex)
                        } else {
                            // Quick flick from bottom returns Home cleanly
                            viewModel.closeOverlays()
                            viewModel.toggleEditMode(false)
                            scope.launch {
                                pagerState.animateScrollToPage(
                                    1,
                                    animationSpec = spring(
                                        dampingRatio = settings.animationFeel.damping,
                                        stiffness = settings.animationFeel.stiffness,
                                    ),
                                )
                            }
                        }
                    },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }

            // 3. Expanded Folder Overlay
            ExpandedFolderOverlay(
                folder = state.openFolderId?.let { state.persisted.folders[it] },
                appMap = state.appMap,
                settings = settings,
                overrides = state.persisted.overrides,
                getNativeIcon = viewModel::getNativeIcon,
                resolveBadge = viewModel::resolveBadgeCount,
                isEditMode = state.isEditMode,
                onRename = viewModel::renameFolder,
                onLaunchApp = viewModel::launchApp,
                onLongClickApp = { viewModel.openActionMenu(it.id) },
                onRemoveApp = viewModel::removeAppFromFolder,
                onDismiss = { viewModel.openFolder(null) },
            )

            // 4. Expanded App Library Category Overlay
            ExpandedCategoryOverlay(
                category = state.expandedCategory,
                allApps = state.allApps,
                settings = settings,
                overrides = state.persisted.overrides,
                getNativeIcon = viewModel::getNativeIcon,
                resolveBadge = viewModel::resolveBadgeCount,
                onLaunchApp = viewModel::launchApp,
                onLongClickApp = { viewModel.openActionMenu(it.id) },
                onDismiss = { viewModel.expandCategory(null) },
            )

            // 5. Spotlight Search Overlay
            SpotlightSearchOverlay(
                visible = state.activeOverlay == ActiveOverlay.SPOTLIGHT,
                query = state.searchQuery,
                allApps = state.allApps,
                settings = settings,
                overrides = state.persisted.overrides,
                getNativeIcon = viewModel::getNativeIcon,
                resolveBadge = viewModel::resolveBadgeCount,
                onQueryChange = viewModel::setSearchQuery,
                onLaunchApp = viewModel::launchApp,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onOpenStudio = { viewModel.openOverlay(ActiveOverlay.CUSTOMIZATION_STUDIO, StudioTab.LOOK) },
                onToggleFlashlight = viewModel::toggleFlashlight,
                onOpenWidgetPicker = { viewModel.openOverlay(ActiveOverlay.WIDGET_PICKER) },
                onSearchWeb = { q ->
                    viewModel.launchSystemIntent(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${Uri.encode(q)}")))
                    viewModel.closeOverlays()
                },
                onDismiss = viewModel::closeOverlays,
            )

            // 6. Control Center Overlay
            ControlCenterOverlay(
                visible = state.activeOverlay == ActiveOverlay.CONTROL_CENTER,
                settings = settings,
                telemetry = state.telemetry,
                isMediaPlaying = state.isMediaPlaying,
                trackIndex = state.currentTrackIndex,
                onTogglePlay = viewModel::toggleMediaPlay,
                onStepTrack = viewModel::stepTrack,
                onToggleDarkMode = viewModel::toggleDarkMode,
                onToggleFocus = { viewModel.updateSettings { it.copy(focusModeEnabled = !it.focusModeEnabled) } },
                onToggleFlashlight = viewModel::toggleFlashlight,
                onBrightnessChange = viewModel::setBrightnessPreview,
                onVolumeChange = viewModel::setVolume,
                onOpenWifi = viewModel::openWifiSettings,
                onOpenBluetooth = viewModel::openBluetoothSettings,
                onOpenStudio = { viewModel.openOverlay(ActiveOverlay.CUSTOMIZATION_STUDIO, StudioTab.LOOK) },
                onOpenDefaultHome = viewModel::openDefaultHomeSettings,
                onDismiss = viewModel::closeOverlays,
            )

            // 7. iOS Recent Apps Switcher Carousel
            RecentAppsSwitcherOverlay(
                visible = state.activeOverlay == ActiveOverlay.RECENT_APPS,
                recentApps = state.persisted.recentApps,
                appMap = state.appMap,
                settings = settings,
                overrides = state.persisted.overrides,
                getNativeIcon = viewModel::getNativeIcon,
                onLaunchRecent = viewModel::launchRecent,
                onDismissRecent = viewModel::dismissRecent,
                onClearAll = viewModel::clearAllRecents,
                onGoHome = {
                    viewModel.closeOverlays()
                    scope.launch { pagerState.animateScrollToPage(1) }
                },
            )

            // 8. Widget Picker Gallery
            WidgetPickerOverlay(
                visible = state.activeOverlay == ActiveOverlay.WIDGET_PICKER,
                settings = settings,
                onAddWidget = { type -> viewModel.addWidgetToHome(type, currentHomePageIndex) },
                onDismiss = viewModel::closeOverlays,
            )

            // 9. NightXOS Customization Studio
            CustomizationStudioOverlay(
                visible = state.activeOverlay == ActiveOverlay.CUSTOMIZATION_STUDIO,
                activeTab = state.studioTab,
                settings = settings,
                allApps = state.allApps,
                dockAppIds = state.persisted.dockAppIds,
                overrides = state.persisted.overrides,
                telemetry = state.telemetry,
                onSelectTab = viewModel::setStudioTab,
                onUpdateSettings = viewModel::updateSettings,
                onToggleDockApp = viewModel::toggleDockApp,
                onSetBadgeCount = viewModel::setBadgeCount,
                onClearAllBadges = viewModel::clearAllBadges,
                onResetBadges = viewModel::resetBadgesToDefaults,
                onOpenWidgetPicker = { viewModel.openOverlay(ActiveOverlay.WIDGET_PICKER) },
                onAddBlankPage = viewModel::addBlankPage,
                onResetLayout = viewModel::resetLayoutToDefault,
                onOpenDefaultHome = viewModel::openDefaultHomeSettings,
                onDismiss = viewModel::closeOverlays,
            )

            // 10. App Long-Press Context Menu
            AppContextMenuOverlay(
                app = state.actionMenuAppId?.let { state.appMap[it] },
                inDock = state.actionMenuAppId in state.persisted.dockAppIds,
                settings = settings,
                override = state.actionMenuAppId?.let { state.persisted.overrides[it] },
                nativeIcon = state.actionMenuAppId?.let { viewModel.getNativeIcon(it) },
                onCustomize = { state.actionMenuAppId?.let(viewModel::openAppCustomizer) },
                onEnterEditMode = { viewModel.openActionMenu(null); viewModel.toggleEditMode(true) },
                onToggleDock = {
                    state.actionMenuAppId?.let { viewModel.toggleDockApp(it) }
                    viewModel.openActionMenu(null)
                },
                onAddToHome = {
                    state.actionMenuAppId?.let { viewModel.addAppToHome(it, currentHomePageIndex) }
                    viewModel.openActionMenu(null)
                },
                onAppInfo = { state.actionMenuAppId?.let { state.appMap[it] }?.let(viewModel::openAppInfo) },
                onDismiss = { viewModel.openActionMenu(null) },
            )

            // 11. Per-App Icon & Badge Customizer Dialog
            AppCustomizerDialog(
                app = state.editingAppId?.let { state.appMap[it] },
                settings = settings,
                existing = state.editingAppId?.let { state.persisted.overrides[it] },
                onSave = { ov -> state.editingAppId?.let { viewModel.saveAppOverride(it, ov) } },
                onReset = { state.editingAppId?.let { viewModel.resetAppOverride(it) } },
                onDismiss = { viewModel.openAppCustomizer(null) },
            )

            // 12. Built-in NightXOS Mini-Apps
            MiniAppSheetOverlay(
                type = state.activeMiniApp,
                quickNote = state.persisted.quickNote,
                focusEnabled = settings.focusModeEnabled,
                appCount = state.allApps.size,
                batteryPercent = state.telemetry.batteryPercent,
                onNoteChange = viewModel::updateQuickNote,
                onToggleFocus = { viewModel.updateSettings { it.copy(focusModeEnabled = !it.focusModeEnabled) } },
                onToggleThemeFromTerminal = { dark ->
                    viewModel.updateSettings { it.copy(themeMode = if (dark) ThemeMode.DARK else ThemeMode.LIGHT) }
                },
                onDismiss = viewModel::closeMiniApp,
            )

            // 13. Floating Dynamic Island-style Toast Pill
            AnimatedVisibility(
                visible = toastMessage != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 10.dp),
            ) {
                GlassSurface(
                    shape = CircleShape,
                    tintColor = Color(0xE80A0E1A),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accentColor, modifier = Modifier.size(16.dp))
                        Text(toastMessage.orEmpty(), style = MaterialTheme.typography.labelLarge, color = Color.White)
                    }
                }
            }
        }
    }
}
