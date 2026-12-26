package com.homeassistant.personal.viewmodel

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.homeassistant.personal.data.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

data class HomeUiState(
    val selectedTab: HomeTab = HomeTab.OVERVIEW,
    val config: HaConfig = HaConfig(),
    val lights: List<HueLight> = DemoData.lights,
    val shutters: List<Shutter> = DemoData.shutters,
    val scenes: List<QuickScene> = DemoData.scenes,
    val roomSensors: List<RoomSensor> = DemoData.roomSensors,
    val energy: EnergySummary = DemoData.energy,
    val discovered: DiscoveredEntities = DiscoveredEntities(),
    val vacuum: VacuumState = DemoData.vacuum,
    val weather: WeatherData = DemoData.weather,
    val media: MediaDeviceState = DemoData.media,
    val wsState: WsConnectionState = WsConnectionState.OFFLINE,
    val isUsingExternalUrl: Boolean = false,
    val isAmbientClockMode: Boolean = false,
    val isRefreshing: Boolean = false,
    val isWeatherLoading: Boolean = false,
    val showSettings: Boolean = false,
    val connectionMessage: String? = null,
    val feedbackBanner: String? = null
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val haApi = HomeAssistantApi()
    private val weatherService = WeatherService(application)

    private val _uiState = MutableStateFlow(
        HomeUiState(config = prefs.loadConfig())
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val haWebSocket = HomeAssistantWebSocket(
        onStateChanged = { entityId, stateStr, attrs ->
            handleLiveEntityUpdate(entityId, stateStr, attrs)
        },
        onStatusChanged = { status ->
            _uiState.update { it.copy(wsState = status) }
        }
    )

    init {
        if (!_uiState.value.config.demoMode && _uiState.value.config.accessToken.isNotBlank()) {
            refreshFromHomeAssistant()
        }
        refreshWeatherFromLocation()
    }

    override fun onCleared() {
        super.onCleared()
        haWebSocket.disconnect()
    }

    fun selectTab(tab: HomeTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun openSettings(open: Boolean) {
        _uiState.update { it.copy(showSettings = open, connectionMessage = null) }
    }

    fun toggleDarkMode() {
        val nextConfig = _uiState.value.config.copy(darkMode = !_uiState.value.config.darkMode)
        prefs.saveConfig(nextConfig)
        _uiState.update { it.copy(config = nextConfig) }
        showFeedback(if (nextConfig.darkMode) "Thème sombre activé" else "Thème clair activé")
    }

    fun setAmbientClockMode(enabled: Boolean) {
        _uiState.update { it.copy(isAmbientClockMode = enabled) }
    }

    fun showFeedback(message: String) {
        _uiState.update { it.copy(feedbackBanner = message) }
        viewModelScope.launch {
            delay(2600)
            _uiState.update { state ->
                if (state.feedbackBanner == message) state.copy(feedbackBanner = null) else state
            }
        }
    }

    fun saveConfig(newConfig: HaConfig) {
        prefs.saveConfig(newConfig)
        haApi.invalidateEndpointCache()
        _uiState.update { it.copy(config = newConfig, showSettings = false) }
        if (newConfig.demoMode) {
            haWebSocket.disconnect()
            _uiState.update {
                it.copy(
                    lights = DemoData.lights,
                    shutters = DemoData.shutters,
                    scenes = DemoData.scenes,
                    roomSensors = DemoData.roomSensors,
                    energy = DemoData.energy,
                    vacuum = DemoData.vacuum,
                    media = DemoData.media,
                    wsState = WsConnectionState.OFFLINE,
                    isUsingExternalUrl = false
                )
            }
            showFeedback("Mode Démo activé")
        } else {
            refreshFromHomeAssistant()
        }
    }

    fun testHomeAssistantConnection(config: HaConfig) {
        viewModelScope.launch {
            haApi.invalidateEndpointCache()
            _uiState.update { it.copy(connectionMessage = "Test et découverte des entités...") }
            val result = haApi.testConnection(config)
            if (result.isSuccess) {
                val snap = haApi.fetchStates(config, _uiState.value.vacuum.rooms).getOrNull()
                if (snap != null) {
                    _uiState.update { it.copy(discovered = snap.discovered) }
                }
            }
            _uiState.update {
                it.copy(
                    connectionMessage = result.fold(
                        onSuccess = { msg -> "Connecté : $msg" },
                        onFailure = { err -> "Échec : ${err.message ?: "Impossible de joindre le serveur"}" }
                    )
                )
            }
        }
    }

    fun refreshFromHomeAssistant() {
        val cfg = _uiState.value.config
        if (cfg.demoMode) {
            showFeedback("Mode Démo actif — données synchronisées")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val result = haApi.fetchStates(cfg, _uiState.value.vacuum.rooms)
            result.onSuccess { snap ->
                _uiState.update { state ->
                    state.copy(
                        lights = if (snap.lights.isNotEmpty()) snap.lights else state.lights,
                        shutters = if (snap.shutters.isNotEmpty()) snap.shutters else state.shutters,
                        scenes = if (snap.scenes.isNotEmpty()) snap.scenes else DemoData.scenes,
                        roomSensors = if (snap.roomSensors.isNotEmpty()) snap.roomSensors else state.roomSensors,
                        energy = snap.energy ?: state.energy,
                        discovered = snap.discovered,
                        vacuum = snap.vacuum ?: state.vacuum,
                        isUsingExternalUrl = snap.activeEndpoint.isExternal,
                        media = state.media.copy(
                            isTvOn = snap.isTvOn ?: state.media.isTvOn,
                            isShieldOn = snap.isShieldOn ?: state.media.isShieldOn,
                            currentApp = snap.shieldApp ?: state.media.currentApp,
                            mediaTitle = snap.shieldTitle ?: state.media.mediaTitle,
                            isPlaying = snap.isPlaying ?: state.media.isPlaying,
                            volumePct = snap.volumePct ?: state.media.volumePct,
                            isMuted = snap.isMuted ?: state.media.isMuted
                        ),
                        isRefreshing = false
                    )
                }
                haWebSocket.connect(snap.activeEndpoint.baseUrl, cfg.accessToken)
                val mode = if (snap.activeEndpoint.isExternal) "Distant" else "Local"
                showFeedback("Synchronisé ($mode) • Temps réel actif")
            }.onFailure { err ->
                _uiState.update { it.copy(isRefreshing = false) }
                showFeedback("Erreur HA : ${err.message ?: "hors ligne"}")
            }
        }
    }

    private fun handleLiveEntityUpdate(entityId: String, stateStr: String, attrs: JSONObject) {
        val cfg = _uiState.value.config
        when {
            entityId.startsWith("light.") -> {
                if (HomeAssistantApi.isSegmentLight(entityId, attrs.optString("friendly_name", ""))) return
                val updated = HomeAssistantApi.parseLight(entityId, stateStr, attrs)
                _uiState.update { st ->
                    val exists = st.lights.any { it.entityId == entityId }
                    st.copy(
                        lights = if (exists) st.lights.map { if (it.entityId == entityId) updated else it }
                        else st.lights + updated
                    )
                }
            }
            entityId.startsWith("cover.") -> {
                val updated = HomeAssistantApi.parseShutter(entityId, stateStr, attrs)
                _uiState.update { st ->
                    val exists = st.shutters.any { it.entityId == entityId }
                    st.copy(
                        shutters = if (exists) st.shutters.map { if (it.entityId == entityId) updated else it }
                        else st.shutters + updated
                    )
                }
            }
            entityId == cfg.vacuumEntityId -> {
                val updated = HomeAssistantApi.parseVacuum(entityId, stateStr, attrs, _uiState.value.vacuum.rooms)
                _uiState.update { it.copy(vacuum = updated) }
            }
            entityId == cfg.tvEntityId -> {
                val tvOn = stateStr != "off" && stateStr != "unavailable" && stateStr != "standby"
                _uiState.update { st ->
                    st.copy(
                        media = st.media.copy(
                            isTvOn = tvOn,
                            volumePct = if (attrs.has("volume_level")) (attrs.optDouble("volume_level", st.media.volumePct / 100.0) * 100).toInt().coerceIn(0, 100) else st.media.volumePct,
                            isMuted = if (attrs.has("is_volume_muted")) attrs.optBoolean("is_volume_muted", st.media.isMuted) else st.media.isMuted
                        )
                    )
                }
            }
            entityId == cfg.shieldEntityId -> {
                val shieldOn = stateStr != "off" && stateStr != "unavailable" && stateStr != "standby"
                _uiState.update { st ->
                    st.copy(
                        media = st.media.copy(
                            isShieldOn = shieldOn,
                            isPlaying = stateStr == "playing",
                            currentApp = attrs.optString("app_name", attrs.optString("source", st.media.currentApp)).ifBlank { st.media.currentApp }.let { HomeAssistantApi.shieldAppDisplayName(it) },
                            mediaTitle = attrs.optString("media_title", st.media.mediaTitle).ifBlank { st.media.mediaTitle }
                        )
                    )
                }
            }
            entityId.startsWith("sensor.") -> {
                val numVal = stateStr.toDoubleOrNull() ?: return
                val deviceClass = attrs.optString("device_class")
                if (deviceClass == "temperature") {
                    val rounded = (numVal * 10.0).toInt() / 10.0
                    _uiState.update { st ->
                        st.copy(roomSensors = st.roomSensors.map { if (it.entityId == entityId) it.copy(tempC = rounded) else it })
                    }
                } else if (deviceClass == "power") {
                    _uiState.update { st -> st.copy(energy = st.energy.copy(currentPowerW = numVal.toInt())) }
                }
            }
        }
    }

    // --- SCÈNES & ROUTINES RAPIDES ---

    fun triggerScene(scene: QuickScene) {
        if (scene.entityId != null && !_uiState.value.config.demoMode) {
            callHaServiceIfLive("scene", "turn_on", JSONObject().put("entity_id", scene.entityId))
            showFeedback("Scène activée : ${scene.name}")
            return
        }

        when (scene.id) {
            "cinema" -> {
                _uiState.update { st ->
                    st.copy(
                        lights = st.lights.map {
                            if (it.room == "Salon") it.copy(isOn = true, brightnessPct = 25, accentColorHex = 0xFFA855F7)
                            else it.copy(isOn = false)
                        },
                        shutters = st.shutters.map {
                            if (it.room == "Salon") it.copy(positionPct = 0, stateLabel = "Fermé") else it
                        },
                        media = st.media.copy(isTvOn = true, isShieldOn = true, currentApp = "Netflix", isPlaying = true)
                    )
                }
                showFeedback("Ambiance Cinéma activée")
            }
            "goodnight" -> {
                setAllLights(false)
                setAllShutters(false)
                _uiState.update { st -> st.copy(media = st.media.copy(isTvOn = false, isShieldOn = false, isPlaying = false)) }
                showFeedback("Routine Bonne nuit activée")
            }
            "away" -> {
                setAllLights(false)
                setAllShutters(false)
                startVacuum()
                showFeedback("Routine Départ : tout éteint & aspirateur lancé")
            }
            "morning" -> {
                setAllShutters(true)
                _uiState.update { st ->
                    st.copy(
                        lights = st.lights.map {
                            if (it.room == "Cuisine" || it.room == "Salon") it.copy(isOn = true, brightnessPct = 70, accentColorHex = 0xFFF59E0B)
                            else it
                        }
                    )
                }
                showFeedback("Routine Réveil activée")
            }
            else -> showFeedback("Scène : ${scene.name}")
        }
    }

    // --- WEATHER & GEOLOCATION ---

    fun refreshWeatherFromLocation() {
        val ctx = getApplication<Application>()
        val hasFine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

        if (!hasFine && !hasCoarse) {
            // Keep default demo weather until user grants permission
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isWeatherLoading = true) }
            val loc = getBestLastKnownLocation(ctx)
            val lat = loc?.latitude ?: 48.8566
            val lon = loc?.longitude ?: 2.3522

            val result = weatherService.fetch5DayWeather(lat, lon)
            result.onSuccess { weatherData ->
                _uiState.update { it.copy(weather = weatherData, isWeatherLoading = false) }
            }.onFailure {
                _uiState.update { it.copy(isWeatherLoading = false) }
            }
        }
    }

    @Suppress("MissingPermission")
    private fun getBestLastKnownLocation(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = lm.getProviders(true)
        var best: Location? = null
        for (provider in providers) {
            val l = try {
                lm.getLastKnownLocation(provider)
            } catch (_: SecurityException) {
                null
            } ?: continue
            if (best == null || l.accuracy < best.accuracy) {
                best = l
            }
        }
        return best
    }

    // --- PHILIPS HUE LIGHTS ---

    fun toggleLight(entityId: String) {
        val target = _uiState.value.lights.find { it.entityId == entityId } ?: return
        val newOn = !target.isOn
        _uiState.update { state ->
            state.copy(
                lights = state.lights.map {
                    if (it.entityId == entityId) {
                        it.copy(isOn = newOn, brightnessPct = if (newOn && it.brightnessPct == 0) 75 else it.brightnessPct)
                    } else it
                }
            )
        }
        callHaServiceIfLive(
            domain = "light",
            service = if (newOn) "turn_on" else "turn_off",
            payload = JSONObject().put("entity_id", entityId)
        )
    }

    fun setLightBrightness(entityId: String, brightnessPct: Int) {
        val clamped = brightnessPct.coerceIn(0, 100)
        val shouldBeOn = clamped > 0
        _uiState.update { state ->
            state.copy(
                lights = state.lights.map {
                    if (it.entityId == entityId) it.copy(isOn = shouldBeOn, brightnessPct = clamped) else it
                }
            )
        }
        if (shouldBeOn) {
            callHaServiceIfLive(
                domain = "light",
                service = "turn_on",
                payload = JSONObject()
                    .put("entity_id", entityId)
                    .put("brightness_pct", clamped)
            )
        } else {
            callHaServiceIfLive(
                domain = "light",
                service = "turn_off",
                payload = JSONObject().put("entity_id", entityId)
            )
        }
    }

    fun applyHuePreset(entityId: String, brightnessPct: Int, kelvin: Int, accentHex: Long, rgb: Triple<Int, Int, Int>? = null) {
        _uiState.update { state ->
            state.copy(
                lights = state.lights.map {
                    if (it.entityId == entityId) {
                        it.copy(
                            isOn = true,
                            brightnessPct = brightnessPct,
                            colorTempKelvin = kelvin,
                            accentColorHex = accentHex
                        )
                    } else it
                }
            )
        }
        val payload = JSONObject()
            .put("entity_id", entityId)
            .put("brightness_pct", brightnessPct)
        if (rgb != null) {
            payload.put("rgb_color", JSONArray(listOf(rgb.first, rgb.second, rgb.third)))
        } else {
            payload.put("color_temp_kelvin", kelvin)
        }
        callHaServiceIfLive("light", "turn_on", payload)
    }

    fun setAllLights(turnOn: Boolean, roomFilter: String? = null) {
        val affected = _uiState.value.lights.filter { roomFilter == null || it.room == roomFilter }
        _uiState.update { state ->
            state.copy(
                lights = state.lights.map {
                    if (roomFilter == null || it.room == roomFilter) {
                        it.copy(isOn = turnOn, brightnessPct = if (turnOn && it.brightnessPct == 0) 80 else it.brightnessPct)
                    } else it
                }
            )
        }
        val entityIds = JSONArray(affected.map { it.entityId })
        callHaServiceIfLive(
            domain = "light",
            service = if (turnOn) "turn_on" else "turn_off",
            payload = JSONObject().put("entity_id", entityIds)
        )
        showFeedback(
            if (turnOn) "Lumières allumées" else "Lumières éteintes"
        )
    }

    // --- VOLETS ROULANTS (COVER.*) ---

    fun openShutter(entityId: String) {
        updateShutterLocally(entityId, 100, "Ouvert")
        callHaServiceIfLive("cover", "open_cover", JSONObject().put("entity_id", entityId))
    }

    fun closeShutter(entityId: String) {
        updateShutterLocally(entityId, 0, "Fermé")
        callHaServiceIfLive("cover", "close_cover", JSONObject().put("entity_id", entityId))
    }

    fun stopShutter(entityId: String) {
        val current = _uiState.value.shutters.find { it.entityId == entityId }
        if (current != null) {
            updateShutterLocally(entityId, current.positionPct, "Arrêté")
        }
        callHaServiceIfLive("cover", "stop_cover", JSONObject().put("entity_id", entityId))
        showFeedback("Volet arrêté")
    }

    fun setShutterPosition(entityId: String, positionPct: Int) {
        val clamped = positionPct.coerceIn(0, 100)
        val label = when {
            clamped >= 98 -> "Ouvert"
            clamped <= 2 -> "Fermé"
            else -> "Entrouvert"
        }
        updateShutterLocally(entityId, clamped, label)
        callHaServiceIfLive(
            "cover",
            "set_cover_position",
            JSONObject()
                .put("entity_id", entityId)
                .put("position", clamped)
        )
    }

    fun setAllShutters(open: Boolean, roomFilter: String? = null) {
        val affected = _uiState.value.shutters.filter { roomFilter == null || it.room == roomFilter }
        val targetPos = if (open) 100 else 0
        val targetLabel = if (open) "Ouvert" else "Fermé"
        _uiState.update { state ->
            state.copy(
                shutters = state.shutters.map {
                    if (roomFilter == null || it.room == roomFilter) {
                        it.copy(positionPct = targetPos, stateLabel = targetLabel)
                    } else it
                }
            )
        }
        val entityIds = JSONArray(affected.map { it.entityId })
        callHaServiceIfLive(
            domain = "cover",
            service = if (open) "open_cover" else "close_cover",
            payload = JSONObject().put("entity_id", entityIds)
        )
        val scope = roomFilter ?: "tous les volets"
        showFeedback(if (open) "Ouverture : $scope" else "Fermeture : $scope")
    }

    fun stopAllShutters(roomFilter: String? = null) {
        val affected = _uiState.value.shutters.filter { roomFilter == null || it.room == roomFilter }
        val entityIds = JSONArray(affected.map { it.entityId })
        callHaServiceIfLive("cover", "stop_cover", JSONObject().put("entity_id", entityIds))
        showFeedback("Arrêt des volets")
    }

    private fun updateShutterLocally(entityId: String, pos: Int, label: String) {
        _uiState.update { state ->
            state.copy(
                shutters = state.shutters.map {
                    if (it.entityId == entityId) it.copy(positionPct = pos, stateLabel = label) else it
                }
            )
        }
    }

    // --- ROBOT VACUUM (ROBOROCK / XIAOMI / DREAME) ---

    fun startVacuum() {
        val selectedRooms = _uiState.value.vacuum.rooms.filter { it.isSelected }
        _uiState.update { state ->
            state.copy(vacuum = state.vacuum.copy(status = VacuumStatus.CLEANING))
        }
        val entityId = _uiState.value.vacuum.entityId
        callHaServiceIfLive("vacuum", "start", JSONObject().put("entity_id", entityId))
        val msg = if (selectedRooms.isNotEmpty() && selectedRooms.size < _uiState.value.vacuum.rooms.size) {
            "Nettoyage lancé : ${selectedRooms.joinToString(", ") { it.name }}"
        } else {
            "Cycle de nettoyage complet lancé"
        }
        showFeedback(msg)
    }

    fun pauseVacuum() {
        _uiState.update { state ->
            state.copy(vacuum = state.vacuum.copy(status = VacuumStatus.PAUSED))
        }
        callHaServiceIfLive("vacuum", "pause", JSONObject().put("entity_id", _uiState.value.vacuum.entityId))
        showFeedback("Nettoyage mis en pause")
    }

    fun stopVacuum() {
        _uiState.update { state ->
            state.copy(vacuum = state.vacuum.copy(status = VacuumStatus.IDLE))
        }
        callHaServiceIfLive("vacuum", "stop", JSONObject().put("entity_id", _uiState.value.vacuum.entityId))
        showFeedback("Cycle de nettoyage interrompu")
    }

    fun returnVacuumToBase() {
        _uiState.update { state ->
            state.copy(vacuum = state.vacuum.copy(status = VacuumStatus.RETURNING))
        }
        callHaServiceIfLive("vacuum", "return_to_base", JSONObject().put("entity_id", _uiState.value.vacuum.entityId))
        showFeedback("Retour du robot à la base")
    }

    fun locateVacuum() {
        callHaServiceIfLive("vacuum", "locate", JSONObject().put("entity_id", _uiState.value.vacuum.entityId))
        showFeedback("Signal sonore envoyé au robot")
    }

    fun setVacuumFanSpeed(speed: String) {
        _uiState.update { state ->
            state.copy(vacuum = state.vacuum.copy(fanSpeed = speed))
        }
        val haSpeed = when (speed) {
            "Silencieux" -> "Silent"
            "Standard" -> "Balanced"
            "Turbo" -> "Turbo"
            "Max" -> "Max"
            else -> speed
        }
        callHaServiceIfLive(
            "vacuum",
            "set_fan_speed",
            JSONObject()
                .put("entity_id", _uiState.value.vacuum.entityId)
                .put("fan_speed", haSpeed)
        )
    }

    fun setVacuumWaterLevel(level: String) {
        _uiState.update { state ->
            state.copy(vacuum = state.vacuum.copy(waterLevel = level))
        }
        showFeedback("Niveau d'eau : $level")
    }

    fun toggleVacuumRoom(roomId: String) {
        _uiState.update { state ->
            state.copy(
                vacuum = state.vacuum.copy(
                    rooms = state.vacuum.rooms.map {
                        if (it.id == roomId) it.copy(isSelected = !it.isSelected) else it
                    }
                )
            )
        }
    }

    // --- TV & NVIDIA SHIELD ---

    fun toggleTvPower() {
        val nextOn = !_uiState.value.media.isTvOn
        _uiState.update { state ->
            state.copy(media = state.media.copy(isTvOn = nextOn))
        }
        callHaServiceIfLive(
            "media_player",
            if (nextOn) "turn_on" else "turn_off",
            JSONObject().put("entity_id", _uiState.value.config.tvEntityId)
        )
        showFeedback(if (nextOn) "TV allumée" else "TV mise en veille")
    }

    fun toggleShieldPower() {
        val nextOn = !_uiState.value.media.isShieldOn
        _uiState.update { state ->
            state.copy(media = state.media.copy(isShieldOn = nextOn, isPlaying = if (!nextOn) false else state.media.isPlaying))
        }
        callHaServiceIfLive(
            "media_player",
            if (nextOn) "turn_on" else "turn_off",
            JSONObject().put("entity_id", _uiState.value.config.shieldEntityId)
        )
        showFeedback(if (nextOn) "NVIDIA Shield allumée" else "NVIDIA Shield en veille")
    }

    fun togglePlayPause() {
        val nextPlay = !_uiState.value.media.isPlaying
        _uiState.update { state ->
            state.copy(media = state.media.copy(isPlaying = nextPlay, isShieldOn = true))
        }
        callHaServiceIfLive(
            "media_player",
            "media_play_pause",
            JSONObject().put("entity_id", _uiState.value.config.shieldEntityId)
        )
    }

    fun setVolume(volumePct: Int) {
        val clamped = volumePct.coerceIn(0, 100)
        val previous = _uiState.value.media.volumePct
        _uiState.update { state ->
            state.copy(media = state.media.copy(volumePct = clamped, isMuted = false))
        }
        val cfg = _uiState.value.config
        if (cfg.demoMode || cfg.accessToken.isBlank()) return
        viewModelScope.launch {
            val volumeEntity = cfg.tvEntityId.ifBlank { cfg.shieldEntityId }
            val result = haApi.callService(
                cfg,
                "media_player",
                "volume_set",
                JSONObject()
                    .put("entity_id", volumeEntity)
                    .put("volume_level", clamped / 100.0)
            )
            if (result.isFailure) {
                // Entité sans volume_set (ex. Android TV Remote) : monter/descendre par paliers avec volume_up / volume_down
                val delta = clamped - previous
                val steps = kotlin.math.abs(delta) / 5
                if (steps > 0) {
                    val service = if (delta > 0) "volume_up" else "volume_down"
                    repeat(steps) {
                        haApi.callService(cfg, "media_player", service, JSONObject().put("entity_id", volumeEntity))
                        delay(120)
                    }
                }
            }
        }
    }

    fun stepVolume(delta: Int) {
        setVolume(_uiState.value.media.volumePct + delta)
    }

    fun toggleMute() {
        val nextMute = !_uiState.value.media.isMuted
        _uiState.update { state ->
            state.copy(media = state.media.copy(isMuted = nextMute))
        }
        callHaServiceIfLive(
            "media_player",
            "volume_mute",
            JSONObject()
                .put("entity_id", _uiState.value.config.tvEntityId)
                .put("is_volume_muted", nextMute)
        )
    }

    fun launchShieldApp(app: ShieldApp) {
        _uiState.update { state ->
            state.copy(
                media = state.media.copy(
                    isTvOn = true,
                    isShieldOn = true,
                    isPlaying = true,
                    currentApp = app.name,
                    mediaTitle = "Ouvert sur NVIDIA Shield"
                )
            )
        }
        val cfg = _uiState.value.config
        if (cfg.demoMode || cfg.accessToken.isBlank()) {
            showFeedback("Lancement de ${app.name} sur NVIDIA Shield")
            return
        }
        viewModelScope.launch {
            // Android TV Remote : lancement d'app via play_media (media_content_type=app, package)
            val playMedia = haApi.callService(
                cfg,
                "media_player",
                "play_media",
                JSONObject()
                    .put("entity_id", cfg.shieldEntityId)
                    .put("media_content_type", "app")
                    .put("media_content_id", shieldAppPackage(app))
            )
            if (playMedia.isFailure) {
                // Repli : ancienne méthode select_source (Cast / TV)
                haApi.callService(
                    cfg,
                    "media_player",
                    "select_source",
                    JSONObject()
                        .put("entity_id", cfg.shieldEntityId)
                        .put("source", app.haSourceName)
                ).onFailure { err ->
                    showFeedback("Erreur HA : ${err.message ?: "échec"}")
                    return@launch
                }
            }
            showFeedback("Lancement de ${app.name} sur NVIDIA Shield")
        }
    }

    private fun shieldAppPackage(app: ShieldApp): String = when (app.id) {
        "netflix" -> "com.netflix.ninja"
        "youtube" -> "com.google.android.youtube.tv"
        "prime" -> "com.amazon.amazonvideo.livingroom"
        "disney" -> "com.disney.disneyplus"
        "plex" -> "com.plexapp.android"
        "canal" -> "com.canal.android.canal"
        "spotify" -> "com.spotify.tv.android"
        "twitch" -> "tv.twitch.android.app"
        else -> app.haSourceName
    }

    fun selectTvInput(input: String) {
        _uiState.update { state ->
            state.copy(media = state.media.copy(selectedInput = input, isTvOn = true))
        }
        callHaServiceIfLive(
            "media_player",
            "select_source",
            JSONObject()
                .put("entity_id", _uiState.value.config.tvEntityId)
                .put("source", input)
        )
        showFeedback("Source TV : $input")
    }

    fun sendShieldRemoteCommand(command: String, label: String) {
        callHaServiceIfLive(
            "remote",
            "send_command",
            JSONObject()
                .put("entity_id", _uiState.value.config.shieldRemoteEntityId)
                .put("command", command)
        )
        showFeedback("Shield : $label")
    }

    private fun callHaServiceIfLive(domain: String, service: String, payload: JSONObject) {
        val cfg = _uiState.value.config
        if (cfg.demoMode || cfg.accessToken.isBlank()) return
        viewModelScope.launch {
            haApi.callService(cfg, domain, service, payload).onFailure { err ->
                showFeedback("Erreur HA : ${err.message ?: "échec"}")
            }
        }
    }
}
