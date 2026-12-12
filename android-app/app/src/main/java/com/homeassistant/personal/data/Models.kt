package com.homeassistant.personal.data

enum class HomeTab(val label: String) {
    OVERVIEW("Accueil"),
    LIGHTS("Éclairage"),
    SHUTTERS("Volets"),
    VACUUM("Aspirateur"),
    WEATHER("Météo"),
    MEDIA("TV & Shield")
}

enum class LightIconType {
    FLOOR_LAMP, TABLE_LAMP, CEILING, STRIP, SPOT, BEDROOM
}

data class HueLight(
    val entityId: String,
    val name: String,
    val room: String,
    val isOn: Boolean,
    val brightnessPct: Int = 100, // 0..100
    val colorTempKelvin: Int = 3000, // 2200..6500
    val accentColorHex: Long = 0xFFF59E0B, // warm amber default
    val iconType: LightIconType = LightIconType.FLOOR_LAMP
)

enum class VacuumStatus(val label: String) {
    DOCKED("Sur la base"),
    CLEANING("Nettoyage en cours"),
    PAUSED("En pause"),
    RETURNING("Retour à la base"),
    IDLE("En attente"),
    ERROR("Erreur")
}

data class VacuumRoom(
    val id: String,
    val name: String,
    val segmentId: Int,
    val isSelected: Boolean = false,
    val colorHex: Long
)

data class VacuumState(
    val entityId: String = "vacuum.roborock",
    val name: String = "Robot Aspirateur",
    val status: VacuumStatus = VacuumStatus.DOCKED,
    val batteryPct: Int = 100,
    val fanSpeed: String = "Standard", // Silencieux, Standard, Turbo, Max
    val waterLevel: String = "Moyen",  // Désactivé, Faible, Moyen, Élevé
    val cleanedAreaSqm: Int = 46,
    val cleaningMinutes: Int = 38,
    val rooms: List<VacuumRoom> = emptyList()
)

data class HourlyForecast(
    val hourLabel: String,
    val tempC: Int,
    val weatherCode: Int,
    val precipMm: Double = 0.0
)

data class DailyForecast(
    val dayLabel: String,
    val weatherCode: Int,
    val conditionLabel: String,
    val minTempC: Int,
    val maxTempC: Int,
    val precipMm: Double = 0.0
)

data class WeatherData(
    val locationName: String = "Ma position",
    val currentTempC: Int = 11,
    val feelsLikeC: Int = 9,
    val conditionLabel: String = "Partiellement nuageux",
    val weatherCode: Int = 2,
    val highTempC: Int = 14,
    val lowTempC: Int = 6,
    val windKmh: Int = 18,
    val humidityPct: Int = 74,
    val uvIndex: Int = 2,
    val hourly: List<HourlyForecast> = emptyList(),
    val daily5Days: List<DailyForecast> = emptyList(),
    val isLiveLocation: Boolean = false,
    val lastUpdated: String = ""
)

data class ShieldApp(
    val id: String,
    val name: String,
    val haSourceName: String,
    val accentHex: Long
)

data class MediaDeviceState(
    val isTvOn: Boolean = true,
    val isShieldOn: Boolean = true,
    val isPlaying: Boolean = true,
    val currentApp: String = "Netflix",
    val mediaTitle: String = "Stranger Things",
    val mediaSubtitle: String = "NVIDIA Shield TV • Salon",
    val volumePct: Int = 24,
    val isMuted: Boolean = false,
    val selectedInput: String = "HDMI 1 (Shield)",
    val availableInputs: List<String> = listOf("HDMI 1 (Shield)", "HDMI 2 (Console)", "HDMI 3 (eARC)", "TV Direct"),
    val apps: List<ShieldApp> = emptyList()
)

data class Shutter(
    val entityId: String,
    val name: String,
    val room: String,
    val positionPct: Int = 100, // 0 = fermé, 100 = ouvert
    val stateLabel: String = "Ouvert" // Ouvert, Fermé, Entrouvert, En mouvement
)

enum class SceneIconType {
    CINEMA, GOODNIGHT, AWAY, MORNING, CUSTOM
}

data class QuickScene(
    val id: String,
    val entityId: String? = null, // scene.* in Home Assistant OS if discovered
    val name: String,
    val subtitle: String,
    val iconType: SceneIconType = SceneIconType.CUSTOM,
    val accentHex: Long = 0xFFF59E0B
)

data class RoomSensor(
    val entityId: String,
    val room: String,
    val tempC: Double,
    val humidityPct: Int? = null
)

data class EnergySummary(
    val currentPowerW: Int = 420,
    val todayKwh: Double = 8.4,
    val tariffLabel: String = "Heures pleines"
)

data class DiscoveredEntities(
    val vacuums: List<String> = emptyList(),
    val mediaPlayers: List<String> = emptyList(),
    val remotes: List<String> = emptyList()
)

enum class WsConnectionState(val label: String) {
    OFFLINE("Hors ligne"),
    CONNECTING("Connexion..."),
    LIVE("Temps réel")
}

data class HaConfig(
    val baseUrl: String = "http://homeassistant.local:8123",
    val externalUrl: String = "",
    val accessToken: String = "",
    val userName: String = "Maison",
    val demoMode: Boolean = true,
    val darkMode: Boolean = false,
    val keepScreenOn: Boolean = false,
    val vacuumEntityId: String = "vacuum.roborock",
    val tvEntityId: String = "media_player.tv_salon",
    val shieldEntityId: String = "media_player.nvidia_shield",
    val shieldRemoteEntityId: String = "remote.nvidia_shield"
)
