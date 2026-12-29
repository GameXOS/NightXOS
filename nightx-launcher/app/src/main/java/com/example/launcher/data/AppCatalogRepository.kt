package com.example.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.MediaStore
import android.provider.Settings
import com.example.launcher.model.AppCategory
import com.example.launcher.model.FolderData
import com.example.launcher.model.HomeSlot
import com.example.launcher.model.HomeSlotKind
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherPage
import com.example.launcher.model.MiniAppType
import com.example.launcher.model.WidgetData
import com.example.launcher.model.WidgetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

class AppCatalogRepository(private val context: Context) {

    private val iconCache = mutableMapOf<String, Drawable>()

    fun getCachedNativeIcon(appId: String): Drawable? = iconCache[appId]

    suspend fun loadAllApps(): List<LauncherApp> = withContext(Dispatchers.IO) {
        val curated = curatedNightXOSApps()
        val installed = queryInstalledApps()
        val curatedIds = curated.map { it.id }.toSet()
        // Merge real installed apps, avoiding duplicates with NightXOS itself
        val merged = curated + installed.filterNot { it.id in curatedIds }
        merged
    }

    private fun queryInstalledApps(): List<LauncherApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = try {
            pm.queryIntentActivities(intent, 0)
        } catch (_: Exception) {
            emptyList()
        }

