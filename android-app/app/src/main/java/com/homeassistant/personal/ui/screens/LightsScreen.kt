package com.homeassistant.personal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.HueLight
import com.homeassistant.personal.ui.components.GlassCard
import com.homeassistant.personal.ui.components.lightIconVector
import com.homeassistant.personal.ui.theme.HaColors

@Composable
fun LightsScreen(
    lights: List<HueLight>,
    isTablet: Boolean,
    onToggleLight: (String) -> Unit,
    onSetBrightness: (String, Int) -> Unit,
    onApplyPreset: (String, Int, Int, Long, Triple<Int, Int, Int>?) -> Unit,
    onSetAllLights: (Boolean, String?) -> Unit
) {
    val rooms = remember(lights) { listOf("Toutes") + lights.map { it.room }.distinct() }
    var selectedRoom by remember { mutableStateOf("Toutes") }

    val filteredLights = remember(lights, selectedRoom) {
        if (selectedRoom == "Toutes") lights else lights.filter { it.room == selectedRoom }
    }
    val onCount = filteredLights.count { it.isOn }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Summary & Master Controls Card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text("Philips Hue", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = "$onCount sur ${filteredLights.size} lumières allumées",
                        fontSize = 13.sp,
                        color = HaColors.TextSecondary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSetAllLights(true, if (selectedRoom == "Toutes") null else selectedRoom) },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = HaColors.AmberPrimary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Lightbulb, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Tout allumer", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = { onSetAllLights(false, if (selectedRoom == "Toutes") null else selectedRoom) },
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Tout éteindre", fontSize = 12.sp, color = HaColors.TextPrimary, maxLines = 1, softWrap = false)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Room filter pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rooms.forEach { room ->
                    val isSelected = room == selectedRoom
                    val roomOnCount = if (room == "Toutes") lights.count { it.isOn } else lights.count { it.room == room && it.isOn }
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) HaColors.DarkButton else HaColors.CardSurfaceMuted)
                            .clickable { selectedRoom = room }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = room,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else HaColors.TextPrimary
                        )
                        if (roomOnCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(HaColors.AmberPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = roomOnCount.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Individual Philips Hue Control Cards (2 columns on tablet, 1 on phone)
        val cols = if (isTablet) 2 else 1
        filteredLights.chunked(cols).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowItems.forEach { light ->
                    DetailedHueLightCard(
                        light = light,
                        onToggle = { onToggleLight(light.entityId) },
                        onSetBrightness = { pct -> onSetBrightness(light.entityId, pct) },
                        onApplyPreset = { pct, kelvin, hex, rgb ->
                            onApplyPreset(light.entityId, pct, kelvin, hex, rgb)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(cols - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun DetailedHueLightCard(
    light: HueLight,
    onToggle: () -> Unit,
    onSetBrightness: (Int) -> Unit,
    onApplyPreset: (Int, Int, Long, Triple<Int, Int, Int>?) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = Color(light.accentColorHex)
    val shape = RoundedCornerShape(24.dp)

    val bgBrush = if (light.isOn) {
        Brush.linearGradient(
            listOf(accent.copy(alpha = 0.25f), HaColors.CardSurface, HaColors.CardSurface)
        )
    } else {
        Brush.linearGradient(listOf(HaColors.CardSurface, HaColors.CardSurface))
    }

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgBrush)
            .border(1.dp, if (light.isOn) accent.copy(alpha = 0.35f) else HaColors.CardBorder, shape)
            .padding(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (light.isOn) accent.copy(alpha = 0.25f) else HaColors.CardSurfaceMuted)
                            .clickable(onClick = onToggle),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = lightIconVector(light.iconType),
                            contentDescription = null,
                            tint = if (light.isOn) Color(0xFFB45309) else HaColors.TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(light.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                        Text(
                            text = if (light.isOn) "${light.room} • ${light.brightnessPct}% • ${light.colorTempKelvin}K" else "${light.room} • Éteinte",
                            fontSize = 12.sp,
                            color = HaColors.TextSecondary
                        )
                    }
                }

                Switch(
                    checked = light.isOn,
                    onCheckedChange = { onToggle() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = HaColors.AmberPrimary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = HaColors.SliderTrackOff
                    )
                )
            }

            // Brightness slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.BrightnessLow, null, tint = HaColors.TextSecondary, modifier = Modifier.size(18.dp))
                Slider(
                    value = if (light.isOn) light.brightnessPct.toFloat() else 0f,
                    onValueChange = { onSetBrightness(it.toInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = accent,
                        activeTrackColor = accent,
                        inactiveTrackColor = HaColors.SliderTrackOff
                    )
                )
                Icon(Icons.Rounded.BrightnessHigh, null, tint = HaColors.TextSecondary, modifier = Modifier.size(18.dp))
            }

            // Hue Scenes / Ambiances
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HueSceneChip("Détente", Color(0xFFF59E0B)) {
                    onApplyPreset(55, 2400, 0xFFF59E0B, null)
                }
                HueSceneChip("Lecture", Color(0xFFFB923C)) {
                    onApplyPreset(85, 3200, 0xFFFB923C, null)
                }
                HueSceneChip("Concentré", Color(0xFF38BDF8)) {
                    onApplyPreset(100, 4800, 0xFF38BDF8, null)
                }
                HueSceneChip("Cinéma", Color(0xFFA855F7)) {
                    onApplyPreset(35, 2600, 0xFFA855F7, Triple(168, 85, 247))
                }
                HueSceneChip("Nuit", Color(0xFFEA580C)) {
                    onApplyPreset(15, 2200, 0xFFEA580C, null)
                }
            }
        }
    }
}

@Composable
private fun HueSceneChip(label: String, dotColor: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(HaColors.CardSurfaceMuted)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = HaColors.TextPrimary)
    }
}
