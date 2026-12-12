package com.homeassistant.personal.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.Shutter
import com.homeassistant.personal.ui.components.GlassCard
import com.homeassistant.personal.ui.theme.HaColors

@Composable
fun ShuttersScreen(
    shutters: List<Shutter>,
    isTablet: Boolean,
    onOpenShutter: (String) -> Unit,
    onStopShutter: (String) -> Unit,
    onCloseShutter: (String) -> Unit,
    onSetPosition: (String, Int) -> Unit,
    onSetAllShutters: (Boolean, String?) -> Unit,
    onStopAllShutters: (String?) -> Unit
) {
    val rooms = remember(shutters) { listOf("Toutes") + shutters.map { it.room }.distinct() }
    var selectedRoom by remember { mutableStateOf("Toutes") }

    val filtered = remember(shutters, selectedRoom) {
        if (selectedRoom == "Toutes") shutters else shutters.filter { it.room == selectedRoom }
    }
    val openCount = filtered.count { it.positionPct > 5 }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Master control card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Volets roulants", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
                    Text(
                        text = "$openCount sur ${filtered.size} ouverts ou entrouverts",
                        fontSize = 13.sp,
                        color = HaColors.TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSetAllShutters(true, if (selectedRoom == "Toutes") null else selectedRoom) },
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HaColors.AmberPrimary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowUp, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tout ouvrir", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { onStopAllShutters(if (selectedRoom == "Toutes") null else selectedRoom) },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Stop, null, tint = HaColors.TextPrimary, modifier = Modifier.size(16.dp))
                }

                Button(
                    onClick = { onSetAllShutters(false, if (selectedRoom == "Toutes") null else selectedRoom) },
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HaColors.DarkButton,
                        contentColor = HaColors.DarkButtonContent
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tout fermer", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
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
                    val countInRoom = if (room == "Toutes") shutters.size else shutters.count { it.room == room }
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
                            color = if (isSelected) HaColors.DarkButtonContent else HaColors.TextPrimary
                        )
                        Text(
                            text = countInRoom.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) HaColors.DarkButtonContent.copy(alpha = 0.8f) else HaColors.TextSecondary
                        )
                    }
                }
            }
        }

        // Individual Shutter Cards
        val cols = if (isTablet) 2 else 1
        filtered.chunked(cols).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                rowItems.forEach { shutter ->
                    DetailedShutterCard(
                        shutter = shutter,
                        onOpen = { onOpenShutter(shutter.entityId) },
                        onStop = { onStopShutter(shutter.entityId) },
                        onClose = { onCloseShutter(shutter.entityId) },
                        onSetPosition = { pos -> onSetPosition(shutter.entityId, pos) },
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
private fun DetailedShutterCard(
    shutter: Shutter,
    onOpen: () -> Unit,
    onStop: () -> Unit,
    onClose: () -> Unit,
    onSetPosition: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val closedFraction = ((100 - shutter.positionPct) / 100f).coerceIn(0f, 1f)

    GlassCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Visual roller shutter window indicator
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 46.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(HaColors.SkySoft)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(fraction = closedFraction)
                            .background(HaColors.TextSecondary.copy(alpha = 0.72f))
                    )
                }

                Column {
                    Text(shutter.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                    Text(
                        text = "${shutter.room} • ${shutter.stateLabel}",
                        fontSize = 12.sp,
                        color = HaColors.TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (shutter.positionPct > 5) HaColors.SkySoft else HaColors.CardSurfaceMuted)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "${shutter.positionPct}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (shutter.positionPct > 5) HaColors.SkyPrimary else HaColors.TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Position slider (0 = fermé, 100 = ouvert)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Fermé", fontSize = 11.sp, color = HaColors.TextTertiary)
            Slider(
                value = shutter.positionPct.toFloat(),
                onValueChange = { onSetPosition(it.toInt()) },
                valueRange = 0f..100f,
                modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(
                    thumbColor = HaColors.SkyPrimary,
                    activeTrackColor = HaColors.SkyPrimary,
                    inactiveTrackColor = HaColors.SliderTrackOff
                )
            )
            Text("Ouvert", fontSize = 11.sp, color = HaColors.TextTertiary)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Up / Stop / Down controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ShutterActionButton(
                icon = Icons.Rounded.KeyboardArrowUp,
                label = "Ouvrir",
                highlighted = shutter.positionPct >= 98,
                onClick = onOpen,
                modifier = Modifier.weight(1f)
            )
            ShutterActionButton(
                icon = Icons.Rounded.Stop,
                label = "Stop",
                highlighted = false,
                onClick = onStop,
                modifier = Modifier.weight(0.8f)
            )
            ShutterActionButton(
                icon = Icons.Rounded.KeyboardArrowDown,
                label = "Fermer",
                highlighted = shutter.positionPct <= 2,
                onClick = onClose,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ShutterActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(if (highlighted) HaColors.DarkButton else HaColors.CardSurfaceMuted)
            .clickable(onClick = onClick)
            .padding(vertical = 9.dp, horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) HaColors.DarkButtonContent else HaColors.TextPrimary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (highlighted) HaColors.DarkButtonContent else HaColors.TextPrimary
        )
    }
}
