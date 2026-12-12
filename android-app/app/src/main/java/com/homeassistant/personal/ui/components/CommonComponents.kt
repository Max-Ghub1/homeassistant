package com.homeassistant.personal.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.*
import com.homeassistant.personal.ui.theme.HaColors

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = Color(0x1A000000),
                spotColor = Color(0x14000000)
            )
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = HaColors.CardSurface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, HaColors.CardBorder)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun StatusPill(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null
) {
    Surface(
        modifier = Modifier
            .shadow(4.dp, CircleShape, ambientColor = Color(0x12000000), spotColor = Color(0x12000000))
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = HaColors.CardSurface.copy(alpha = 0.95f),
        border = BorderStroke(1.dp, HaColors.CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HaColors.TextPrimary,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = HaColors.TextSecondary,
                    maxLines = 1
                )
            }
            if (trailingIcon != null && onTrailingClick != null) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(HaColors.CardSurfaceMuted)
                        .clickable(onClick = onTrailingClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = HaColors.TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherConditionIcon(
    weatherCode: Int,
    modifier: Modifier = Modifier.size(22.dp)
) {
    val (icon, tint) = when (weatherCode) {
        0 -> Icons.Rounded.WbSunny to Color(0xFFF59E0B)
        1, 2 -> Icons.Rounded.WbCloudy to Color(0xFFF59E0B)
        3, 45, 48 -> Icons.Rounded.Cloud to Color(0xFF78716C)
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> Icons.Rounded.WaterDrop to Color(0xFF0EA5E9)
        71, 73, 75, 77 -> Icons.Rounded.AcUnit to Color(0xFF38BDF8)
        95, 96, 99 -> Icons.Rounded.Thunderstorm to Color(0xFF6366F1)
        else -> Icons.Rounded.WbCloudy to Color(0xFFF59E0B)
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = modifier
    )
}

@Composable
fun TemperatureRangeBar(
    minTemp: Int,
    maxTemp: Int,
    weekMin: Int,
    weekMax: Int,
    modifier: Modifier = Modifier
) {
    val span = (weekMax - weekMin).coerceAtLeast(1).toFloat()
    val startFraction = ((minTemp - weekMin) / span).coerceIn(0f, 0.85f)
    val endFraction = ((maxTemp - weekMin) / span).coerceIn(startFraction + 0.15f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .height(6.dp)
            .clip(CircleShape)
            .background(HaColors.SliderTrackOff)
    ) {
        val totalWidth = maxWidth
        val offsetX = totalWidth * startFraction
        val barWidth = (totalWidth * (endFraction - startFraction)).coerceAtLeast(14.dp)

        Box(
            modifier = Modifier
                .offset(x = offsetX)
                .width(barWidth)
                .fillMaxHeight()
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF38BDF8),
                            Color(0xFF34D399),
                            Color(0xFFF59E0B)
                        )
                    )
                )
        )
    }
}

fun lightIconVector(type: LightIconType): ImageVector = when (type) {
    LightIconType.FLOOR_LAMP -> Icons.Rounded.Light
    LightIconType.TABLE_LAMP -> Icons.Rounded.Lightbulb
    LightIconType.CEILING -> Icons.Rounded.WbIncandescent
    LightIconType.STRIP -> Icons.Rounded.Flare
    LightIconType.SPOT -> Icons.Rounded.Highlight
    LightIconType.BEDROOM -> Icons.Rounded.Nightlight
}

