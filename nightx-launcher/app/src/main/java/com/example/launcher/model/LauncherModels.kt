package com.example.launcher.model

import androidx.compose.runtime.Immutable

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System"),
}

enum class IconStyle(val label: String, val subtitle: String) {
    CLASSIC("Classic", "Vibrant iOS squircles"),
    NIGHT_DARK("Night Dark", "Obsidian plates with glowing glyphs"),
    TINTED("Tinted Glass", "Unified monochrome tinted icons"),
    MINIMAL("Minimal", "Clean translucent linework"),
    ORIGINAL("System", "Native app icons in squircle mask"),
}

enum class IconShape(val label: String, val cornerFraction: Float) {
    SQUIRCLE("Squircle", 0.24f),
    ROUNDED("Soft", 0.30f),
    PILL("Sharp", 0.16f),
    CIRCLE("Circle", 0.50f),
}

enum class BadgeStyle(val label: String) {
    COUNT_PILL("Count Pill"),
    MINIMAL_DOT("Dot"),
    GLOW_RING("Glow Ring"),
    SQUARE_TAG("Square"),
}

enum class WidgetStyle(val label: String) {
    FROSTED("Frosted Glass"),
    SOLID("Solid"),
    TINTED("Accent Tinted"),
    OUTLINE("Clear Outline"),
}

enum class AnimationFeel(val label: String, val damping: Float, val stiffness: Float) {
    SNAPPY("Snappy", 0.88f, 520f),
    FLUID("iOS Fluid", 0.78f, 360f),
    RELAXED("Silk", 0.84f, 220f),
}

enum class WallpaperPreset(val id: String, val label: String, val isLight: Boolean) {
    MIDNIGHT("midnight", "Obsidian Glass", false),
    AURORA("aurora", "Aurora Void", false),
    SOLAR_DUSK("solar_dusk", "Solar Dusk", false),
    PRISM_LIGHT("prism_light", "Alabaster Prism", true),
    CUSTOM("custom", "Custom Photo", false),
}

enum class GestureAction(val label: String) {
    SPOTLIGHT("Spotlight Search"),
    CONTROL_CENTER("Control Center"),
    APP_LIBRARY("App Library"),
    RECENT_APPS("Recent Apps Switcher"),
    TOGGLE_DARK_MODE("Toggle Dark Mode"),
    OPEN_STUDIO("NightXOS Studio"),
    HOME_PAGE("Jump to Home"),
    NONE("Disabled"),
}

enum class AccentPreset(val id: String, val label: String, val hex: Long) {
    CYAN("cyan", "Cyan", 0xFF38BDF8),
    BLUE("blue", "iOS Blue", 0xFF0A84FF),
    INDIGO("indigo", "Indigo", 0xFF6366F1),
    VIOLET("violet", "Violet", 0xFFA855F7),
    EMERALD("emerald", "Emerald", 0xFF10B981),
    AMBER("amber", "Amber", 0xFFF59E0B),
    ROSE("rose", "Rose", 0xFFF43F5E),
    SILVER("silver", "Titanium", 0xFFCBD5E1),
}

enum class BadgeColorPreset(val id: String, val label: String, val hex: Long) {
    IOS_RED("red", "iOS Red", 0xFFFF3B30),
    NIGHT_CYAN("cyan", "Cyan", 0xFF06B6D4),
    VIOLET("violet", "Violet", 0xFF9333EA),
    EMERALD("emerald", "Emerald", 0xFF10B981),
    AMBER("amber", "Amber", 0xFFF59E0B),
    ACCENT("accent", "Match Accent", 0x00000000),
}

enum class AppCategory(val title: String) {
    SUGGESTIONS("Suggestions"),
    RECENTLY_ADDED("Recently Added"),
    SOCIAL("Social"),
    UTILITIES("Utilities"),
    PRODUCTIVITY("Productivity"),
    ENTERTAINMENT("Entertainment"),
    CREATIVITY("Creativity"),
    SYSTEM("System & Tools"),
}

enum class WidgetType(val label: String, val isWide: Boolean, val description: String) {
    CLOCK("Clock", false, "Live digital & analog NightXOS time"),
    WEATHER("Weather", false, "Local atmospheric conditions"),
    BATTERY("Device Health", false, "Live battery, RAM & storage"),
    CALENDAR("Calendar", false, "Today's date & agenda glance"),
    MEDIA("Now Playing", true, "Quick media controls & track status"),
    QUICK_TOGGLES("Quick Control", true, "Dark mode, Focus, Flashlight & Studio"),
    NOTES("Quick Note", true, "Editable scratchpad on home screen"),
    SMART_STACK("Smart Stack", true, "Swipe vertically between live widgets"),
}

enum class MiniAppType {
    CALCULATOR,
    NOTES,
    CLOCK,
    WEATHER,
    TERMINAL,
    FOCUS,
}

