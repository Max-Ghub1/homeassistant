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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.*
import com.homeassistant.personal.ui.components.*
import com.homeassistant.personal.ui.theme.HaColors
import com.homeassistant.personal.viewmodel.HomeUiState

@Composable
fun OverviewScreen(
    state: HomeUiState,
    isTablet: Boolean,
    onSelectTab: (HomeTab) -> Unit,
    onTriggerScene: (QuickScene) -> Unit,
    onToggleLight: (String) -> Unit,
    onTurnOffAllLights: () -> Unit,
    onSetAllShutters: (Boolean) -> Unit,
    onStartVacuum: () -> Unit,
    onPauseVacuum: () -> Unit,
    onReturnVacuum: () -> Unit,
    onToggleVacuumRoom: (String) -> Unit,
    onToggleTvPower: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onLaunchApp: (ShieldApp) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. QUICK SCENES & ROUTINES (1-tap)
        if (state.scenes.isNotEmpty()) {
            OverviewScenesRow(
                scenes = state.scenes,
                onTriggerScene = onTriggerScene
            )
        }

        // 1. WEATHER 5-DAY CARD (inspired by top card of reference screenshot)
        OverviewWeatherCard(
            weather = state.weather,
            isTablet = isTablet,
            onClick = { onSelectTab(HomeTab.WEATHER) }
        )

        // 2. PHILIPS HUE LIGHTS SECTION (shows which lights are ON right on the home screen)
        OverviewLightsSection(
            lights = state.lights,
            isTablet = isTablet,
            onToggleLight = onToggleLight,
            onTurnOffAll = onTurnOffAllLights,
            onOpenLightsTab = { onSelectTab(HomeTab.LIGHTS) }
        )

        // 3. VOLETS ROULANTS CARD (Cuisine, Salon, Chambre)
        OverviewShuttersCard(
            shutters = state.shutters,
            onOpenShuttersTab = { onSelectTab(HomeTab.SHUTTERS) },
            onSetAllShutters = onSetAllShutters
        )

        // 4. CAPTEURS INTÉRIEURS & ÉNERGIE
        OverviewSensorsEnergyCard(
            sensors = state.roomSensors,
            energy = state.energy
        )

        // 3. TV & NVIDIA SHIELD + ROBOT VACUUM (side-by-side on tablet, stacked on phone)
        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OverviewMediaCard(
                    media = state.media,
                    onOpenMediaTab = { onSelectTab(HomeTab.MEDIA) },
                    onToggleTvPower = onToggleTvPower,
                    onTogglePlayPause = onTogglePlayPause,
                    onVolumeChange = onVolumeChange,
                    onLaunchApp = onLaunchApp,
                    modifier = Modifier.weight(1f)
                )
                OverviewVacuumCard(
                    vacuum = state.vacuum,
                    onOpenVacuumTab = { onSelectTab(HomeTab.VACUUM) },
                    onStart = onStartVacuum,
                    onPause = onPauseVacuum,
                    onReturn = onReturnVacuum,
                    onToggleRoom = onToggleVacuumRoom,
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            OverviewMediaCard(
                media = state.media,
                onOpenMediaTab = { onSelectTab(HomeTab.MEDIA) },
                onToggleTvPower = onToggleTvPower,
                onTogglePlayPause = onTogglePlayPause,
                onVolumeChange = onVolumeChange,
                onLaunchApp = onLaunchApp,
                modifier = Modifier.fillMaxWidth()
            )
            OverviewVacuumCard(
                vacuum = state.vacuum,
                onOpenVacuumTab = { onSelectTab(HomeTab.VACUUM) },
                onStart = onStartVacuum,
                onPause = onPauseVacuum,
                onReturn = onReturnVacuum,
                onToggleRoom = onToggleVacuumRoom,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun OverviewWeatherCard(
    weather: WeatherData,
    isTablet: Boolean,
    onClick: () -> Unit
) {
    GlassCard(onClick = onClick) {
        val weekMin = weather.daily5Days.minOfOrNull { it.minTempC } ?: 0
        val weekMax = weather.daily5Days.maxOfOrNull { it.maxTempC } ?: 20

        if (isTablet) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.05f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    WeatherCurrentHeader(weather)
                    WeatherHourlyRow(weather.hourly)
                }
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(148.dp)
                        .background(HaColors.SliderTrackOff)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Weather5DayCompactList(weather.daily5Days, weekMin, weekMax)
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                WeatherCurrentHeader(weather)
                WeatherHourlyRow(weather.hourly)
                HorizontalDivider(color = HaColors.SliderTrackOff)
                Weather5DayCompactList(weather.daily5Days, weekMin, weekMax)
            }
        }
    }
}

