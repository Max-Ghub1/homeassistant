package com.homeassistant.personal.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.math.roundToInt

data class ResolvedEndpoint(
    val baseUrl: String,
    val isExternal: Boolean
)

data class HaSnapshot(
    val activeEndpoint: ResolvedEndpoint,
    val lights: List<HueLight>,
    val shutters: List<Shutter>,
    val scenes: List<QuickScene>,
    val roomSensors: List<RoomSensor>,
    val energy: EnergySummary?,
    val discovered: DiscoveredEntities,
    val vacuum: VacuumState?,
    val isTvOn: Boolean?,
    val isShieldOn: Boolean?,
    val shieldApp: String?,
    val shieldTitle: String?,
    val isPlaying: Boolean?,
    val volumePct: Int?,
    val isMuted: Boolean?
)

class HomeAssistantApi {
    private val fastProbeClient = OkHttpClient.Builder()
        .connectTimeout(2500, TimeUnit.MILLISECONDS)
        .readTimeout(3000, TimeUnit.MILLISECONDS)
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    @Volatile
    private var cachedEndpoint: ResolvedEndpoint? = null

    fun invalidateEndpointCache() {
        cachedEndpoint = null
    }

    suspend fun resolveActiveEndpoint(config: HaConfig): ResolvedEndpoint = withContext(Dispatchers.IO) {
        val local = config.baseUrl.trim().trimEnd('/')
        val external = config.externalUrl.trim().trimEnd('/')

        if (external.isBlank()) {
            val ep = ResolvedEndpoint(local, false)
            cachedEndpoint = ep
            return@withContext ep
        }

        // Fast probe on local URL first
        if (local.isNotBlank() && probeUrl(local, config.accessToken)) {
            val ep = ResolvedEndpoint(local, false)
            cachedEndpoint = ep
            return@withContext ep
        }

        // Fallback to external URL
        val ep = ResolvedEndpoint(external, true)
        cachedEndpoint = ep
        ep
    }

