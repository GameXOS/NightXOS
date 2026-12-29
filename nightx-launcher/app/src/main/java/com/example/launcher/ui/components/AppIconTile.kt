package com.example.launcher.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CompassCalibration
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.launcher.model.AccentPreset
import com.example.launcher.model.BadgeColorPreset
import com.example.launcher.model.BadgeStyle
import com.example.launcher.model.CustomAppOverride
import com.example.launcher.model.IconShape
import com.example.launcher.model.IconStyle
import com.example.launcher.model.LauncherApp
import com.example.launcher.model.LauncherSettings
import com.example.ui.theme.LocalNightXOSGlass
import java.util.Calendar
import java.util.Locale

val availableGlyphKeys = listOf(
    "phone", "messages", "safari", "music", "camera", "photos",
    "mail", "calendar", "clock", "weather", "notes", "calculator",
    "maps", "files", "settings", "studio", "store", "focus",
    "terminal", "podcasts", "video", "books", "health", "wallet", "apps",
)

fun glyphVectorFor(key: String): ImageVector = when (key) {
    "phone" -> Icons.Rounded.Call
    "messages" -> Icons.Rounded.ChatBubble
    "safari" -> Icons.Rounded.Public
    "music" -> Icons.Rounded.MusicNote
    "camera" -> Icons.Rounded.CameraAlt
    "photos" -> Icons.Rounded.PhotoLibrary
    "mail" -> Icons.Rounded.Mail
    "calendar" -> Icons.Rounded.CalendarMonth
    "clock" -> Icons.Rounded.Schedule
    "weather" -> Icons.Rounded.Cloud
    "notes" -> Icons.Rounded.Description
    "calculator" -> Icons.Rounded.Calculate
    "maps" -> Icons.Rounded.Map
    "files" -> Icons.Rounded.Folder
    "settings" -> Icons.Rounded.Settings
    "studio" -> Icons.Rounded.AutoAwesome
    "store" -> Icons.Rounded.ShoppingBag
    "focus" -> Icons.Rounded.NightlightRound
    "terminal" -> Icons.Rounded.Terminal
    "podcasts" -> Icons.Rounded.Podcasts
    "video" -> Icons.Rounded.PlayCircle
    "books" -> Icons.Rounded.MenuBook
    "health" -> Icons.Rounded.Favorite
    "wallet" -> Icons.Rounded.CreditCard
    "contacts" -> Icons.Rounded.Contacts
    "compass" -> Icons.Rounded.CompassCalibration
    else -> Icons.Rounded.Apps
}

fun resolveAccentColor(accentId: String): Color {
    val hex = AccentPreset.entries.firstOrNull { it.id == accentId }?.hex ?: AccentPreset.CYAN.hex
    return Color(hex)
}

fun resolveBadgeColor(badgeColorId: String, accentColor: Color): Color {
    val preset = BadgeColorPreset.entries.firstOrNull { it.id == badgeColorId } ?: BadgeColorPreset.IOS_RED
    return if (preset == BadgeColorPreset.ACCENT) accentColor else Color(preset.hex)
}

