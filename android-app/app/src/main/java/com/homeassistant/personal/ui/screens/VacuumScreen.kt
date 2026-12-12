package com.homeassistant.personal.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.VacuumState
import com.homeassistant.personal.data.VacuumStatus
import com.homeassistant.personal.ui.components.FloorplanMiniMap
import com.homeassistant.personal.ui.components.GlassCard
import com.homeassistant.personal.ui.theme.HaColors

@Composable
fun VacuumScreen(
    vacuum: VacuumState,
    isTablet: Boolean,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onReturnToBase: () -> Unit,
    onLocate: () -> Unit,
    onSetFanSpeed: (String) -> Unit,
    onSetWaterLevel: (String) -> Unit,
    onToggleRoom: (String) -> Unit
) {
    val isCleaning = vacuum.status == VacuumStatus.CLEANING
    val isPaused = vacuum.status == VacuumStatus.PAUSED

    val heroCard: @Composable (Modifier) -> Unit = { mod ->
        GlassCard(modifier = mod) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(vacuum.name, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(
                                    when (vacuum.status) {
                                        VacuumStatus.CLEANING -> HaColors.EmeraldPrimary
                                        VacuumStatus.PAUSED -> HaColors.AmberPrimary
                                        VacuumStatus.ERROR -> HaColors.RosePrimary
                                        else -> HaColors.TextTertiary
                                    }
                                )
                        )
                        Text(
                            text = vacuum.status.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HaColors.TextPrimary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HaColors.EmeraldSoft)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.BatteryChargingFull, null, tint = HaColors.EmeraldPrimary, modifier = Modifier.size(16.dp))
                    Text("${vacuum.batteryPct}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                VacuumStatBox("Surface", "${vacuum.cleanedAreaSqm} m²", Modifier.weight(1f))
                VacuumStatBox("Durée", "${vacuum.cleaningMinutes} min", Modifier.weight(1f))
                VacuumStatBox("Puissance", vacuum.fanSpeed, Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary cycle actions (Lancer / Interrompre / Arrêter / Base / Localiser)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = if (isCleaning) onPause else onStart,
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isCleaning) HaColors.AmberPrimary else HaColors.DarkButton,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(vertical = 13.dp)
                ) {
                    Icon(
                        imageVector = if (isCleaning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isCleaning -> "Mettre en pause"
                            isPaused -> "Reprendre"
                            else -> "Lancer un cycle"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (isCleaning || isPaused) {
                    Button(
                        onClick = onStop,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HaColors.RoseSoft,
                            contentColor = HaColors.RosePrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 13.dp)
                    ) {
                        Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Arrêter", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReturnToBase,
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    contentPadding = PaddingValues(vertical = 11.dp)
                ) {
                    Icon(Icons.Rounded.Home, null, tint = HaColors.TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retour à la base", fontSize = 12.sp, color = HaColors.TextPrimary)
                }
                OutlinedButton(
                    onClick = onLocate,
                    modifier = Modifier.weight(1f),
                    shape = CircleShape,
                    contentPadding = PaddingValues(vertical = 11.dp)
                ) {
                    Icon(Icons.Rounded.MyLocation, null, tint = HaColors.TextPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Localiser", fontSize = 12.sp, color = HaColors.TextPrimary)
                }
            }
        }
    }

    val mapAndModesCard: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            GlassCard {
                Text("Plan des pièces", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                Text(
                    text = "Touchez une ou plusieurs pièces pour un nettoyage ciblé",
                    fontSize = 12.sp,
                    color = HaColors.TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                FloorplanMiniMap(rooms = vacuum.rooms, onToggleRoom = onToggleRoom)
            }

            GlassCard {
                Text("Puissance d'aspiration", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                SelectablePillRow(
                    options = listOf("Silencieux", "Standard", "Turbo", "Max"),
                    selected = vacuum.fanSpeed,
                    onSelect = onSetFanSpeed
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Débit d'eau (serpillière)", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                SelectablePillRow(
                    options = listOf("Désactivé", "Faible", "Moyen", "Élevé"),
                    selected = vacuum.waterLevel,
                    onSelect = onSetWaterLevel
                )
            }
        }
    }

    if (isTablet) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            heroCard(Modifier.weight(1f))
            mapAndModesCard(Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            heroCard(Modifier.fillMaxWidth())
            mapAndModesCard(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun VacuumStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(HaColors.CardSurfaceMuted)
            .padding(vertical = 10.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
        Text(label, fontSize = 11.sp, color = HaColors.TextSecondary)
    }
}

@Composable
private fun SelectablePillRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(CircleShape)
                    .background(if (isSelected) HaColors.DarkButton else HaColors.CardSurfaceMuted)
                    .clickable { onSelect(option) }
                    .padding(vertical = 9.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isSelected) Color.White else HaColors.TextPrimary,
                    maxLines = 1
                )
            }
        }
    }
}