    private fun probeUrl(baseUrl: String, token: String): Boolean {
        return try {
            val req = Request.Builder()
                .url("$baseUrl/api/")
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            fastProbeClient.newCall(req).execute().use { it.isSuccessful }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun testConnection(config: HaConfig): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val endpoint = resolveActiveEndpoint(config)
            val url = "${endpoint.baseUrl}/api/"
            val request = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer ${config.accessToken}")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Erreur HTTP ${response.code}: ${response.message}")
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val mode = if (endpoint.isExternal) "Distant" else "Local"
                "${json.optString("message", "API OK")} ($mode)"
            }
        }
    }

    suspend fun fetchStates(config: HaConfig, currentRooms: List<VacuumRoom>): Result<HaSnapshot> =
        withContext(Dispatchers.IO) {
            runCatching {
                val endpoint = resolveActiveEndpoint(config)
                val url = "${endpoint.baseUrl}/api/states"
                val request = Request.Builder()
                    .url(url)
                    .header("Authorization", "Bearer ${config.accessToken}")
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        error("Erreur HTTP ${response.code}: ${response.message}")
                    }
                    val body = response.body?.string().orEmpty()
                    val arr = JSONArray(body)

                    val lights = mutableListOf<HueLight>()
                    val shutters = mutableListOf<Shutter>()
                    val scenes = mutableListOf<QuickScene>()
                    val roomSensors = mutableListOf<RoomSensor>()
                    val discoveredVacuums = mutableListOf<String>()
                    val discoveredMediaPlayers = mutableListOf<String>()
                    val discoveredRemotes = mutableListOf<String>()

                    var currentPowerW: Int? = null
                    var todayKwh: Double? = null
                    var vacuum: VacuumState? = null
                    var isTvOn: Boolean? = null
                    var isShieldOn: Boolean? = null
                    var shieldApp: String? = null
                    var shieldTitle: String? = null
                    var isPlaying: Boolean? = null
                    var volumePct: Int? = null
                    var isMuted: Boolean? = null

                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)
                        val entityId = obj.optString("entity_id")
                        val state = obj.optString("state")
                        val attrs = obj.optJSONObject("attributes") ?: JSONObject()

                        if (entityId.startsWith("vacuum.")) discoveredVacuums.add(entityId)
                        if (entityId.startsWith("media_player.")) discoveredMediaPlayers.add(entityId)
                        if (entityId.startsWith("remote.")) discoveredRemotes.add(entityId)

                        when {
                            entityId.startsWith("light.") && state != "unavailable" -> {
                                val friendlyName = attrs.optString("friendly_name", "")
                                if (!isSegmentLight(entityId, friendlyName)) {
                                    lights.add(parseLight(entityId, state, attrs))
                                }
                            }

                            entityId.startsWith("cover.") && state != "unavailable" -> {
                                shutters.add(parseShutter(entityId, state, attrs))
                            }

                            entityId.startsWith("scene.") && state != "unavailable" -> {
                                val name = attrs.optString("friendly_name", entityId.removePrefix("scene."))
                                scenes.add(
                                    QuickScene(
                                        id = entityId,
                                        entityId = entityId,
                                        name = name,
                                        subtitle = "Scène Home Assistant",
                                        iconType = inferSceneIcon(name),
                                        accentHex = inferSceneColor(name)
                                    )
                                )
                            }

                            entityId.startsWith("sensor.") && state != "unavailable" && state != "unknown" -> {
                                val deviceClass = attrs.optString("device_class")
                                val numVal = state.toDoubleOrNull()
                                if (numVal != null) {
                                    when (deviceClass) {
                                        "temperature" -> {
                                            val friendly = attrs.optString("friendly_name", entityId)
                                            if (roomSensors.size < 6) {
                                                roomSensors.add(
                                                    RoomSensor(
                                                        entityId = entityId,
                                                        room = inferRoomFromName(friendly),
                                                        tempC = (numVal * 10.0).roundToInt() / 10.0
                                                    )
                                                )
                                            }
                                        }
                                        "power" -> {
                                            if (currentPowerW == null) currentPowerW = numVal.roundToInt()
                                        }
                                        "energy" -> {
                                            if (todayKwh == null) todayKwh = (numVal * 10.0).roundToInt() / 10.0
                                        }
                                    }
                                }
                            }

                            entityId == config.vacuumEntityId || (vacuum == null && entityId.startsWith("vacuum.")) -> {
                                vacuum = parseVacuum(entityId, state, attrs, currentRooms)
                            }

                            entityId == config.tvEntityId -> {
                                isTvOn = state != "off" && state != "unavailable" && state != "standby"
                                if (attrs.has("volume_level")) {
                                    volumePct = (attrs.optDouble("volume_level", 0.25) * 100).toInt().coerceIn(0, 100)
                                }
                                if (attrs.has("is_volume_muted")) {
                                    isMuted = attrs.optBoolean("is_volume_muted", false)
                                }
                            }

                            entityId == config.shieldEntityId -> {
                                isShieldOn = state != "off" && state != "unavailable" && state != "standby"
                                isPlaying = state == "playing"
                                shieldApp = attrs.optString("app_name", attrs.optString("source", "")).ifBlank { null }?.let { shieldAppDisplayName(it) }
                                shieldTitle = attrs.optString("media_title", "").ifBlank { null }
                                if (volumePct == null && attrs.has("volume_level")) {
                                    volumePct = (attrs.optDouble("volume_level", 0.25) * 100).toInt().coerceIn(0, 100)
                                }
                                if (isMuted == null && attrs.has("is_volume_muted")) {
                                    isMuted = attrs.optBoolean("is_volume_muted", false)
                                }
                            }
                        }
                    }

                    val energy = if (currentPowerW != null || todayKwh != null) {
                        EnergySummary(
                            currentPowerW = currentPowerW ?: 0,
                            todayKwh = todayKwh ?: 0.0,
                            tariffLabel = "Home Assistant"
                        )
                    } else null

                    HaSnapshot(
                        activeEndpoint = endpoint,
                        lights = lights,
                        shutters = shutters,
                        scenes = scenes,
                        roomSensors = roomSensors,
                        energy = energy,
                        discovered = DiscoveredEntities(
                            vacuums = discoveredVacuums.sorted(),
                            mediaPlayers = discoveredMediaPlayers.sorted(),
                            remotes = discoveredRemotes.sorted()
                        ),
                        vacuum = vacuum,
                        isTvOn = isTvOn,
                        isShieldOn = isShieldOn,
                        shieldApp = shieldApp,
                        shieldTitle = shieldTitle,
                        isPlaying = isPlaying,
                        volumePct = volumePct,
                        isMuted = isMuted
                    )
                }
            }
        }

    suspend fun callService(
        config: HaConfig,
        domain: String,
        service: String,
        payload: JSONObject
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val baseUrl = (cachedEndpoint ?: resolveActiveEndpoint(config)).baseUrl
            val url = "$baseUrl/api/services/$domain/$service"
            val request = Request.Builder()
                .url(url)
                .header("Authorization", "Bearer ${config.accessToken}")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Erreur service $domain.$service (HTTP ${response.code})")
                }
            }
        }
    }

    companion object {
        /** Android TV Remote remonte le nom de package de l'app en cours : on l'affiche avec son nom lisible. */
        fun shieldAppDisplayName(raw: String): String = when (raw) {
            "com.netflix.ninja" -> "Netflix"
            "com.google.android.youtube.tv" -> "YouTube"
            "com.amazon.amazonvideo.livingroom" -> "Prime Video"
            "com.disney.disneyplus" -> "Disney+"
            "com.plexapp.android" -> "Plex"
            "com.canal.android.canal" -> "myCANAL"
            "com.spotify.tv.android" -> "Spotify"
            "tv.twitch.android.app" -> "Twitch"
            else -> raw
        }

        /** Les rubans/bandeaux Hue multi-segments exposent un segment par entité : on ne garde que l'entité principale. */
        fun isSegmentLight(entityId: String, friendlyName: String): Boolean {
            val id = entityId.lowercase()
            val name = friendlyName.lowercase()
            return id.contains("segment") || name.contains("segment")
        }

        fun parseLight(entityId: String, state: String, attrs: JSONObject): HueLight {
            val friendlyName = attrs.optString("friendly_name", entityId.removePrefix("light."))
            val isOn = state == "on"
            val brightnessRaw = attrs.optInt("brightness", if (isOn) 255 else 0)
            val brightnessPct = ((brightnessRaw / 255f) * 100f).toInt().coerceIn(0, 100)
            val kelvin = attrs.optInt("color_temp_kelvin", 3000)
            val rgbArr = attrs.optJSONArray("rgb_color")
            val colorHex = if (rgbArr != null && rgbArr.length() == 3) {
                val r = rgbArr.optInt(0, 245)
                val g = rgbArr.optInt(1, 158)
                val b = rgbArr.optInt(2, 11)
                (0xFFL shl 24) or (r.toLong() shl 16) or (g.toLong() shl 8) or b.toLong()
            } else {
                0xFFF59E0B
            }
            return HueLight(
                entityId = entityId,
                name = friendlyName,
                room = inferRoomFromName(friendlyName),
                isOn = isOn,
                brightnessPct = if (isOn && brightnessPct == 0) 100 else brightnessPct,
                colorTempKelvin = kelvin,
                accentColorHex = colorHex,
                iconType = inferLightIcon(friendlyName)
            )
        }

        fun parseShutter(entityId: String, state: String, attrs: JSONObject): Shutter {
            val friendlyName = attrs.optString("friendly_name", entityId.removePrefix("cover."))
            val pos = if (attrs.has("current_position")) {
                attrs.optInt("current_position", if (state == "open") 100 else 0).coerceIn(0, 100)
            } else {
                if (state == "open") 100 else 0
            }
            val label = when {
                state == "opening" -> "Ouverture..."
                state == "closing" -> "Fermeture..."
                pos >= 98 -> "Ouvert"
                pos <= 2 -> "Fermé"
                else -> "Entrouvert"
            }
            return Shutter(
                entityId = entityId,
                name = friendlyName,
                room = inferRoomFromName(friendlyName),
                positionPct = pos,
                stateLabel = label
            )
        }

        fun parseVacuum(entityId: String, state: String, attrs: JSONObject, rooms: List<VacuumRoom>): VacuumState {
            val vacStatus = when (state.lowercase()) {
                "cleaning" -> VacuumStatus.CLEANING
                "paused" -> VacuumStatus.PAUSED
                "returning" -> VacuumStatus.RETURNING
                "docked" -> VacuumStatus.DOCKED
                "error" -> VacuumStatus.ERROR
                else -> VacuumStatus.IDLE
            }
            return VacuumState(
                entityId = entityId,
                name = attrs.optString("friendly_name", "Robot Aspirateur"),
                status = vacStatus,
                batteryPct = attrs.optInt("battery_level", 100),
                fanSpeed = attrs.optString("fan_speed", "Standard"),
                waterLevel = attrs.optString("mop_intensity", "Moyen"),
                cleanedAreaSqm = attrs.optInt("cleaned_area", 0),
                cleaningMinutes = attrs.optInt("cleaning_time", 0),
                rooms = rooms
            )
        }

        fun inferRoomFromName(name: String): String {
            val lower = name.lowercase()
            return when {
                lower.contains("salon") || lower.contains("canap") || lower.contains("living") || lower.contains("tv") -> "Salon"
                lower.contains("cuisine") || lower.contains("kitchen") -> "Cuisine"
                lower.contains("chambre") || lower.contains("bed") || lower.contains("chevet") -> "Chambre"
                lower.contains("bureau") || lower.contains("office") || lower.contains("desk") -> "Bureau"
                lower.contains("entr") || lower.contains("couloir") || lower.contains("hall") -> "Entrée"
                lower.contains("bain") || lower.contains("bath") -> "Salle de bain"
                else -> "Maison"
            }
        }

        fun inferLightIcon(name: String): LightIconType {
            val lower = name.lowercase()
            return when {
                lower.contains("bandeau") || lower.contains("strip") || lower.contains("play") -> LightIconType.STRIP
                lower.contains("table") || lower.contains("bureau") -> LightIconType.TABLE_LAMP
                lower.contains("chevet") || lower.contains("chambre") -> LightIconType.BEDROOM
                lower.contains("spot") -> LightIconType.SPOT
                lower.contains("plafond") || lower.contains("cuisine") || lower.contains("couloir") -> LightIconType.CEILING
                else -> LightIconType.FLOOR_LAMP
            }
        }

        private fun inferSceneIcon(name: String): SceneIconType {
            val l = name.lowercase()
            return when {
                l.contains("cin") || l.contains("film") || l.contains("tv") -> SceneIconType.CINEMA
                l.contains("nuit") || l.contains("night") || l.contains("dodo") -> SceneIconType.GOODNIGHT
                l.contains("dép") || l.contains("dep") || l.contains("away") || l.contains("absen") -> SceneIconType.AWAY
                l.contains("rév") || l.contains("rev") || l.contains("matin") || l.contains("morn") -> SceneIconType.MORNING
                else -> SceneIconType.CUSTOM
            }
        }

        private fun inferSceneColor(name: String): Long {
            return when (inferSceneIcon(name)) {
                SceneIconType.CINEMA -> 0xFFA855F7
                SceneIconType.GOODNIGHT -> 0xFF6366F1
                SceneIconType.AWAY -> 0xFF10B981
                SceneIconType.MORNING -> 0xFFF59E0B
                SceneIconType.CUSTOM -> 0xFF0EA5E9
            }
        }
    }
}
