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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.MediaDeviceState
import com.homeassistant.personal.data.ShieldApp
import com.homeassistant.personal.ui.components.GlassCard
import com.homeassistant.personal.ui.theme.HaColors

@Composable
fun MediaScreen(
    media: MediaDeviceState,
    isTablet: Boolean,
    onToggleTvPower: () -> Unit,
    onToggleShieldPower: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onStepVolume: (Int) -> Unit,
    onToggleMute: () -> Unit,
    onLaunchApp: (ShieldApp) -> Unit,
    onSelectInput: (String) -> Unit,
    onRemoteCommand: (String, String) -> Unit
) {
    val devicesAndAppsCard: @Composable (Modifier) -> Unit = { mod ->
        Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // TV & NVIDIA Shield Power + Inputs
            GlassCard {
                Text("TV & NVIDIA Shield", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
                Text(
                    text = if (media.isTvOn) "En cours : ${media.currentApp} • ${media.selectedInput}" else "Système en veille",
                    fontSize = 12.sp,
                    color = HaColors.TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PowerToggleCard(
                        title = "Télévision",
                        subtitle = if (media.isTvOn) "Allumée" else "Éteinte",
                        isOn = media.isTvOn,
                        icon = Icons.Rounded.Tv,
                        onClick = onToggleTvPower,
                        modifier = Modifier.weight(1f)
                    )
                    PowerToggleCard(
                        title = "NVIDIA Shield",
                        subtitle = if (media.isShieldOn) media.currentApp else "Veille",
                        isOn = media.isShieldOn,
                        icon = Icons.Rounded.LiveTv,
                        onClick = onToggleShieldPower,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text("Source HDMI de la TV", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    media.availableInputs.forEach { input ->
                        val selected = input == media.selectedInput
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) HaColors.DarkButton else HaColors.CardSurfaceMuted)
                                .clickable { onSelectInput(input) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = input,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (selected) Color.White else HaColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // Shield Apps Launcher
            GlassCard {
                Text("Applications NVIDIA Shield", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                Spacer(modifier = Modifier.height(12.dp))
                media.apps.chunked(4).forEach { rowApps ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowApps.forEach { app ->
                            val isActive = media.isShieldOn && media.currentApp.equals(app.name, ignoreCase = true)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isActive) Color(app.accentHex).copy(alpha = 0.16f) else HaColors.CardSurfaceMuted)
                                    .clickable { onLaunchApp(app) }
                                    .padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(Color(app.accentHex))
                                )
                                Text(
                                    text = app.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = HaColors.TextPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val remoteCard: @Composable (Modifier) -> Unit = { mod ->
        GlassCard(modifier = mod) {
            Text("Télécommande NVIDIA Shield", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
            Text("Navigation D-Pad, lecture et volume TV", fontSize = 12.sp, color = HaColors.TextSecondary)

            Spacer(modifier = Modifier.height(16.dp))

            // D-Pad
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RemoteCircleButton(Icons.Rounded.KeyboardArrowUp, "Haut") {
                    onRemoteCommand("DPAD_UP", "Haut")
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RemoteCircleButton(Icons.Rounded.KeyboardArrowLeft, "Gauche") {
                        onRemoteCommand("DPAD_LEFT", "Gauche")
                    }
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(HaColors.DarkButton)
                            .clickable { onRemoteCommand("DPAD_CENTER", "OK") },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("OK", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    RemoteCircleButton(Icons.Rounded.KeyboardArrowRight, "Droite") {
                        onRemoteCommand("DPAD_RIGHT", "Droite")
                    }
                }

                RemoteCircleButton(Icons.Rounded.KeyboardArrowDown, "Bas") {
                    onRemoteCommand("DPAD_DOWN", "Bas")
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Navigation row (Back / Home / Menu)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                RemoteActionPill(Icons.Rounded.ArrowBack, "Retour") {
                    onRemoteCommand("BACK", "Retour")
                }
                RemoteActionPill(Icons.Rounded.Home, "Accueil") {
                    onRemoteCommand("HOME", "Accueil Shield")
                }
                RemoteActionPill(Icons.Rounded.Menu, "Menu") {
                    onRemoteCommand("MENU", "Menu")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Media Transport Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RemoteCircleButton(Icons.Rounded.FastRewind, "Reculer") {
                    onRemoteCommand("MEDIA_REWIND", "Retour rapide")
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(HaColors.AmberPrimary)
                        .clickable(onClick = onTogglePlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Lecture / Pause",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                RemoteCircleButton(Icons.Rounded.FastForward, "Avancer") {
                    onRemoteCommand("MEDIA_FAST_FORWARD", "Avance rapide")
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = HaColors.SliderTrackOff)
            Spacer(modifier = Modifier.height(12.dp))

            // Volume Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onToggleMute) {
                    Icon(
                        imageVector = if (media.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        contentDescription = "Muet",
                        tint = if (media.isMuted) HaColors.RosePrimary else HaColors.TextPrimary
                    )
                }
                IconButton(onClick = { onStepVolume(-5) }) {
                    Icon(Icons.Rounded.Remove, contentDescription = "Volume -", tint = HaColors.TextPrimary)
                }
                Slider(
                    value = media.volumePct.toFloat(),
                    onValueChange = { onVolumeChange(it.toInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = HaColors.DarkButton,
                        activeTrackColor = HaColors.DarkButton,
                        inactiveTrackColor = HaColors.SliderTrackOff
                    )
                )
                IconButton(onClick = { onStepVolume(5) }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Volume +", tint = HaColors.TextPrimary)
                }
                Text(
                    text = "${media.volumePct}%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HaColors.TextPrimary
                )
            }
        }
    }

    if (isTablet) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            devicesAndAppsCard(Modifier.weight(1f))
            remoteCard(Modifier.weight(1f))
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            devicesAndAppsCard(Modifier.fillMaxWidth())
            remoteCard(Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun PowerToggleCard(
    title: String,
    subtitle: String,
    isOn: Boolean,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (isOn) HaColors.AmberSoft.copy(alpha = 0.6f) else HaColors.CardSurfaceMuted)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(if (isOn) HaColors.AmberPrimary else HaColors.CardSurface),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = if (isOn) Color.White else HaColors.TextSecondary, modifier = Modifier.size(18.dp))
        }
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
            Text(subtitle, fontSize = 11.sp, color = HaColors.TextSecondary)
        }
    }
}

@Composable
private fun RemoteCircleButton(icon: ImageVector, contentDesc: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(CircleShape)
            .background(HaColors.CardSurfaceMuted)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDesc, tint = HaColors.TextPrimary, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun RemoteActionPill(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(HaColors.CardSurfaceMuted)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = HaColors.TextPrimary, modifier = Modifier.size(16.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = HaColors.TextPrimary)
    }
}
