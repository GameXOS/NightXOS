package com.example.launcher.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.launcher.model.CustomAppOverride
import com.example.launcher.model.FolderData
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherSettings
import com.example.ui.theme.LocalNightXOSGlass

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FolderIconTile(
    folder: FolderData,
    appMap: Map<String, LauncherApp>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    badgeSum: Int,
    isEditMode: Boolean,
    jiggleSeed: Int,
    tileSize: Dp = 58.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    val jiggle = rememberJiggleAngle(isEditMode && !settings.reduceMotion, jiggleSeed)
    val scaledSize = tileSize * settings.iconScale.coerceIn(0.84f, 1.16f)
    val shape = RoundedCornerShape(scaledSize * settings.iconShape.cornerFraction)
    val previewApps = folder.appIds.mapNotNull { appMap[it] }.take(9)

    Column(
        modifier = modifier
            .graphicsLayer { rotationZ = jiggle }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            GlassSurface(
                shape = shape,
                alphaOverride = if (glass.isDark) 0.42f else 0.52f,
                modifier = Modifier.size(scaledSize),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(scaledSize * 0.12f),
                    verticalArrangement = Arrangement.spacedBy(2.5.dp),
                ) {
                    for (row in 0 until 3) {
                        Row(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                        ) {
                            for (col in 0 until 3) {
                                val app = previewApps.getOrNull(row * 3 + col)
                                if (app != null) {
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                        AppIconGlyphTile(
                                            app = app,
                                            style = settings.iconStyle,
                                            shape = settings.iconShape,
                                            override = overrides[app.id],
                                            nativeIcon = getNativeIcon(app.id),
                                            accentColor = glass.accent,
                                            size = scaledSize * 0.22f,
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            if (badgeSum > 0 && settings.showBadges && !isEditMode) {
                NotificationBadgePill(
                    count = badgeSum,
                    style = settings.badgeStyle,
                    color = resolveBadgeColor(settings.badgeColorId, glass.accent),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-5).dp),
                )
            }

            if (isEditMode && onRemove != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .minimumInteractiveComponentSize()
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xE6D1D5DB))
                        .border(0.75.dp, Color(0x66000000), CircleShape)
                        .clickable(onClick = onRemove),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove ${folder.name} folder",
                        tint = Color(0xFF111827),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        if (settings.showLabels) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                color = glass.textOnWallpaper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(scaledSize + 18.dp),
            )
        }
    }
}

@Composable
fun ExpandedFolderOverlay(
    folder: FolderData?,
    appMap: Map<String, LauncherApp>,
    settings: LauncherSettings,
    overrides: Map<String, CustomAppOverride>,
    getNativeIcon: (String) -> Drawable?,
    resolveBadge: (LauncherApp) -> Int,
    isEditMode: Boolean,
    onRename: (String, String) -> Unit,
    onLaunchApp: (LauncherApp) -> Unit,
    onLongClickApp: (LauncherApp) -> Unit,
    onRemoveApp: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    val glass = LocalNightXOSGlass.current
    AnimatedVisibility(
        visible = folder != null,
        enter = fadeIn(spring(dampingRatio = 0.85f, stiffness = 420f)) + scaleIn(
            initialScale = 0.72f,
            animationSpec = spring(dampingRatio = settings.animationFeel.damping, stiffness = settings.animationFeel.stiffness),
        ),
        exit = fadeOut() + scaleOut(targetScale = 0.78f),
    ) {
        if (folder != null) {
            var editableName by remember(folder.id, folder.name) { mutableStateOf(folder.name) }
            val apps = folder.appIds.mapNotNull { appMap[it] }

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
                        .widthIn(max = 360.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 18.dp),
                    ) {
                        BasicTextField(
                            value = editableName,
                            onValueChange = {
                                editableName = it
                                onRename(folder.id, it)
                            },
                            textStyle = MaterialTheme.typography.headlineLarge.copy(
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(glass.accent),
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Rename folder",
                            tint = Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.size(16.dp),
                        )
                    }

                    GlassSurface(
                        shape = RoundedCornerShape(32.dp),
                        alphaOverride = if (glass.isDark) 0.56f else 0.76f,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            verticalArrangement = Arrangement.spacedBy(20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                        ) {
                            items(apps, key = { it.id }) { app ->
                                AppIconItem(
                                    app = app,
                                    settings = settings,
                                    override = overrides[app.id],
                                    nativeIcon = getNativeIcon(app.id),
                                    badgeCount = resolveBadge(app),
                                    isEditMode = isEditMode,
                                    jiggleSeed = app.id.hashCode(),
                                    showLabel = true,
                                    iconSize = 56.dp,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongClickApp(app) },
                                    onRemove = if (isEditMode) ({ onRemoveApp(folder.id, app.id) }) else null,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
