package com.example.launcher.viewmodel

import android.app.Application
import android.content.Intent
import android.graphics.drawable.Drawable
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.launcher.data.AppCatalogRepository
import com.example.launcher.data.DeviceTelemetry
import com.example.launcher.data.LaunchResult
import com.example.launcher.data.LauncherPreferencesStore
import com.example.launcher.model.ActiveOverlay
import com.example.launcher.model.AppCategory
import com.example.launcher.model.CustomAppOverride
import com.example.launcher.model.DeviceTelemetryState
import com.example.launcher.model.FolderData
import com.example.launcher.model.GestureAction
import com.example.launcher.model.HomeSlot
import com.example.launcher.model.HomeSlotKind
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherPage
import com.example.launcher.model.LauncherSettings
import com.example.launcher.model.MiniAppType
import com.example.launcher.model.PersistedLauncherState
import com.example.launcher.model.RecentAppItem
import com.example.launcher.model.StudioTab
import com.example.launcher.model.ThemeMode
import com.example.launcher.model.WidgetData
import com.example.launcher.model.WidgetType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

@Immutable
data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<LauncherApp> = emptyList(),
    val appMap: Map<String, LauncherApp> = emptyMap(),
    val persisted: PersistedLauncherState = PersistedLauncherState(),
    val telemetry: DeviceTelemetryState = DeviceTelemetryState(),
    val isEditMode: Boolean = false,
    val activeOverlay: ActiveOverlay = ActiveOverlay.NONE,
    val studioTab: StudioTab = StudioTab.LOOK,
    val openFolderId: String? = null,
    val expandedCategory: AppCategory? = null,
    val activeMiniApp: MiniAppType? = null,
    val editingAppId: String? = null,
    val actionMenuAppId: String? = null,
    val searchQuery: String = "",
    val librarySearchQuery: String = "",
    val isMediaPlaying: Boolean = true,
    val currentTrackIndex: Int = 0,
    val requestedPageIndex: Int? = null,
)

sealed class LauncherEvent {
    data class Toast(val message: String) : LauncherEvent()
    data class JumpToPage(val index: Int) : LauncherEvent()
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AppCatalogRepository(application)
    private val telemetryHelper = DeviceTelemetry(application)
    private val store = LauncherPreferencesStore(application)

    private val _uiState = MutableStateFlow(LauncherUiState())
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<LauncherEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<LauncherEvent> = _events.asSharedFlow()

    private var saveJob: Job? = null

    init {
        viewModelScope.launch {
            val apps = repository.loadAllApps()
            val appMap = apps.associateBy { it.id }
            val loaded = store.stateFlow.first()
            val initialPersisted = if (loaded != null && loaded.pages.isNotEmpty()) {
                loaded
            } else {
                buildInitialState(apps)
            }
            val tel = telemetryHelper.readTelemetry(brightnessPreview = 0.82f)
            _uiState.update {
                it.copy(
                    isLoading = false,
                    allApps = apps,
                    appMap = appMap,
                    persisted = initialPersisted,
                    telemetry = tel,
                )
            }
        }
    }

    private fun buildInitialState(apps: List<LauncherApp>): PersistedLauncherState {
        val (pages, widgets, folders) = AppCatalogRepository.buildDefaultPages()
        val seededRecents = listOfNotNull(
            apps.find { it.id == "nx:studio" }?.let { RecentAppItem(it.id, it.label, System.currentTimeMillis() - 60_000, it.tileStartHex, "Appearance & Gestures") },
            apps.find { it.id == "nx:weather" }?.let { RecentAppItem(it.id, it.label, System.currentTimeMillis() - 240_000, it.tileStartHex, "Partly Cloudy · 21°") },
            apps.find { it.id == "nx:notes" }?.let { RecentAppItem(it.id, it.label, System.currentTimeMillis() - 540_000, it.tileStartHex, "NightXOS build notes") },
            apps.find { it.id == "nx:calculator" }?.let { RecentAppItem(it.id, it.label, System.currentTimeMillis() - 900_000, it.tileStartHex, "Standard Mode") },
        )
        return PersistedLauncherState(
            settings = LauncherSettings(),
            pages = pages,
            dockAppIds = AppCatalogRepository.defaultDockIds,
            folders = folders,
            widgets = widgets,
            overrides = emptyMap(),
            recentApps = seededRecents,
            todayWidgets = AppCatalogRepository.defaultTodayWidgets,
        )
    }

    fun getNativeIcon(appId: String): Drawable? = repository.getCachedNativeIcon(appId)