@Composable
private fun WeatherCurrentHeader(weather: WeatherData) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WeatherConditionIcon(weather.weatherCode, modifier = Modifier.size(44.dp))
            Column {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${weather.currentTempC}°",
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Light,
                        color = HaColors.TextPrimary
                    )
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
                        Text(
                            text = weather.conditionLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = HaColors.TextPrimary
                        )
                        Text(
                            text = "Max ${weather.highTempC}°  Min ${weather.lowTempC}°",
                            fontSize = 11.sp,
                            color = HaColors.TextSecondary
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .clip(CircleShape)
                .background(HaColors.CardSurfaceMuted)
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = HaColors.AmberPrimary,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = weather.locationName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = HaColors.TextPrimary,
                maxLines = 1
            )
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WeatherMetricChip(Icons.Rounded.Air, "${weather.windKmh} km/h")
        WeatherMetricChip(Icons.Rounded.WaterDrop, "${weather.humidityPct}%")
        WeatherMetricChip(Icons.Rounded.WbSunny, "UV ${weather.uvIndex}")
    }
}

@Composable
private fun WeatherMetricChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = HaColors.TextSecondary, modifier = Modifier.size(14.dp))
        Text(text, fontSize = 11.sp, color = HaColors.TextSecondary, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun WeatherHourlyRow(hourly: List<HourlyForecast>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        hourly.forEach { slot ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(slot.hourLabel, fontSize = 11.sp, color = HaColors.TextSecondary)
                WeatherConditionIcon(slot.weatherCode, modifier = Modifier.size(18.dp))
                Text("${slot.tempC}°", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
            }
        }
    }
}

@Composable
private fun Weather5DayCompactList(
    days: List<DailyForecast>,
    weekMin: Int,
    weekMax: Int
) {
    days.forEach { day ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = day.dayLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = HaColors.TextPrimary,
                modifier = Modifier.width(38.dp)
            )
            WeatherConditionIcon(day.weatherCode, modifier = Modifier.size(18.dp))
            Text(
                text = "${day.minTempC}°",
                fontSize = 12.sp,
                color = HaColors.TextSecondary,
                modifier = Modifier.width(26.dp)
            )
            TemperatureRangeBar(
                minTemp = day.minTempC,
                maxTemp = day.maxTempC,
                weekMin = weekMin,
                weekMax = weekMax,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${day.maxTempC}°",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = HaColors.TextPrimary,
                modifier = Modifier.width(28.dp)
            )
        }
    }
}