@Composable
fun HueLightTile(
    light: HueLight,
    onToggle: () -> Unit,
    onOpenDetails: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    val accent = Color(light.accentColorHex)

    val backgroundBrush = if (light.isOn) {
        Brush.linearGradient(
            colors = listOf(
                accent.copy(alpha = 0.34f),
                accent.copy(alpha = 0.12f),
                HaColors.CardSurface
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(HaColors.CardSurface, HaColors.CardSurface)
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (light.isOn) 8.dp else 4.dp,
                shape = shape,
                ambientColor = if (light.isOn) accent.copy(alpha = 0.25f) else Color(0x14000000),
                spotColor = if (light.isOn) accent.copy(alpha = 0.2f) else Color(0x12000000)
            )
            .clip(shape)
            .background(backgroundBrush)
            .border(1.dp, if (light.isOn) accent.copy(alpha = 0.35f) else HaColors.CardBorder, shape)
            .clickable(onClick = onToggle)
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (light.isOn) accent.copy(alpha = 0.22f) else HaColors.CardSurfaceMuted
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = lightIconVector(light.iconType),
                        contentDescription = null,
                        tint = if (light.isOn) Color(0xFFB45309) else HaColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (light.isOn) "${light.brightnessPct}%" else "Off",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (light.isOn) HaColors.TextPrimary else HaColors.TextTertiary
                    )
                    if (onOpenDetails != null) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Réglages",
                            tint = HaColors.TextTertiary,
                            modifier = Modifier
                                .size(18.dp)
                                .clickable(onClick = onOpenDetails)
                        )
                    }
                }
            }

            Column {
                Text(
                    text = light.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HaColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = light.room,
                    fontSize = 11.sp,
                    color = HaColors.TextSecondary,
                    maxLines = 1
                )
            }

            // Brightness bar visual matching reference screenshot
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(HaColors.SliderTrackOff)
            ) {
                if (light.isOn) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = (light.brightnessPct / 100f).coerceIn(0.08f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(accent.copy(alpha = 0.85f), accent)
                                )
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun FloorplanMiniMap(
    rooms: List<VacuumRoom>,
    onToggleRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val roomChunks = rooms.chunked(3)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(HaColors.CardSurfaceMuted)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        roomChunks.forEach { rowRooms ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowRooms.forEach { room ->
                    val baseColor = Color(room.colorHex)
                    val borderColor = if (room.isSelected) HaColors.DarkButton else Color.Transparent
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (room.isSelected) baseColor else baseColor.copy(alpha = 0.55f))
                            .border(if (room.isSelected) 2.dp else 0.dp, borderColor, RoundedCornerShape(10.dp))
                            .clickable { onToggleRoom(room.id) }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = room.name,
                                fontSize = 11.sp,
                                fontWeight = if (room.isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = HaColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (room.isSelected) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(HaColors.DarkButton)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingBottomNavBar(
    selectedTab: HomeTab,
    activeLightsCount: Int,
    isVacuumRunning: Boolean,
    onSelectTab: (HomeTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .shadow(14.dp, CircleShape, ambientColor = Color(0x24000000), spotColor = Color(0x24000000)),
        shape = CircleShape,
        color = HaColors.CardSurface.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, HaColors.CardBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HomeTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val bg by animateColorAsState(
                    targetValue = if (selected) HaColors.DarkButton else Color.Transparent,
                    label = "tabBg"
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) HaColors.DarkButtonContent else HaColors.TextSecondary,
                    label = "tabFg"
                )
                val icon = when (tab) {
                    HomeTab.OVERVIEW -> Icons.Rounded.Home
                    HomeTab.LIGHTS -> Icons.Rounded.Lightbulb
                    HomeTab.SHUTTERS -> Icons.Rounded.Blinds
                    HomeTab.VACUUM -> Icons.Rounded.CleaningServices
                    HomeTab.WEATHER -> Icons.Rounded.WbSunny
                    HomeTab.MEDIA -> Icons.Rounded.Tv
                }

                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bg)
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = if (selected) 12.dp else 9.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    if (selected) {
                        Text(
                            text = tab.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                    if (tab == HomeTab.LIGHTS && activeLightsCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(17.dp)
                                .clip(CircleShape)
                                .background(if (selected && HaColors.isDark) Color(0xFF12141A) else HaColors.AmberPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeLightsCount.toString(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    } else if (tab == HomeTab.VACUUM && isVacuumRunning) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(HaColors.EmeraldPrimary)
                        )
                    }
                }
            }
        }
    }
}