    fun refreshTelemetry() {
        val currentBrightness = _uiState.value.telemetry.brightnessPreview
        _uiState.update { it.copy(telemetry = telemetryHelper.readTelemetry(currentBrightness)) }
    }

    private fun updatePersisted(transform: (PersistedLauncherState) -> PersistedLauncherState) {
        _uiState.update { state ->
            state.copy(persisted = transform(state.persisted))
        }
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(250)
            store.saveState(_uiState.value.persisted)
        }
    }

    fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        updatePersisted { it.copy(settings = transform(it.settings)) }
    }

    fun toggleDarkMode() {
        updateSettings { s ->
            val next = if (s.themeMode == ThemeMode.LIGHT) ThemeMode.DARK else ThemeMode.LIGHT
            val nextWallpaper = when {
                next == ThemeMode.LIGHT && s.wallpaperId == "midnight" -> "prism_light"
                next == ThemeMode.DARK && s.wallpaperId == "prism_light" -> "midnight"
                else -> s.wallpaperId
            }
            s.copy(themeMode = next, wallpaperId = nextWallpaper)
        }
    }

    fun toggleEditMode(enabled: Boolean? = null) {
        _uiState.update {
            val next = enabled ?: !it.isEditMode
            it.copy(
                isEditMode = next,
                actionMenuAppId = if (next) null else it.actionMenuAppId,
            )
        }
    }

    fun openOverlay(overlay: ActiveOverlay, studioTab: StudioTab? = null) {
        if (overlay == ActiveOverlay.CONTROL_CENTER || overlay == ActiveOverlay.CUSTOMIZATION_STUDIO) {
            refreshTelemetry()
        }
        _uiState.update {
            it.copy(
                activeOverlay = overlay,
                studioTab = studioTab ?: it.studioTab,
                openFolderId = if (overlay != ActiveOverlay.NONE) null else it.openFolderId,
                isEditMode = if (overlay == ActiveOverlay.WIDGET_PICKER) it.isEditMode else false,
                actionMenuAppId = null,
            )
        }
    }

    fun closeOverlays() {
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.NONE,
                openFolderId = null,
                expandedCategory = null,
                activeMiniApp = null,
                editingAppId = null,
                actionMenuAppId = null,
                searchQuery = "",
            )
        }
    }

    fun setStudioTab(tab: StudioTab) {
        _uiState.update { it.copy(studioTab = tab) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setLibrarySearchQuery(query: String) {
        _uiState.update { it.copy(librarySearchQuery = query) }
    }

    fun openFolder(folderId: String?) {
        _uiState.update { it.copy(openFolderId = folderId) }
    }

    fun renameFolder(folderId: String, newName: String) {
        val cleaned = newName.trim().ifBlank { "Folder" }.take(20)
        updatePersisted { p ->
            val f = p.folders[folderId] ?: return@updatePersisted p
            p.copy(folders = p.folders + (folderId to f.copy(name = cleaned)))
        }
    }

    fun expandCategory(category: AppCategory?) {
        _uiState.update { it.copy(expandedCategory = category) }
    }

    fun openActionMenu(appId: String?) {
        _uiState.update { it.copy(actionMenuAppId = appId) }
    }

    fun openAppCustomizer(appId: String?) {
        _uiState.update { it.copy(editingAppId = appId, actionMenuAppId = null) }
    }

    fun closeMiniApp() {
        _uiState.update { it.copy(activeMiniApp = null) }
    }

    fun updateQuickNote(text: String) {
        updatePersisted { it.copy(quickNote = text) }
    }

    fun toggleMediaPlay() {
        _uiState.update { it.copy(isMediaPlaying = !it.isMediaPlaying) }
    }

    fun stepTrack(delta: Int) {
        _uiState.update {
            val next = (it.currentTrackIndex + delta + 4) % 4
            it.copy(currentTrackIndex = next, isMediaPlaying = true)
        }
    }

    fun setVolume(fraction: Float) {
        val applied = telemetryHelper.setMediaVolume(fraction)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(volumeFraction = applied)) }
    }

    fun setBrightnessPreview(fraction: Float) {
        val clamped = fraction.coerceIn(0.2f, 1f)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(brightnessPreview = clamped)) }
    }

    fun toggleFlashlight() {
        val on = telemetryHelper.toggleFlashlight()
        _uiState.update { it.copy(telemetry = it.telemetry.copy(flashlightOn = on)) }
        _events.tryEmit(LauncherEvent.Toast(if (on) "Flashlight On" else "Flashlight Off"))
    }

    fun openSystemPanel(action: String) {
        repository.openSystemPanel(action)
    }

    fun openDefaultHomeSettings() {
        repository.openSystemPanel(Settings.ACTION_HOME_SETTINGS)
    }

    fun openWifiSettings() {
        repository.openSystemPanel(Settings.ACTION_WIFI_SETTINGS)
    }

    fun openBluetoothSettings() {
        repository.openSystemPanel(Settings.ACTION_BLUETOOTH_SETTINGS)
    }

    fun openDisplaySettings() {
        repository.openSystemPanel(Settings.ACTION_DISPLAY_SETTINGS)
    }

    fun openAppInfo(app: LauncherApp) {
        _uiState.update { it.copy(actionMenuAppId = null) }
        val opened = repository.openAppInfo(app)
        if (!opened) {
            _events.tryEmit(LauncherEvent.Toast("Built-in NightXOS app · Managed in Studio"))
        }
    }

    fun launchApp(app: LauncherApp) {
        if (_uiState.value.isEditMode) {
            openAppCustomizer(app.id)
            return
        }
        // Record in Recent Apps Switcher
        recordRecentApp(app)
        _uiState.update {
            it.copy(
                activeOverlay = ActiveOverlay.NONE,
                openFolderId = null,
                expandedCategory = null,
                actionMenuAppId = null,
                searchQuery = "",
            )
        }
        when (val result = repository.launchApp(app)) {
            is LaunchResult.OpenMiniApp -> _uiState.update { it.copy(activeMiniApp = result.type) }
            LaunchResult.OpenStudio -> openOverlay(ActiveOverlay.CUSTOMIZATION_STUDIO, StudioTab.LOOK)
            LaunchResult.OpenAppLibrary -> {
                val libraryIndex = _uiState.value.persisted.pages.size + 1
                _events.tryEmit(LauncherEvent.JumpToPage(libraryIndex))
            }
            is LaunchResult.LaunchedExternal -> Unit
            is LaunchResult.Unavailable -> _events.tryEmit(LauncherEvent.Toast(result.reason))
        }
    }

    fun launchRecent(recent: RecentAppItem) {
        val app = _uiState.value.appMap[recent.appId] ?: return
        launchApp(app)
    }

    fun dismissRecent(appId: String) {
        updatePersisted { p ->
            p.copy(recentApps = p.recentApps.filterNot { it.appId == appId })
        }
    }

    fun clearAllRecents() {
        updatePersisted { it.copy(recentApps = emptyList()) }
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.NONE) }
    }

    private fun recordRecentApp(app: LauncherApp) {
        val subtitle = when (app.category) {
            AppCategory.SOCIAL -> "Active conversation"
            AppCategory.PRODUCTIVITY -> "Saved locally"
            AppCategory.ENTERTAINMENT -> "Paused recently"
            AppCategory.CREATIVITY -> "Ready to capture"
            AppCategory.SYSTEM -> "NightXOS System"
            else -> app.category.title
        }
        updatePersisted { p ->
            val filtered = p.recentApps.filterNot { it.appId == app.id }
            val newItem = RecentAppItem(
                appId = app.id,
                label = p.overrides[app.id]?.customLabel ?: app.label,
                timestamp = System.currentTimeMillis(),
                accentHex = p.overrides[app.id]?.customTintHex ?: app.tileStartHex,
                subtitle = subtitle,
            )
            p.copy(recentApps = (listOf(newItem) + filtered).take(12))
        }
    }

    // ---- Gesture Action Dispatcher ----
    fun executeGesture(action: GestureAction, homePageIndex: Int, libraryPageIndex: Int) {
        when (action) {
            GestureAction.SPOTLIGHT -> openOverlay(ActiveOverlay.SPOTLIGHT)
            GestureAction.CONTROL_CENTER -> openOverlay(ActiveOverlay.CONTROL_CENTER)
            GestureAction.APP_LIBRARY -> {
                closeOverlays()
                _events.tryEmit(LauncherEvent.JumpToPage(libraryPageIndex))
            }
            GestureAction.RECENT_APPS -> openOverlay(ActiveOverlay.RECENT_APPS)
            GestureAction.TOGGLE_DARK_MODE -> toggleDarkMode()
            GestureAction.OPEN_STUDIO -> openOverlay(ActiveOverlay.CUSTOMIZATION_STUDIO)
            GestureAction.HOME_PAGE -> {
                closeOverlays()
                toggleEditMode(false)
                _events.tryEmit(LauncherEvent.JumpToPage(homePageIndex))
            }
            GestureAction.NONE -> Unit
        }
    }

    // ---- Home Grid Manipulation (Move, Reorder, Delete, Add Page, Add Widget) ----
    fun removeSlot(pageIndex: Int, slotId: String) {
        updatePersisted { p ->
            val pages = p.pages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updatePersisted p
            val removed = page.slots.firstOrNull { it.id == slotId } ?: return@updatePersisted p
            val nextSlots = page.slots.filterNot { it.id == slotId }
            pages[pageIndex] = page.copy(slots = nextSlots)
            val nextWidgets = if (removed.kind == HomeSlotKind.WIDGET) p.widgets - removed.refId else p.widgets
            val nextFolders = if (removed.kind == HomeSlotKind.FOLDER) p.folders - removed.refId else p.folders
            p.copy(pages = pages, widgets = nextWidgets, folders = nextFolders)
        }
    }

    fun removeAppFromFolder(folderId: String, appId: String) {
        updatePersisted { p ->
            val folder = p.folders[folderId] ?: return@updatePersisted p
            val updated = folder.appIds.filterNot { it == appId }
            if (updated.isEmpty()) {
                val pages = p.pages.map { page ->
                    page.copy(slots = page.slots.filterNot { it.kind == HomeSlotKind.FOLDER && it.refId == folderId })
                }
                p.copy(pages = pages, folders = p.folders - folderId)
            } else {
                p.copy(folders = p.folders + (folderId to folder.copy(appIds = updated)))
            }
        }
    }

    fun reorderSlotOnPage(pageIndex: Int, fromIndex: Int, toIndex: Int) {
        updatePersisted { p ->
            val pages = p.pages.toMutableList()
            val page = pages.getOrNull(pageIndex) ?: return@updatePersisted p
            val list = page.slots.toMutableList()
            if (fromIndex !in list.indices || toIndex !in list.indices || fromIndex == toIndex) return@updatePersisted p
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            pages[pageIndex] = page.copy(slots = list)
            p.copy(pages = pages)
        }
    }

    fun moveSlotByDelta(pageIndex: Int, slotId: String, delta: Int) {
        val page = _uiState.value.persisted.pages.getOrNull(pageIndex) ?: return
        val from = page.slots.indexOfFirst { it.id == slotId }
        if (from == -1) return
        val to = (from + delta).coerceIn(0, page.slots.lastIndex)
        if (from != to) reorderSlotOnPage(pageIndex, from, to)
    }

    fun moveSlotToAdjacentPage(pageIndex: Int, slotId: String, targetPageDelta: Int) {
        updatePersisted { p ->
            val pages = p.pages.toMutableList()
            val sourcePage = pages.getOrNull(pageIndex) ?: return@updatePersisted p
            val slot = sourcePage.slots.firstOrNull { it.id == slotId } ?: return@updatePersisted p
            val targetIdx = pageIndex + targetPageDelta
            if (targetIdx < 0) return@updatePersisted p
            if (targetIdx >= pages.size) {
                pages.add(LauncherPage(id = "page_${UUID.randomUUID().toString().take(6)}", slots = listOf(slot)))
            } else {
                val dest = pages[targetIdx]
                pages[targetIdx] = dest.copy(slots = dest.slots + slot)
            }
            pages[pageIndex] = sourcePage.copy(slots = sourcePage.slots.filterNot { it.id == slotId })
            p.copy(pages = pages)
        }
        _events.tryEmit(LauncherEvent.Toast("Moved to page ${pageIndex + targetPageDelta + 1}"))
    }

    fun addAppToHome(appId: String, pageIndex: Int = 0) {
        updatePersisted { p ->
            val pages = p.pages.toMutableList()
            val targetIdx = pageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            if (pages.isEmpty()) {
                pages.add(LauncherPage(id = "page_1", slots = emptyList()))
            }
            val already = pages[targetIdx].slots.any { it.kind == HomeSlotKind.APP && it.refId == appId }
            if (already) return@updatePersisted p
            val newSlot = HomeSlot("s_${UUID.randomUUID().toString().take(8)}", HomeSlotKind.APP, appId)
            pages[targetIdx] = pages[targetIdx].copy(slots = pages[targetIdx].slots + newSlot)
            p.copy(pages = pages)
        }
        _events.tryEmit(LauncherEvent.Toast("Added to Home Screen"))
    }

    fun addWidgetToHome(type: WidgetType, pageIndex: Int) {
        val wId = "w_${UUID.randomUUID().toString().take(8)}"
        val sId = "sw_${UUID.randomUUID().toString().take(8)}"
        updatePersisted { p ->
            val pages = p.pages.toMutableList()
            val idx = pageIndex.coerceIn(0, (pages.size - 1).coerceAtLeast(0))
            if (pages.isEmpty()) {
                pages.add(LauncherPage(id = "page_1", slots = emptyList()))
            }
            val page = pages[idx]
            val newSlot = HomeSlot(sId, HomeSlotKind.WIDGET, wId)
            pages[idx] = page.copy(slots = listOf(newSlot) + page.slots)
            p.copy(pages = pages, widgets = p.widgets + (wId to WidgetData(wId, type)))
        }
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.NONE) }
        _events.tryEmit(LauncherEvent.Toast("${type.label} widget added"))
    }

    fun addBlankPage() {
        updatePersisted { p ->
            val newPage = LauncherPage(id = "page_${UUID.randomUUID().toString().take(6)}", slots = emptyList())
            p.copy(pages = p.pages + newPage)
        }
        _events.tryEmit(LauncherEvent.Toast("New home page added"))
    }

    fun removeBlankPage(pageIndex: Int) {
        updatePersisted { p ->
            if (p.pages.size <= 1) return@updatePersisted p
            val page = p.pages.getOrNull(pageIndex) ?: return@updatePersisted p
            if (page.slots.isNotEmpty()) return@updatePersisted p
            p.copy(pages = p.pages.toMutableList().apply { removeAt(pageIndex) })
        }
    }

    fun toggleDockApp(appId: String) {
        updatePersisted { p ->
            val dock = p.dockAppIds.toMutableList()
            if (appId in dock) {
                if (dock.size > 1) dock.remove(appId)
            } else {
                if (dock.size < 4) dock.add(appId) else dock[dock.lastIndex] = appId
            }
            p.copy(dockAppIds = dock)
        }
    }

    // ---- Custom Icons & Badges ----
    fun saveAppOverride(appId: String, override: CustomAppOverride) {
        updatePersisted { p ->
            p.copy(overrides = p.overrides + (appId to override))
        }
        _events.tryEmit(LauncherEvent.Toast("Icon updated"))
    }

    fun resetAppOverride(appId: String) {
        updatePersisted { p ->
            p.copy(overrides = p.overrides - appId)
        }
    }

    fun setBadgeCount(appId: String, count: Int) {
        updatePersisted { p ->
            val existing = p.overrides[appId] ?: CustomAppOverride()
            val clamped = count.coerceIn(0, 999)
            p.copy(overrides = p.overrides + (appId to existing.copy(badgeCount = clamped, hideBadge = clamped == 0)))
        }
    }

    fun clearAllBadges() {
        updatePersisted { p ->
            val updated = p.overrides.toMutableMap()
            _uiState.value.allApps.forEach { app ->
                val cur = updated[app.id] ?: CustomAppOverride()
                updated[app.id] = cur.copy(badgeCount = 0, hideBadge = true)
            }
            p.copy(overrides = updated)
        }
        _events.tryEmit(LauncherEvent.Toast("All badges cleared"))
    }

    fun resetBadgesToDefaults() {
        updatePersisted { p ->
            val updated = p.overrides.mapValues { (_, ov) ->
                ov.copy(badgeCount = null, hideBadge = false)
            }
            p.copy(overrides = updated)
        }
        _events.tryEmit(LauncherEvent.Toast("Badges reset to default"))
    }

    fun resetLayoutToDefault() {
        val apps = _uiState.value.allApps
        val fresh = buildInitialState(apps).copy(settings = _uiState.value.persisted.settings)
        updatePersisted { fresh }
        _events.tryEmit(LauncherEvent.Toast("Layout reset to default"))
    }

    fun resolveAppLabel(app: LauncherApp): String {
        return _uiState.value.persisted.overrides[app.id]?.customLabel?.takeIf { it.isNotBlank() } ?: app.label
    }

    fun resolveBadgeCount(app: LauncherApp): Int {
        val s = _uiState.value.persisted.settings
        if (!s.showBadges) return 0
        val ov = _uiState.value.persisted.overrides[app.id]
        if (ov?.hideBadge == true) return 0
        return ov?.badgeCount ?: app.defaultBadge
    }

    fun launchSystemIntent(intent: Intent) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            getApplication<Application>().startActivity(intent)
        } catch (_: Exception) {
            _events.tryEmit(LauncherEvent.Toast("Unable to open system screen"))
        }
    }
}