        val myPkg = context.packageName
        return resolveInfos
            .filter { it.activityInfo.packageName != myPkg }
            .distinctBy { "${it.activityInfo.packageName}/${it.activityInfo.name}" }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val act = info.activityInfo.name
                val id = "pkg:$pkg"
                val label = info.loadLabel(pm).toString().ifBlank { pkg.substringAfterLast('.') }
                try {
                    iconCache[id] = info.loadIcon(pm)
                } catch (_: Exception) {
                    // Fallback glyph rendering handled gracefully
                }
                val installedTime = try {
                    pm.getPackageInfo(pkg, 0).firstInstallTime
                } catch (_: Exception) {
                    0L
                }
                val category = classifyPackage(pkg, label)
                val colors = paletteForCategory(category, pkg.hashCode())
                LauncherApp(
                    id = id,
                    label = label,
                    packageName = pkg,
                    activityName = act,
                    category = category,
                    isBuiltIn = false,
                    glyphKey = glyphForPackage(pkg, label),
                    tileStartHex = colors.first,
                    tileEndHex = colors.second,
                    installedTime = installedTime,
                )
            }
            .sortedBy { it.label.lowercase(Locale.getDefault()) }
    }

    fun launchApp(app: LauncherApp): LaunchResult {
        if (app.miniApp != null) {
            return LaunchResult.OpenMiniApp(app.miniApp)
        }
        if (app.id == "nx:studio") {
            return LaunchResult.OpenStudio
        }
        if (app.id == "nx:library") {
            return LaunchResult.OpenAppLibrary
        }
        // Try launching exact package/activity if installed
        if (!app.packageName.isNullOrBlank()) {
            try {
                val launchIntent = if (!app.activityName.isNullOrBlank()) {
                    Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        component = ComponentName(app.packageName, app.activityName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                    }
                } else {
                    context.packageManager.getLaunchIntentForPackage(app.packageName)?.apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                if (launchIntent != null) {
                    context.startActivity(launchIntent)
                    return LaunchResult.LaunchedExternal(app.label)
                }
            } catch (_: Exception) {
                // Fall through to generic intent
            }
        }
        // Fallback zero-permission system intents for built-in iOS suite apps
        if (!app.intentAction.isNullOrBlank()) {
            try {
                val intent = Intent(app.intentAction).apply {
                    if (!app.intentUri.isNullOrBlank()) {
                        data = Uri.parse(app.intentUri)
                    }
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                    return LaunchResult.LaunchedExternal(app.label)
                }
            } catch (_: Exception) {
                // Fallback message below
            }
        }
        return LaunchResult.Unavailable("${app.label} isn't available on this device")
    }

    fun openAppInfo(app: LauncherApp): Boolean {
        val pkg = app.packageName ?: return false
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", pkg, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openSystemPanel(panelAction: String) {
        try {
            val intent = Intent(panelAction).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } catch (_: Exception) {
                // Ignore if headless
            }
        }
    }

    fun classifyPackage(pkg: String, label: String): AppCategory {
        val text = "$pkg $label".lowercase(Locale.getDefault())
        return when {
            listOf("settings", "launcher", "system", "android.vending", "play", "security", "permission")
                .any { text.contains(it) } -> AppCategory.SYSTEM
            listOf("whatsapp", "telegram", "discord", "instagram", "twitter", "x.com", "social", "snapchat", "messenger", "chat", "signal", "reddit", "dialer", "phone", "contacts", "sms", "mms", "telecom")
                .any { text.contains(it) } -> AppCategory.SOCIAL
            listOf("youtube", "netflix", "spotify", "music", "video", "media", "twitch", "podcast", "audio", "radio", "vlc", "movie", "game", "arcade")
                .any { text.contains(it) } -> AppCategory.ENTERTAINMENT
            listOf("camera", "photo", "gallery", "snapseed", "lightroom", "canva", "figma", "draw", "paint", "studio", "editor")
                .any { text.contains(it) } -> AppCategory.CREATIVITY
            listOf("mail", "gmail", "outlook", "docs", "sheet", "drive", "note", "keep", "notion", "calendar", "slack", "teams", "zoom", "meet", "office", "pdf", "files", "task", "todo")
                .any { text.contains(it) } -> AppCategory.PRODUCTIVITY
            else -> AppCategory.UTILITIES
        }
    }

    private fun glyphForPackage(pkg: String, label: String): String {
        val t = "$pkg $label".lowercase(Locale.getDefault())
        return when {
            t.contains("phone") || t.contains("dial") -> "phone"
            t.contains("message") || t.contains("sms") || t.contains("chat") -> "messages"
            t.contains("mail") || t.contains("gmail") -> "mail"
            t.contains("chrome") || t.contains("browser") || t.contains("firefox") -> "safari"
            t.contains("camera") -> "camera"
            t.contains("photo") || t.contains("gallery") -> "photos"
            t.contains("music") || t.contains("spotify") -> "music"
            t.contains("map") -> "maps"
            t.contains("calendar") -> "calendar"
            t.contains("clock") || t.contains("alarm") -> "clock"
            t.contains("calc") -> "calculator"
            t.contains("setting") -> "settings"
            t.contains("file") -> "files"
            t.contains("video") || t.contains("youtube") -> "video"
            t.contains("note") || t.contains("keep") -> "notes"
            t.contains("store") || t.contains("vending") -> "store"
            t.contains("contact") -> "contacts"
            else -> "apps"
        }
    }

    private fun paletteForCategory(category: AppCategory, hash: Int): Pair<Long, Long> {
        return when (category) {
            AppCategory.SOCIAL -> 0xFF34D399L to 0xFF059669L
            AppCategory.ENTERTAINMENT -> 0xFFFB7185L to 0xFFE11D48L
            AppCategory.CREATIVITY -> 0xFFC084FCL to 0xFF7C3AEDL
            AppCategory.PRODUCTIVITY -> 0xFF60A5FAL to 0xFF2563EBL
            AppCategory.SYSTEM -> 0xFF94A3B8L to 0xFF475569L
            else -> if (hash % 2 == 0) 0xFF38BDF8L to 0xFF0284C7L else 0xFF818CF8L to 0xFF4F46E5L
        }
    }

    fun curatedNightXOSApps(): List<LauncherApp> = listOf(
        LauncherApp(
            id = "nx:phone", label = "Phone", category = AppCategory.SOCIAL, isBuiltIn = true,
            glyphKey = "phone", tileStartHex = 0xFF34C759, tileEndHex = 0xFF1E9E43,
            intentAction = Intent.ACTION_DIAL, defaultBadge = 2,
        ),
        LauncherApp(
            id = "nx:messages", label = "Messages", category = AppCategory.SOCIAL, isBuiltIn = true,
            glyphKey = "messages", tileStartHex = 0xFF4ADE80, tileEndHex = 0xFF16A34A,
            intentAction = Intent.ACTION_SENDTO, intentUri = "smsto:", defaultBadge = 5,
        ),
        LauncherApp(
            id = "nx:safari", label = "Safari", category = AppCategory.UTILITIES, isBuiltIn = true,
            glyphKey = "safari", tileStartHex = 0xFF38BDF8, tileEndHex = 0xFF007AFF,
            intentAction = Intent.ACTION_VIEW, intentUri = "https://www.google.com",
        ),
        LauncherApp(
            id = "nx:music", label = "Music", category = AppCategory.ENTERTAINMENT, isBuiltIn = true,
            glyphKey = "music", tileStartHex = 0xFFFF5E7E, tileEndHex = 0xFFFA233B,
            intentAction = Intent.ACTION_MAIN,
        ),
        LauncherApp(
            id = "nx:camera", label = "Camera", category = AppCategory.CREATIVITY, isBuiltIn = true,
            glyphKey = "camera", tileStartHex = 0xFF64748B, tileEndHex = 0xFF334155,
            intentAction = MediaStore.ACTION_IMAGE_CAPTURE,
        ),
        LauncherApp(
            id = "nx:photos", label = "Photos", category = AppCategory.CREATIVITY, isBuiltIn = true,
            glyphKey = "photos", tileStartHex = 0xFFFBBF24, tileEndHex = 0xFFEC4899,
            intentAction = Intent.ACTION_VIEW, intentUri = "content://media/internal/images/media",
        ),
        LauncherApp(
            id = "nx:mail", label = "Mail", category = AppCategory.PRODUCTIVITY, isBuiltIn = true,
            glyphKey = "mail", tileStartHex = 0xFF60A5FA, tileEndHex = 0xFF2563EB,
            intentAction = Intent.ACTION_SENDTO, intentUri = "mailto:", defaultBadge = 14,
        ),
        LauncherApp(
            id = "nx:calendar", label = "Calendar", category = AppCategory.PRODUCTIVITY, isBuiltIn = true,
            glyphKey = "calendar", tileStartHex = 0xFFF8FAFC, tileEndHex = 0xFFE2E8F0,
            intentAction = Intent.ACTION_MAIN, miniApp = MiniAppType.CLOCK,
        ),
        LauncherApp(
            id = "nx:clock", label = "Clock", category = AppCategory.UTILITIES, isBuiltIn = true,
            glyphKey = "clock", tileStartHex = 0xFF1E293B, tileEndHex = 0xFF020617,
            miniApp = MiniAppType.CLOCK,
        ),
        LauncherApp(
            id = "nx:weather", label = "Weather", category = AppCategory.UTILITIES, isBuiltIn = true,
            glyphKey = "weather", tileStartHex = 0xFF38BDF8, tileEndHex = 0xFF0369A1,
            miniApp = MiniAppType.WEATHER,
        ),
        LauncherApp(
            id = "nx:notes", label = "Notes", category = AppCategory.PRODUCTIVITY, isBuiltIn = true,
            glyphKey = "notes", tileStartHex = 0xFFFDE047, tileEndHex = 0xFFEAB308,
            miniApp = MiniAppType.NOTES, defaultBadge = 1,
        ),
        LauncherApp(
            id = "nx:calculator", label = "Calculator", category = AppCategory.UTILITIES, isBuiltIn = true,
            glyphKey = "calculator", tileStartHex = 0xFF334155, tileEndHex = 0xFF0F172A,
            miniApp = MiniAppType.CALCULATOR,
        ),
        LauncherApp(
            id = "nx:maps", label = "Maps", category = AppCategory.UTILITIES, isBuiltIn = true,
            glyphKey = "maps", tileStartHex = 0xFF34D399, tileEndHex = 0xFF0D9488,
            intentAction = Intent.ACTION_VIEW, intentUri = "geo:0,0?q=coffee",
        ),
        LauncherApp(
            id = "nx:files", label = "Files", category = AppCategory.PRODUCTIVITY, isBuiltIn = true,
            glyphKey = "files", tileStartHex = 0xFF3B82F6, tileEndHex = 0xFF1D4ED8,
            intentAction = Intent.ACTION_OPEN_DOCUMENT_TREE,
        ),
        LauncherApp(
            id = "nx:settings", label = "Settings", category = AppCategory.SYSTEM, isBuiltIn = true,
            glyphKey = "settings", tileStartHex = 0xFF94A3B8, tileEndHex = 0xFF475569,
            intentAction = Settings.ACTION_SETTINGS,
        ),
        LauncherApp(
            id = "nx:studio", label = "NightXOS", category = AppCategory.SYSTEM, isBuiltIn = true,
            glyphKey = "studio", tileStartHex = 0xFF6366F1, tileEndHex = 0xFF06B6D4,
            defaultBadge = 1,
        ),
        LauncherApp(
            id = "nx:store", label = "Store", category = AppCategory.SYSTEM, isBuiltIn = true,
            glyphKey = "store", tileStartHex = 0xFF38BDF8, tileEndHex = 0xFF1D4ED8,
            intentAction = Intent.ACTION_VIEW, intentUri = "market://search?q=apps",
        ),
        LauncherApp(
            id = "nx:focus", label = "Focus", category = AppCategory.PRODUCTIVITY, isBuiltIn = true,
            glyphKey = "focus", tileStartHex = 0xFF818CF8, tileEndHex = 0xFF4F46E5,
            miniApp = MiniAppType.FOCUS,
        ),
        LauncherApp(
            id = "nx:terminal", label = "Terminal", category = AppCategory.SYSTEM, isBuiltIn = true,
            glyphKey = "terminal", tileStartHex = 0xFF0F172A, tileEndHex = 0xFF020617,
            miniApp = MiniAppType.TERMINAL,
        ),
        LauncherApp(
            id = "nx:podcasts", label = "Podcasts", category = AppCategory.ENTERTAINMENT, isBuiltIn = true,
            glyphKey = "podcasts", tileStartHex = 0xFFC084FC, tileEndHex = 0xFF7E22CE,
        ),
        LauncherApp(
            id = "nx:tv", label = "Cinema", category = AppCategory.ENTERTAINMENT, isBuiltIn = true,
            glyphKey = "video", tileStartHex = 0xFFF43F5E, tileEndHex = 0xFF9F1239,
        ),
        LauncherApp(
            id = "nx:books", label = "Books", category = AppCategory.ENTERTAINMENT, isBuiltIn = true,
            glyphKey = "books", tileStartHex = 0xFFFB923C, tileEndHex = 0xFFEA580C,
        ),
        LauncherApp(
            id = "nx:health", label = "Wellness", category = AppCategory.CREATIVITY, isBuiltIn = true,
            glyphKey = "health", tileStartHex = 0xFFFB7185, tileEndHex = 0xFFE11D48,
        ),
        LauncherApp(
            id = "nx:wallet", label = "Wallet", category = AppCategory.UTILITIES, isBuiltIn = true,
            glyphKey = "wallet", tileStartHex = 0xFF1F2937, tileEndHex = 0xFF030712,
        ),
    )

    companion object {
        fun buildDefaultPages(): Triple<List<LauncherPage>, Map<String, WidgetData>, Map<String, FolderData>> {
            val widgets = mapOf(
                "w_weather" to WidgetData("w_weather", WidgetType.WEATHER),
                "w_clock" to WidgetData("w_clock", WidgetType.CLOCK),
                "w_stack" to WidgetData("w_stack", WidgetType.SMART_STACK),
                "w_quick" to WidgetData("w_quick", WidgetType.QUICK_TOGGLES),
            )
            val folders = mapOf(
                "f_essentials" to FolderData(
                    id = "f_essentials",
                    name = "NightXOS Tools",
                    appIds = listOf("nx:calculator", "nx:terminal", "nx:focus", "nx:files", "nx:wallet", "nx:store"),
                ),
                "f_media" to FolderData(
                    id = "f_media",
                    name = "Media Hub",
                    appIds = listOf("nx:podcasts", "nx:tv", "nx:books", "nx:health"),
                ),
            )
            val page1 = LauncherPage(
                id = "page_1",
                slots = listOf(
                    HomeSlot("s_w_weather", HomeSlotKind.WIDGET, "w_weather"),
                    HomeSlot("s_w_clock", HomeSlotKind.WIDGET, "w_clock"),
                    HomeSlot("s_photos", HomeSlotKind.APP, "nx:photos"),
                    HomeSlot("s_camera", HomeSlotKind.APP, "nx:camera"),
                    HomeSlot("s_mail", HomeSlotKind.APP, "nx:mail"),
                    HomeSlot("s_calendar", HomeSlotKind.APP, "nx:calendar"),
                    HomeSlot("s_weather", HomeSlotKind.APP, "nx:weather"),
                    HomeSlot("s_clock", HomeSlotKind.APP, "nx:clock"),
                    HomeSlot("s_notes", HomeSlotKind.APP, "nx:notes"),
                    HomeSlot("s_maps", HomeSlotKind.APP, "nx:maps"),
                    HomeSlot("s_settings", HomeSlotKind.APP, "nx:settings"),
                    HomeSlot("s_studio", HomeSlotKind.APP, "nx:studio"),
                    HomeSlot("s_folder_tools", HomeSlotKind.FOLDER, "f_essentials"),
                    HomeSlot("s_folder_media", HomeSlotKind.FOLDER, "f_media"),
                ),
            )
            val page2 = LauncherPage(
                id = "page_2",
                slots = listOf(
                    HomeSlot("s_w_stack", HomeSlotKind.WIDGET, "w_stack"),
                    HomeSlot("s_w_quick", HomeSlotKind.WIDGET, "w_quick"),
                    HomeSlot("s_calc", HomeSlotKind.APP, "nx:calculator"),
                    HomeSlot("s_terminal", HomeSlotKind.APP, "nx:terminal"),
                    HomeSlot("s_focus", HomeSlotKind.APP, "nx:focus"),
                    HomeSlot("s_files", HomeSlotKind.APP, "nx:files"),
                    HomeSlot("s_store", HomeSlotKind.APP, "nx:store"),
                    HomeSlot("s_podcasts", HomeSlotKind.APP, "nx:podcasts"),
                ),
            )
            return Triple(listOf(page1, page2), widgets, folders)
        }

        val defaultDockIds = listOf("nx:phone", "nx:safari", "nx:messages", "nx:music")

        val defaultTodayWidgets = listOf(
            WidgetData("t_battery", WidgetType.BATTERY),
            WidgetData("t_quick", WidgetType.QUICK_TOGGLES),
            WidgetData("t_media", WidgetType.MEDIA),
            WidgetData("t_notes", WidgetType.NOTES),
            WidgetData("t_calendar", WidgetType.CALENDAR),
            WidgetData("t_weather", WidgetType.WEATHER),
        )
    }
}

sealed class LaunchResult {
    data class LaunchedExternal(val appName: String) : LaunchResult()
    data class OpenMiniApp(val type: MiniAppType) : LaunchResult()
    data object OpenStudio : LaunchResult()
    data object OpenAppLibrary : LaunchResult()
    data class Unavailable(val reason: String) : LaunchResult()
}