@Composable
fun rememberJiggleAngle(enabled: Boolean, seed: Int): Float {
    if (!enabled) return 0f
    val infinite = rememberInfiniteTransition(label = "jiggle_$seed")
    val duration = 145 + (seed % 5) * 14
    val angle by infinite.animateFloat(
        initialValue = if (seed % 2 == 0) -2.4f else 2.2f,
        targetValue = if (seed % 2 == 0) 2.2f else -2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = duration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "jiggle_rot_$seed",
    )
    return angle
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconItem(
    app: LauncherApp,
    settings: LauncherSettings,
    override: CustomAppOverride?,
    nativeIcon: Drawable?,
    badgeCount: Int,
    isEditMode: Boolean,
    jiggleSeed: Int,
    showLabel: Boolean,
    iconSize: Dp = 58.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val glass = LocalNightXOSGlass.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f),
        label = "icon_press_scale",
    )
    val jiggle = rememberJiggleAngle(isEditMode && !settings.reduceMotion, jiggleSeed)
    val displayLabel = override?.customLabel?.takeIf { it.isNotBlank() } ?: app.label
    val scaledSize = iconSize * settings.iconScale.coerceIn(0.84f, 1.16f)

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                rotationZ = jiggle
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { contentDescription = displayLabel },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        Box(contentAlignment = Alignment.Center) {
            AppIconGlyphTile(
                app = app,
                style = settings.iconStyle,
                shape = settings.iconShape,
                override = override,
                nativeIcon = nativeIcon,
                accentColor = glass.accent,
                size = scaledSize,
                hasGlowRingBadge = badgeCount > 0 && settings.showBadges && settings.badgeStyle == BadgeStyle.GLOW_RING,
                badgeColor = resolveBadgeColor(settings.badgeColorId, glass.accent),
            )

            // Notification badge
            if (badgeCount > 0 && settings.showBadges && !isEditMode && settings.badgeStyle != BadgeStyle.GLOW_RING) {
                NotificationBadgePill(
                    count = badgeCount,
                    style = settings.badgeStyle,
                    color = resolveBadgeColor(settings.badgeColorId, glass.accent),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-5).dp),
                )
            }

            // Edit Mode remove button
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
                        .combinedClickable(onClick = onRemove),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = "Remove $displayLabel",
                        tint = Color(0xFF111827),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        if (showLabel && settings.showLabels) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = displayLabel,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = if (glass.isDark) {
                        androidx.compose.ui.graphics.Shadow(
                            color = Color(0xB3000000),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 4f,
                        )
                    } else null,
                ),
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
fun AppIconGlyphTile(
    app: LauncherApp,
    style: IconStyle,
    shape: IconShape,
    override: CustomAppOverride?,
    nativeIcon: Drawable?,
    accentColor: Color,
    size: Dp,
    hasGlowRingBadge: Boolean = false,
    badgeColor: Color = Color(0xFFFF3B30),
    modifier: Modifier = Modifier,
) {
    val cornerRadius = size * shape.cornerFraction
    val tileShape = RoundedCornerShape(cornerRadius)
    val glyphKey = override?.customGlyphKey ?: app.glyphKey
    val startColor = override?.customTintHex?.let { Color(it) } ?: Color(app.tileStartHex)
    val endColor = override?.customTintHex?.let { Color(it).copy(alpha = 0.72f) } ?: Color(app.tileEndHex)

    val nativeBitmap = remember(nativeIcon, size) {
        if (nativeIcon != null && style == IconStyle.ORIGINAL) {
            try {
                nativeIcon.toBitmap(width = 160, height = 160).asImageBitmap()
            } catch (_: Exception) {
                null
            }
        } else null
    }

    val borderColor = when {
        hasGlowRingBadge -> badgeColor
        style == IconStyle.NIGHT_DARK -> startColor.copy(alpha = 0.45f)
        style == IconStyle.TINTED -> accentColor.copy(alpha = 0.50f)
        style == IconStyle.MINIMAL -> Color.White.copy(alpha = 0.35f)
        else -> Color.White.copy(alpha = 0.22f)
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (size >= 40.dp) 6.dp else 0.dp,
                shape = tileShape,
                ambientColor = if (hasGlowRingBadge) badgeColor else Color.Black.copy(alpha = 0.4f),
                spotColor = if (hasGlowRingBadge) badgeColor else Color.Black.copy(alpha = 0.45f),
            )
            .clip(tileShape)
            .then(
                when {
                    nativeBitmap != null -> Modifier.background(Color.White)
                    style == IconStyle.CLASSIC -> Modifier.background(
                        Brush.linearGradient(listOf(startColor, endColor))
                    )
                    style == IconStyle.NIGHT_DARK -> Modifier.background(
                        Brush.verticalGradient(listOf(Color(0xFF1F2433), Color(0xFF0B0E17)))
                    )
                    style == IconStyle.TINTED -> Modifier.background(
                        Brush.verticalGradient(
                            listOf(
                                accentColor.copy(alpha = 0.28f),
                                Color(0xFF0E1322).copy(alpha = 0.86f),
                            )
                        )
                    )
                    style == IconStyle.MINIMAL -> Modifier.background(Color(0x3DFFFFFF))
                    else -> Modifier.background(Brush.linearGradient(listOf(startColor, endColor)))
                }
            )
            .border(
                width = if (hasGlowRingBadge) 2.2.dp else 0.75.dp,
                color = borderColor,
                shape = tileShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (nativeBitmap != null) {
            Image(
                bitmap = nativeBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else if (glyphKey == "calendar" && style == IconStyle.CLASSIC && override?.customTintHex == null) {
            val cal = remember { Calendar.getInstance() }
            val dayName = remember {
                cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault())?.uppercase() ?: "FRI"
            }
            val dayNum = remember { cal.get(Calendar.DAY_OF_MONTH).toString() }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = dayName,
                    fontSize = (size.value * 0.16f).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFF3B30),
                    letterSpacing = 0.4.sp,
                    lineHeight = (size.value * 0.18f).sp,
                )
                Text(
                    text = dayNum,
                    fontSize = (size.value * 0.42f).sp,
                    fontWeight = FontWeight.Light,
                    color = Color(0xFF0F172A),
                    lineHeight = (size.value * 0.44f).sp,
                )
            }
        } else if (glyphKey == "clock" && style == IconStyle.CLASSIC && size >= 40.dp) {
            MiniAnalogClockFace(modifier = Modifier.fillMaxSize().padding(size * 0.12f))
        } else {
            val tint = when (style) {
                IconStyle.CLASSIC -> if (app.tileStartHex == 0xFFFDE047L) Color(0xFF1E293B) else Color.White
                IconStyle.NIGHT_DARK -> startColor
                IconStyle.TINTED -> accentColor
                IconStyle.MINIMAL -> Color.White
                IconStyle.ORIGINAL -> Color.White
            }
            Icon(
                imageVector = glyphVectorFor(glyphKey),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.52f),
            )
        }

        // Subtle iOS glass top sheen
        if (style == IconStyle.CLASSIC || style == IconStyle.NIGHT_DARK) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.White.copy(alpha = if (style == IconStyle.CLASSIC) 0.18f else 0.08f),
                            0.45f to Color.Transparent,
                        )
                    )
            )
        }
    }
}

