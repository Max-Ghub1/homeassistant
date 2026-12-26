package com.homeassistant.personal.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.homeassistant.personal.data.HomeTab
import com.homeassistant.personal.data.VacuumStatus
import com.homeassistant.personal.ui.components.FloatingBottomNavBar
import com.homeassistant.personal.ui.components.StatusPill
import com.homeassistant.personal.ui.theme.HaColors
import com.homeassistant.personal.viewmodel.HomeViewModel
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeApp(
    viewModel: HomeViewModel,
    onRequestLocationPermission: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var now by remember { mutableStateOf(LocalDateTime.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(15_000)
        }
    }

    val dateLabel = remember(now) {
        now.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH))
            .replaceFirstChar { it.uppercase(Locale.FRENCH) }
    }
    val timeLabel = remember(now) {
        now.format(DateTimeFormatter.ofPattern("HH:mm"))
    }
    val greeting = remember(now.hour, state.config.userName) {
        val salutation = when (now.hour) {
            in 5..11 -> "Bonjour"
            in 12..17 -> "Bon après-midi"
            else -> "Bonsoir"
        }
        "$salutation, ${state.config.userName}."
    }

    val activeLights = state.lights.filter { it.isOn }
    val openShuttersCount = state.shutters.count { it.positionPct > 5 }
    val isVacuumRunning = state.vacuum.status == VacuumStatus.CLEANING

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(HaColors.BgTop, HaColors.BgBottom))
            )
            .windowInsetsPadding(WindowInsets.systemBars)
    ) {
        val isTablet = maxWidth >= 680.dp
        val horizontalPadding = if (isTablet) 24.dp else 16.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 14.dp)
                .padding(bottom = 86.dp), // room for floating bottom bar
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // TOP HEADER (matching reference screenshot)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dateLabel,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = HaColors.TextSecondary
                        )
                        Text(
                            text = greeting,
                            fontSize = if (isTablet) 28.sp else 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = HaColors.TextPrimary
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = timeLabel,
                            fontSize = if (isTablet) 36.sp else 24.sp,
                            fontWeight = FontWeight.Light,
                            color = HaColors.TextPrimary,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { viewModel.setAmbientClockMode(true) }
                                .padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = { viewModel.toggleDarkMode() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(HaColors.CardSurface)
                        ) {
                            Icon(
                                imageVector = if (state.config.darkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Changer de thème",
                                tint = HaColors.AmberPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.refreshFromHomeAssistant() },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(HaColors.CardSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Synchroniser",
                                tint = HaColors.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.openSettings(true) },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(HaColors.CardSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Paramètres Home Assistant",
                                tint = HaColors.TextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // COMPACT STATUS CHIPS (icônes + valeurs) + BADGE TEMPS RÉEL
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusIconChip(
                            icon = Icons.Rounded.Lightbulb,
                            text = "${activeLights.size}",
                            highlighted = activeLights.isNotEmpty(),
                            accent = HaColors.AmberPrimary,
                            contentDescription = "${activeLights.size} lumière${if (activeLights.size > 1) "s" else ""} allumée${if (activeLights.size > 1) "s" else ""}",
                            onClick = { viewModel.selectTab(HomeTab.LIGHTS) }
                        )
                        if (state.shutters.isNotEmpty()) {
                            StatusIconChip(
                                icon = Icons.Rounded.Blinds,
                                text = "$openShuttersCount/${state.shutters.size}",
                                highlighted = openShuttersCount > 0,
                                accent = HaColors.SkyPrimary,
                                contentDescription = "$openShuttersCount sur ${state.shutters.size} volets ouverts",
                                onClick = { viewModel.selectTab(HomeTab.SHUTTERS) }
                            )
                        }
                        StatusIconChip(
                            icon = Icons.Rounded.Tv,
                            text = "TV",
                            highlighted = state.media.isTvOn,
                            accent = HaColors.IndigoPrimary,
                            contentDescription = if (state.media.isTvOn) "TV allumée" else "TV en veille",
                            onClick = { viewModel.selectTab(HomeTab.MEDIA) }
                        )
                        StatusIconChip(
                            icon = Icons.Rounded.CleaningServices,
                            text = "${state.vacuum.batteryPct}%",
                            highlighted = isVacuumRunning,
                            accent = HaColors.EmeraldPrimary,
                            contentDescription = "Robot aspirateur : ${state.vacuum.status.label}, batterie ${state.vacuum.batteryPct}%",
                            onClick = { viewModel.selectTab(HomeTab.VACUUM) }
                        )
                    }

                    if (state.config.demoMode) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(HaColors.AmberSoft)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text("Démo", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = HaColors.AmberPrimary, maxLines = 1, softWrap = false)
                        }
                    } else {
                        val liveColor = when (state.wsState) {
                            com.homeassistant.personal.data.WsConnectionState.LIVE -> HaColors.EmeraldPrimary
                            com.homeassistant.personal.data.WsConnectionState.CONNECTING -> HaColors.AmberPrimary
                            com.homeassistant.personal.data.WsConnectionState.OFFLINE -> HaColors.RosePrimary
                        }
                        val netLabel = if (state.isUsingExternalUrl) "Distant" else "Local"
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(liveColor.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${state.wsState.label} • $netLabel",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = liveColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // HORIZONTAL STATUS PILLS BAR (matching top chips of screenshot)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatusPill(
                    icon = Icons.Rounded.Lightbulb,
                    iconBg = if (activeLights.isNotEmpty()) HaColors.AmberPrimary else HaColors.TextTertiary,
                    title = if (activeLights.isNotEmpty()) "${activeLights.size} allumées" else "Éclairage éteint",
                    subtitle = activeLights.take(2).joinToString(", ") { it.name }.ifEmpty { "Philips Hue" },
                    onClick = { viewModel.selectTab(HomeTab.LIGHTS) },
                    trailingIcon = if (activeLights.isNotEmpty()) Icons.Rounded.PowerSettingsNew else null,
                    onTrailingClick = if (activeLights.isNotEmpty()) {
                        { viewModel.setAllLights(false) }
                    } else null
                )

                StatusPill(
                    icon = Icons.Rounded.Blinds,
                    iconBg = if (openShuttersCount > 0) HaColors.SkyPrimary else HaColors.TextTertiary,
                    title = "Volets ($openShuttersCount/${state.shutters.size})",
                    subtitle = "Cuisine • Salon • Chambre",
                    onClick = { viewModel.selectTab(HomeTab.SHUTTERS) }
                )

                StatusPill(
                    icon = Icons.Rounded.Tv,
                    iconBg = if (state.media.isTvOn) HaColors.IndigoPrimary else HaColors.TextTertiary,
                    title = if (state.media.isTvOn) "TV allumée" else "TV en veille",
                    subtitle = if (state.media.isShieldOn) "Shield • ${state.media.currentApp}" else "NVIDIA Shield",
                    onClick = { viewModel.selectTab(HomeTab.MEDIA) }
                )

                StatusPill(
                    icon = Icons.Rounded.CleaningServices,
                    iconBg = if (isVacuumRunning) HaColors.EmeraldPrimary else HaColors.SkyPrimary,
                    title = state.vacuum.status.label,
                    subtitle = "Batterie ${state.vacuum.batteryPct}%",
                    onClick = { viewModel.selectTab(HomeTab.VACUUM) }
                )

                StatusPill(
                    icon = Icons.Rounded.WbSunny,
                    iconBg = HaColors.AmberPrimary,
                    title = "${state.weather.currentTempC}° • ${state.weather.locationName}",
                    subtitle = state.weather.conditionLabel,
                    onClick = { viewModel.selectTab(HomeTab.WEATHER) }
                )
            }

            // TAB CONTENT
            Crossfade(targetState = state.selectedTab, label = "tabContent") { tab ->
                when (tab) {
                    HomeTab.OVERVIEW -> OverviewScreen(
                        state = state,
                        isTablet = isTablet,
                        onSelectTab = viewModel::selectTab,
                        onTriggerScene = viewModel::triggerScene,
                        onToggleLight = viewModel::toggleLight,
                        onTurnOffAllLights = { viewModel.setAllLights(false) },
                        onSetAllShutters = { open -> viewModel.setAllShutters(open) },
                        onStartVacuum = viewModel::startVacuum,
                        onPauseVacuum = viewModel::pauseVacuum,
                        onReturnVacuum = viewModel::returnVacuumToBase,
                        onToggleVacuumRoom = viewModel::toggleVacuumRoom,
                        onToggleTvPower = viewModel::toggleTvPower,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onVolumeChange = viewModel::setVolume,
                        onLaunchApp = viewModel::launchShieldApp
                    )

                    HomeTab.LIGHTS -> LightsScreen(
                        lights = state.lights,
                        isTablet = isTablet,
                        onToggleLight = viewModel::toggleLight,
                        onSetBrightness = viewModel::setLightBrightness,
                        onApplyPreset = viewModel::applyHuePreset,
                        onSetAllLights = viewModel::setAllLights
                    )

                    HomeTab.SHUTTERS -> ShuttersScreen(
                        shutters = state.shutters,
                        isTablet = isTablet,
                        onOpenShutter = viewModel::openShutter,
                        onStopShutter = viewModel::stopShutter,
                        onCloseShutter = viewModel::closeShutter,
                        onSetPosition = viewModel::setShutterPosition,
                        onSetAllShutters = viewModel::setAllShutters,
                        onStopAllShutters = viewModel::stopAllShutters
                    )

                    HomeTab.VACUUM -> VacuumScreen(
                        vacuum = state.vacuum,
                        isTablet = isTablet,
                        onStart = viewModel::startVacuum,
                        onPause = viewModel::pauseVacuum,
                        onStop = viewModel::stopVacuum,
                        onReturnToBase = viewModel::returnVacuumToBase,
                        onLocate = viewModel::locateVacuum,
                        onSetFanSpeed = viewModel::setVacuumFanSpeed,
                        onSetWaterLevel = viewModel::setVacuumWaterLevel,
                        onToggleRoom = viewModel::toggleVacuumRoom
                    )

                    HomeTab.WEATHER -> WeatherScreen(
                        weather = state.weather,
                        isLoading = state.isWeatherLoading,
                        isTablet = isTablet,
                        onRefreshLocationWeather = {
                            onRequestLocationPermission()
                            viewModel.refreshWeatherFromLocation()
                        }
                    )

                    HomeTab.MEDIA -> MediaScreen(
                        media = state.media,
                        isTablet = isTablet,
                        onToggleTvPower = viewModel::toggleTvPower,
                        onToggleShieldPower = viewModel::toggleShieldPower,
                        onTogglePlayPause = viewModel::togglePlayPause,
                        onVolumeChange = viewModel::setVolume,
                        onStepVolume = viewModel::stepVolume,
                        onToggleMute = viewModel::toggleMute,
                        onLaunchApp = viewModel::launchShieldApp,
                        onSelectInput = viewModel::selectTvInput,
                        onRemoteCommand = viewModel::sendShieldRemoteCommand
                    )
                }
            }

            // App Version Footer
            Text(
                text = "Mon Home Assistant • v${com.homeassistant.personal.BuildConfig.VERSION_NAME}",
                fontSize = 11.sp,
                color = HaColors.TextTertiary,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 6.dp)
            )
        }

        // FEEDBACK BANNER
        AnimatedVisibility(
            visible = !state.feedbackBanner.isNullOrBlank(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 84.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = HaColors.DarkButton,
                shadowElevation = 8.dp
            ) {
                Text(
                    text = state.feedbackBanner.orEmpty(),
                    color = HaColors.DarkButtonContent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }

        // FLOATING BOTTOM PILL NAVIGATION BAR (matching bottom pill bar of screenshot)
        FloatingBottomNavBar(
            selectedTab = state.selectedTab,
            activeLightsCount = activeLights.size,
            isVacuumRunning = isVacuumRunning,
            onSelectTab = viewModel::selectTab,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp, start = 12.dp, end = 12.dp)
        )

        // SETTINGS DIALOG
        if (state.showSettings) {
            SettingsDialog(
                initialConfig = state.config,
                discovered = state.discovered,
                connectionMessage = state.connectionMessage,
                onDismiss = { viewModel.openSettings(false) },
                onTestConnection = viewModel::testHomeAssistantConnection,
                onSave = viewModel::saveConfig
            )
        }

        // AMBIENT WALL-TABLET CLOCK OVERLAY (tap clock in header to enter, tap anywhere to wake)
        AnimatedVisibility(
            visible = state.isAmbientClockMode,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF50B0D12))
                    .clickable { viewModel.setAmbientClockMode(false) },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = timeLabel,
                        fontSize = if (isTablet) 96.sp else 72.sp,
                        fontWeight = FontWeight.ExtraLight,
                        color = Color(0xFFF5F3EF)
                    )
                    Text(
                        text = dateLabel,
                        fontSize = 18.sp,
                        color = Color(0xFFA8A6A1)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${state.weather.currentTempC}°C • ${state.weather.conditionLabel} • ${state.weather.locationName}",
                        fontSize = 15.sp,
                        color = HaColors.AmberPrimary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Touchez l'écran pour quitter le mode veille",
                        fontSize = 12.sp,
                        color = Color(0xFF6B7280)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusIconChip(
    icon: ImageVector,
    text: String,
    highlighted: Boolean,
    accent: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    val tint = if (highlighted) accent else HaColors.TextSecondary
    val bg = if (highlighted) accent.copy(alpha = 0.16f) else HaColors.CardSurfaceMuted.copy(alpha = 0.7f)
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = tint,
            maxLines = 1,
            softWrap = false
        )
    }
}
