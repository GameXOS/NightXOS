package com.example.launcher.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.model.AppCategory
import com.example.launcher.model.CustomAppOverride
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherSettings
import com.example.ui.theme.LocalNightXOSGlass
import java.util.Locale

@Composable
fun AppLibraryPage(
    allApps: List<LauncherApp>,
    searchQuery: String,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    resolveBadge: (LauncherApp) -> Int,
    onSearchChange: (String) -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongClickApp: (LauncherApp) -> Unit,
    onExpandCategory: (AppCategory) -> Unit,
    onAddToHome: (LauncherApp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current

    val categorized = remember(allApps) {
        buildAppLibraryCategories(allApps)
    }

    val filteredList = remember(allApps, searchQuery, overrides) {
        val q = searchQuery.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) emptyList()
        else allApps.filter { app ->
            val label = overrides[app.id]?.customLabel ?: app.label
            label.lowercase(Locale.getDefault()).contains(q) ||
                app.category.title.lowercase(Locale.getDefault()).contains(q)
        }.sortedBy { (overrides[it.id]?.customLabel ?: it.label).lowercase(Locale.getDefault()) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 600.dp)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        // iOS App Library frosted search bar
        GlassSurface(
            shape = RoundedCornerShape(16.dp),
            alphaOverride = if (glass.isDark) 0.56f else 0.72f,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("app_library_search"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search App Library",
                    tint = glass.textSecondary,
                    modifier = Modifier.size(20.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "App Library",
                            style = MaterialTheme.typography.bodyLarge,
                            color = glass.textSecondary,
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = glass.textPrimary),
                        singleLine = true,
                        cursorBrush = SolidColor(glass.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = glass.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (searchQuery.isNotBlank()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filteredList, key = { it.id }) { app ->
                    GlassSurface(
                        shape = RoundedCornerShape(18.dp),
                        alphaOverride = if (glass.isDark) 0.54f else 0.72f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLaunchApp(app) },
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AppIconGlyphTile(
                                app = app,
                                style = settings.iconStyle,
                                shape = settings.iconShape,
                                override = overrides[app.id],
                                nativeIcon = getNativeIcon(app.id),
                                accentColor = glass.accent,
                                size = 44.dp,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = overrides[app.id]?.customLabel ?: app.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = glass.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = app.category.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = glass.textSecondary,
                                )
                            }
                            IconButton(onClick = { onAddToHome(app) }) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add ${app.label} to Home",
                                    tint = glass.accent,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(categorized, key = { it.first.name }) { (category, apps) ->
                    CategoryFolderCard(
                        category = category,
                        apps = apps,
                        settings = settings,
                        overrides = overrides,
                        getNativeIcon = getNativeIcon,
                        resolveBadge = resolveBadge,
                        onLaunchApp = onLaunchApp,
                        onLongClickApp = onLongClickApp,
                        onExpand = { onExpandCategory(category) },
                    )
                }
            }
        }
    }
}

private fun buildAppLibraryCategories(allApps: List<LauncherApp>): List<Pair<AppCategory, List<LauncherApp>>> {
    val result = mutableListOf<Pair<AppCategory, List<LauncherApp>>>()
    val suggestions = allApps.sortedByDescending { it.defaultBadge }.take(6)
    if (suggestions.isNotEmpty()) result.add(AppCategory.SUGGESTIONS to suggestions)

    val recent = allApps.sortedByDescending { it.installedTime }.take(6)
    if (recent.isNotEmpty()) result.add(AppCategory.RECENTLY_ADDED to recent)

    listOf(
        AppCategory.SOCIAL,
        AppCategory.PRODUCTIVITY,
        AppCategory.UTILITIES,
        AppCategory.ENTERTAINMENT,
        AppCategory.CREATIVITY,
        AppCategory.SYSTEM,
    ).forEach { cat ->
        val items = allApps.filter { it.category == cat }
        if (items.isNotEmpty()) result.add(cat to items)
    }
    return result
}

@Composable
private fun CategoryFolderCard(
    category: AppCategory,
    apps: List<LauncherApp>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    resolveBadge: (LauncherApp) -> Int,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongClickApp: (LauncherApp) -> Unit,
    onExpand: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    val top3 = apps.take(3)
    val overflow = apps.drop(3).take(4)

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        GlassSurface(
            shape = RoundedCornerShape(28.dp),
            alphaOverride = if (glass.isDark) 0.48f else 0.60f,
            modifier = Modifier
                .fillMaxWidth()
                .height(166.dp)
                .clickable(onClick = onExpand),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    top3.getOrNull(0)?.let { app ->
                        AppIconItem(
                            app = app,
                            settings = settings,
                            override = overrides[app.id],
                            nativeIcon = getNativeIcon(app.id),
                            badgeCount = resolveBadge(app),
                            isEditMode = false,
                            jiggleSeed = 0,
                            showLabel = false,
                            iconSize = 54.dp,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongClickApp(app) },
                        )
                    } ?: Spacer(modifier = Modifier.size(54.dp))

                    top3.getOrNull(1)?.let { app ->
                        AppIconItem(
                            app = app,
                            settings = settings,
                            override = overrides[app.id],
                            nativeIcon = getNativeIcon(app.id),
                            badgeCount = resolveBadge(app),
                            isEditMode = false,
                            jiggleSeed = 1,
                            showLabel = false,
                            iconSize = 54.dp,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongClickApp(app) },
                        )
                    } ?: Spacer(modifier = Modifier.size(54.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    top3.getOrNull(2)?.let { app ->
                        AppIconItem(
                            app = app,
                            settings = settings,
                            override = overrides[app.id],
                            nativeIcon = getNativeIcon(app.id),
                            badgeCount = resolveBadge(app),
                            isEditMode = false,
                            jiggleSeed = 2,
                            showLabel = false,
                            iconSize = 54.dp,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongClickApp(app) },
                        )
                    } ?: Spacer(modifier = Modifier.size(54.dp))

                    // Mini 2x2 quad cluster (tap to expand category)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onExpand)
                            .padding(2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                overflow.getOrNull(0)?.let {
                                    AppIconGlyphTile(
                                        app = it, style = settings.iconStyle, shape = settings.iconShape,
                                        override = overrides[it.id], nativeIcon = getNativeIcon(it.id),
                                        accentColor = glass.accent, size = 23.dp,
                                    )
                                }
                                overflow.getOrNull(1)?.let {
                                    AppIconGlyphTile(
                                        app = it, style = settings.iconStyle, shape = settings.iconShape,
                                        override = overrides[it.id], nativeIcon = getNativeIcon(it.id),
                                        accentColor = glass.accent, size = 23.dp,
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                overflow.getOrNull(2)?.let {
                                    AppIconGlyphTile(
                                        app = it, style = settings.iconStyle, shape = settings.iconShape,
                                        override = overrides[it.id], nativeIcon = getNativeIcon(it.id),
                                        accentColor = glass.accent, size = 23.dp,
                                    )
                                }
                                overflow.getOrNull(3)?.let {
                                    AppIconGlyphTile(
                                        app = it, style = settings.iconStyle, shape = settings.iconShape,
                                        override = overrides[it.id], nativeIcon = getNativeIcon(it.id),
                                        accentColor = glass.accent, size = 23.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = category.title,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
            color = glass.textOnWallpaper,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun ExpandedCategoryOverlay(
    category: AppCategory?,
    allApps: List<LauncherApp>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    resolveBadge: (LauncherApp) -> Int,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongClickApp: (LauncherApp) -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = category != null,
        enter = fadeIn() + scaleIn(initialScale = 0.78f, animationSpec = spring(dampingRatio = settings.animationFeel.damping, stiffness = settings.animationFeel.stiffness)),
        exit = fadeOut() + scaleOut(targetScale = 0.82f),
    ) {
        if (category != null) {
            val apps = when (category) {
                AppCategory.SUGGESTIONS -> allApps.sortedByDescending { it.defaultBadge }.take(12)
                AppCategory.RECENTLY_ADDED -> allApps.sortedByDescending { it.installedTime }.take(12)
                else -> allApps.filter { it.category == category }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(glass.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 380.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {}),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 16.dp),
                    )
                    GlassSurface(
                        shape = RoundedCornerShape(32.dp),
                        alphaOverride = if (glass.isDark) 0.58f else 0.78f,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            verticalArrangement = Arrangement.spacedBy(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(18.dp),
                        ) {
                            items(apps, key = { it.id }) { app ->
                                AppIconItem(
                                    app = app,
                                    settings = settings,
                                    override = overrides[app.id],
                                    nativeIcon = getNativeIcon(app.id),
                                    badgeCount = resolveBadge(app),
                                    isEditMode = false,
                                    jiggleSeed = 0,
                                    showLabel = true,
                                    iconSize = 52.dp,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongClickApp(app) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