@Composable
private fun OverviewLightsSection(
    lights: List<HueLight>,
    isTablet: Boolean,
    onToggleLight: (String) -> Unit,
    onTurnOffAll: () -> Unit,
    onOpenLightsTab: () -> Unit
) {
    val activeLights = lights.filter { it.isOn }
    val sortedLights = lights.sortedByDescending { it.isOn }
    val columns = if (isTablet) 4 else 2

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenLightsTab)
            ) {
                Text(
                    text = "Éclairage",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HaColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (activeLights.isNotEmpty()) HaColors.AmberSoft else HaColors.CardSurfaceMuted)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${activeLights.size} allumée${if (activeLights.size > 1) "s" else ""}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (activeLights.isNotEmpty()) Color(0xFFB45309) else HaColors.TextSecondary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (activeLights.isNotEmpty()) {
                    Text(
                        text = "Tout éteindre",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = HaColors.TextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(HaColors.CardSurface)
                            .clickable(onClick = onTurnOffAll)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenLightsTab)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    Text("Réglages", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HaColors.AmberPrimary, maxLines = 1, softWrap = false)
                    Icon(Icons.Rounded.ChevronRight, null, tint = HaColors.AmberPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Quick summary pill of currently ON lights
        if (activeLights.isNotEmpty()) {
            Text(
                text = "Allumées : ${activeLights.joinToString(" • ") { "${it.name} (${it.brightnessPct}%)" }}",
                fontSize = 12.sp,
                color = HaColors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        } else {
            Text(
                text = "Toutes les lumières Philips Hue sont éteintes.",
                fontSize = 12.sp,
                color = HaColors.TextSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Responsive grid of lights (first 4 on phone or all 8 on tablet, clickable to toggle)
        val displayedLights = if (isTablet) sortedLights.take(8) else sortedLights.take(4)
        displayedLights.chunked(columns).forEach { rowLights ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowLights.forEach { light ->
                    HueLightTile(
                        light = light,
                        onToggle = { onToggleLight(light.entityId) },
                        onOpenDetails = onOpenLightsTab,
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowLights.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun OverviewMediaCard(
    media: MediaDeviceState,
    onOpenMediaTab: () -> Unit,
    onToggleTvPower: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onVolumeChange: (Int) -> Unit,
    onLaunchApp: (ShieldApp) -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, onClick = onOpenMediaTab) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("TV & NVIDIA Shield", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                Text(
                    text = if (media.isTvOn) "Allumée • ${media.currentApp}" else "En veille",
                    fontSize = 12.sp,
                    color = HaColors.TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (media.isTvOn) HaColors.AmberPrimary else HaColors.CardSurfaceMuted)
                    .clickable(onClick = onToggleTvPower),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PowerSettingsNew,
                    contentDescription = "Alimentation TV",
                    tint = if (media.isTvOn) Color.White else HaColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Screen preview card (inspired by TV card in screenshot)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (media.isTvOn) {
                        Brush.linearGradient(listOf(Color(0xFF1F2430), Color(0xFF3B2D54)))
                    } else {
                        Brush.linearGradient(listOf(Color(0xFFD6D3CD), Color(0xFFE7E2D9)))
                    }
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = if (media.isShieldOn) "SHIELD • ${media.currentApp}" else "SHIELD EN VEILLE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (media.isTvOn) Color.White else HaColors.TextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.SettingsRemote,
                        contentDescription = null,
                        tint = if (media.isTvOn) Color.White.copy(alpha = 0.8f) else HaColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (media.isTvOn) media.mediaTitle else "Écran éteint",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (media.isTvOn) Color.White else HaColors.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = media.selectedInput,
                            fontSize = 11.sp,
                            color = if (media.isTvOn) Color.White.copy(alpha = 0.7f) else HaColors.TextTertiary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (media.isTvOn) 0.22f else 0.5f))
                            .clickable(onClick = onTogglePlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Lecture/Pause",
                            tint = if (media.isTvOn) Color.White else HaColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Volume slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (media.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                contentDescription = null,
                tint = HaColors.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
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
            Text("${media.volumePct}%", fontSize = 11.sp, fontWeight = FontWeight.Medium, color = HaColors.TextSecondary)
        }

        // Quick launch apps pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            media.apps.take(5).forEach { app ->
                val isCurrent = media.isShieldOn && media.currentApp.equals(app.name, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isCurrent) HaColors.AmberPrimary else HaColors.CardSurfaceMuted)
                        .clickable { onLaunchApp(app) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = app.name,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCurrent) Color.White else HaColors.TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewVacuumCard(
    vacuum: VacuumState,
    onOpenVacuumTab: () -> Unit,
    onStart: () -> Unit,
    onPause: () -> Unit,
    onReturn: () -> Unit,
    onToggleRoom: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isRunning = vacuum.status == VacuumStatus.CLEANING

    GlassCard(modifier = modifier, onClick = onOpenVacuumTab) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(vacuum.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                Text(
                    text = vacuum.status.label,
                    fontSize = 12.sp,
                    color = if (isRunning) HaColors.EmeraldPrimary else HaColors.TextSecondary,
                    fontWeight = if (isRunning) FontWeight.SemiBold else FontWeight.Normal
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(HaColors.EmeraldSoft)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(Icons.Rounded.BatteryChargingFull, null, tint = HaColors.EmeraldPrimary, modifier = Modifier.size(14.dp))
                Text("${vacuum.batteryPct}%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = HaColors.TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        FloorplanMiniMap(
            rooms = vacuum.rooms,
            onToggleRoom = onToggleRoom
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = if (isRunning) onPause else onStart,
                modifier = Modifier.weight(1.3f),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) HaColors.AmberPrimary else HaColors.DarkButton,
                    contentColor = if (isRunning) Color.White else HaColors.DarkButtonContent
                ),
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRunning) "Interrompre" else "Nettoyer",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            OutlinedButton(
                onClick = onReturn,
                modifier = Modifier.weight(1f),
                shape = CircleShape,
                contentPadding = PaddingValues(vertical = 10.dp)
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null, tint = HaColors.TextPrimary, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Base", fontSize = 13.sp, color = HaColors.TextPrimary)
            }
        }
    }
}

@Composable
private fun OverviewShuttersCard(
    shutters: List<Shutter>,
    onOpenShuttersTab: () -> Unit,
    onSetAllShutters: (Boolean) -> Unit
) {
    val openCount = shutters.count { it.positionPct > 5 }
    val groupedByRoom = shutters.groupBy { it.room }

    GlassCard(onClick = onOpenShuttersTab) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Volets roulants",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = HaColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HaColors.SkySoft)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$openCount/${shutters.size} ouverts",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = HaColors.SkyPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HaColors.CardSurfaceMuted)
                        .clickable { onSetAllShutters(true) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("Ouvrir", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary, maxLines = 1, softWrap = false)
                }
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(HaColors.CardSurfaceMuted)
                        .clickable { onSetAllShutters(false) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("Fermer", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary, maxLines = 1, softWrap = false)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = HaColors.AmberPrimary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            groupedByRoom.forEach { (roomName, roomShutters) ->
                val avgPct = roomShutters.map { it.positionPct }.average().toInt()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(HaColors.CardSurfaceMuted)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(roomName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                        Text("${roomShutters.size}", fontSize = 10.sp, color = HaColors.TextSecondary)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(HaColors.SliderTrackOff)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (avgPct / 100f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(HaColors.SkyPrimary)
                        )
                    }
                    Text(
                        text = "$avgPct% ouvert",
                        fontSize = 10.sp,
                        color = HaColors.TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewScenesRow(
    scenes: List<QuickScene>,
    onTriggerScene: (QuickScene) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Scènes & Routines rapides",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = HaColors.TextPrimary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            scenes.forEach { scene ->
                val accent = Color(scene.accentHex)
                val icon = when (scene.iconType) {
                    SceneIconType.CINEMA -> Icons.Rounded.Movie
                    SceneIconType.GOODNIGHT -> Icons.Rounded.Bedtime
                    SceneIconType.AWAY -> Icons.Rounded.DirectionsWalk
                    SceneIconType.MORNING -> Icons.Rounded.WbSunny
                    SceneIconType.CUSTOM -> Icons.Rounded.AutoAwesome
                }
                GlassCard(
                    cornerRadius = 18.dp,
                    onClick = { onTriggerScene(scene) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(scene.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = HaColors.TextPrimary)
                            Text(scene.subtitle, fontSize = 10.sp, color = HaColors.TextSecondary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewSensorsEnergyCard(
    sensors: List<RoomSensor>,
    energy: EnergySummary
) {
    GlassCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Capteurs & Énergie",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = HaColors.TextPrimary
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .clip(CircleShape)
                    .background(HaColors.EmeraldSoft)
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Rounded.Bolt, null, tint = HaColors.EmeraldPrimary, modifier = Modifier.size(14.dp))
                Text(
                    text = "${energy.currentPowerW} W • ${energy.todayKwh} kWh",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = HaColors.TextPrimary
                )
            }
        }

        if (sensors.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                sensors.forEach { sensor ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(HaColors.CardSurfaceMuted)
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(sensor.room, fontSize = 11.sp, color = HaColors.TextSecondary)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Thermostat, null, tint = HaColors.AmberPrimary, modifier = Modifier.size(15.dp))
                            Text(
                                text = "${sensor.tempC}°C",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = HaColors.TextPrimary
                            )
                        }
                        if (sensor.humidityPct != null) {
                            Text("${sensor.humidityPct}% hum.", fontSize = 10.sp, color = HaColors.TextTertiary)
                        }
                    }
                }
            }
        }
    }
}