@Composable
private fun MiniAnalogClockFace(modifier: Modifier = Modifier) {
    val cal = remember { Calendar.getInstance() }
    val hour = cal.get(Calendar.HOUR)
    val minute = cal.get(Calendar.MINUTE)
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = center
        drawCircle(color = Color.White, radius = r)
        for (i in 0 until 12) {
            val angle = Math.toRadians((i * 30 - 90).toDouble())
            val startR = r * 0.78f
            val endR = r * 0.90f
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(c.x + (kotlin.math.cos(angle) * startR).toFloat(), c.y + (kotlin.math.sin(angle) * startR).toFloat()),
                end = Offset(c.x + (kotlin.math.cos(angle) * endR).toFloat(), c.y + (kotlin.math.sin(angle) * endR).toFloat()),
                strokeWidth = if (i % 3 == 0) 2.5f else 1.4f,
            )
        }
        val hAngle = Math.toRadians(((hour + minute / 60f) * 30 - 90).toDouble())
        drawLine(
            color = Color(0xFF0F172A),
            start = c,
            end = Offset(c.x + (kotlin.math.cos(hAngle) * r * 0.48f).toFloat(), c.y + (kotlin.math.sin(hAngle) * r * 0.48f).toFloat()),
            strokeWidth = 3.2f,
        )
        val mAngle = Math.toRadians((minute * 6 - 90).toDouble())
        drawLine(
            color = Color(0xFF0F172A),
            start = c,
            end = Offset(c.x + (kotlin.math.cos(mAngle) * r * 0.72f).toFloat(), c.y + (kotlin.math.sin(mAngle) * r * 0.72f).toFloat()),
            strokeWidth = 2.2f,
        )
        drawCircle(color = Color(0xFFF59E0B), radius = 3.2f, center = c)
    }
}

@Composable
fun NotificationBadgePill(
    count: Int,
    style: BadgeStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    when (style) {
        BadgeStyle.MINIMAL_DOT -> {
            Box(
                modifier = modifier
                    .size(11.dp)
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(color)
                    .border(1.2.dp, Color.White.copy(alpha = 0.7f), CircleShape)
            )
        }
        BadgeStyle.SQUARE_TAG -> {
            Box(
                modifier = modifier
                    .shadow(3.dp, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(color)
                    .padding(horizontal = 5.5.dp, vertical = 1.5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (count > 99) "99+" else count.toString(),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 11.sp,
                )
            }
        }
        else -> {
            Box(
                modifier = modifier
                    .shadow(3.dp, CircleShape)
                    .clip(CircleShape)
                    .background(color)
                    .padding(horizontal = if (count >= 10) 6.dp else 6.5.dp, vertical = 1.5.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (count > 99) "99+" else count.toString(),
                    color = Color.White,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 12.sp,
                )
            }
        }
    }
}