@Immutable
data class LauncherApp(
    val id: String,
    val label: String,
    val packageName: String? = null,
    val activityName: String? = null,
    val category: AppCategory = AppCategory.UTILITIES,
    val isBuiltIn: Boolean = false,
    val glyphKey: String = "apps",
    val tileStartHex: Long = 0xFF3B82F6,
    val tileEndHex: Long = 0xFF1D4ED8,
    val intentAction: String? = null,
    val intentUri: String? = null,
    val miniApp: MiniAppType? = null,
    val defaultBadge: Int = 0,
    val installedTime: Long = 0L,
)

@Immutable
data class CustomAppOverride(
    val customLabel: String? = null,
    val customTintHex: Long? = null,
    val customGlyphKey: String? = null,
    val badgeCount: Int? = null,
    val hideBadge: Boolean = false,
)

@Immutable
data class FolderData(
    val id: String,
    val name: String,
    val appIds: List<String>,
)

@Immutable
data class WidgetData(
    val id: String,
    val type: WidgetType,
)

enum class HomeSlotKind {
    APP,
    FOLDER,
    WIDGET,
}

@Immutable
data class HomeSlot(
    val id: String,
    val kind: HomeSlotKind,
    val refId: String,
)

@Immutable
data class LauncherPage(
    val id: String,
    val slots: List<HomeSlot>,
)

@Immutable
data class LauncherSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val amoledBlack: Boolean = false,
    val accentId: String = AccentPreset.CYAN.id,
    val wallpaperId: String = WallpaperPreset.MIDNIGHT.id,
    val customWallpaperUri: String? = null,
    val wallpaperDim: Float = 0.14f,
    val wallpaperParallax: Boolean = true,
    val iconStyle: IconStyle = IconStyle.CLASSIC,
    val iconShape: IconShape = IconShape.SQUIRCLE,
    val iconScale: Float = 1.0f,
    val showLabels: Boolean = true,
    val showSearchPill: Boolean = true,
    val dockOpacity: Float = 0.62f,
    val showBadges: Boolean = true,
    val badgeStyle: BadgeStyle = BadgeStyle.COUNT_PILL,
    val badgeColorId: String = BadgeColorPreset.IOS_RED.id,
    val widgetStyle: WidgetStyle = WidgetStyle.FROSTED,
    val widgetOpacity: Float = 0.72f,
    val animationFeel: AnimationFeel = AnimationFeel.FLUID,
    val swipeDownAction: GestureAction = GestureAction.SPOTLIGHT,
    val swipeUpBottomAction: GestureAction = GestureAction.RECENT_APPS,
    val doubleTapAction: GestureAction = GestureAction.TOGGLE_DARK_MODE,
    val pinchInAction: GestureAction = GestureAction.OPEN_STUDIO,
    val focusModeEnabled: Boolean = false,
    val reduceMotion: Boolean = false,
)

@Immutable
data class RecentAppItem(
    val appId: String,
    val label: String,
    val timestamp: Long,
    val accentHex: Long,
    val subtitle: String,
)

@Immutable
data class DeviceTelemetryState(
    val batteryPercent: Int = 86,
    val isCharging: Boolean = false,
    val storageUsedGb: Float = 42.3f,
    val storageTotalGb: Float = 128f,
    val ramUsedGb: Float = 3.8f,
    val ramTotalGb: Float = 8f,
    val volumeFraction: Float = 0.65f,
    val brightnessPreview: Float = 0.78f,
    val flashlightOn: Boolean = false,
    val flashlightAvailable: Boolean = true,
    val isDefaultHome: Boolean = false,
)

@Immutable
data class PersistedLauncherState(
    val settings: LauncherSettings = LauncherSettings(),
    val pages: List<LauncherPage> = emptyList(),
    val dockAppIds: List<String> = emptyList(),
    val folders: Map<String, FolderData> = emptyMap(),
    val widgets: Map<String, WidgetData> = emptyMap(),
    val overrides: Map<String, CustomAppOverride> = emptyMap(),
    val quickNote: String = "NightXOS build notes:\n• Hold any icon for jiggle mode\n• Swipe up from bottom for Recent Apps\n• Swipe down for Spotlight search",
    val recentApps: List<RecentAppItem> = emptyList(),
    val hiddenAppIds: Set<String> = emptySet(),
    val todayWidgets: List<WidgetData> = emptyList(),
)

enum class ActiveOverlay {
    NONE,
    SPOTLIGHT,
    CONTROL_CENTER,
    RECENT_APPS,
    CUSTOMIZATION_STUDIO,
    WIDGET_PICKER,
}

enum class StudioTab(val label: String) {
    LOOK("Look"),
    ICONS("Icons"),
    BADGES("Badges"),
    WIDGETS("Widgets"),
    GESTURES("Gestures"),
    SYSTEM("System"),
}
