package com.homeassistant.personal.data

object DemoData {
    val lights: List<HueLight> = listOf(
        HueLight(
            entityId = "light.hue_lampe_canape",
            name = "Lampe Canapé",
            room = "Salon",
            isOn = true,
            brightnessPct = 68,
            colorTempKelvin = 2700,
            accentColorHex = 0xFFF59E0B,
            iconType = LightIconType.FLOOR_LAMP
        ),
        HueLight(
            entityId = "light.hue_lampe_table",
            name = "Lampe Table",
            room = "Salon",
            isOn = true,
            brightnessPct = 78,
            colorTempKelvin = 2900,
            accentColorHex = 0xFFFB923C,
            iconType = LightIconType.TABLE_LAMP
        ),
        HueLight(
            entityId = "light.hue_cuisine_plan",
            name = "Cuisine",
            room = "Cuisine",
            isOn = true,
            brightnessPct = 100,
            colorTempKelvin = 3800,
            accentColorHex = 0xFFF59E0B,
            iconType = LightIconType.CEILING
        ),
        HueLight(
            entityId = "light.hue_bandeau_tv",
            name = "Hue Play TV",
            room = "Salon",
            isOn = false,
            brightnessPct = 55,
            colorTempKelvin = 2600,
            accentColorHex = 0xFFA855F7,
            iconType = LightIconType.STRIP
        ),
        HueLight(
            entityId = "light.hue_chambre_chevet",
            name = "Chevet Chambre",
            room = "Chambre",
            isOn = false,
            brightnessPct = 40,
            colorTempKelvin = 2400,
            accentColorHex = 0xFFF59E0B,
            iconType = LightIconType.BEDROOM
        ),
        HueLight(
            entityId = "light.hue_entree_spots",
            name = "Spots Entrée",
            room = "Entrée",
            isOn = false,
            brightnessPct = 80,
            colorTempKelvin = 3400,
            accentColorHex = 0xFFF59E0B,
            iconType = LightIconType.SPOT
        ),
        HueLight(
            entityId = "light.hue_bureau",
            name = "Lampe Bureau",
            room = "Bureau",
            isOn = false,
            brightnessPct = 90,
            colorTempKelvin = 4500,
            accentColorHex = 0xFF38BDF8,
            iconType = LightIconType.TABLE_LAMP
        ),
        HueLight(
            entityId = "light.hue_couloir",
            name = "Couloir",
            room = "Entrée",
            isOn = false,
            brightnessPct = 60,
            colorTempKelvin = 3000,
            accentColorHex = 0xFFF59E0B,
            iconType = LightIconType.CEILING
        )
    )

    val vacuum: VacuumState = VacuumState(
        entityId = "vacuum.roborock",
        name = "Robot Aspirateur",
        status = VacuumStatus.DOCKED,
        batteryPct = 100,
        fanSpeed = "Standard",
        waterLevel = "Moyen",
        cleanedAreaSqm = 48,
        cleaningMinutes = 42,
        rooms = listOf(
            VacuumRoom("salon", "Salon", 16, true, 0xFFB8D4F2),
            VacuumRoom("cuisine", "Cuisine", 17, false, 0xFFF5D49B),
            VacuumRoom("chambre", "Chambre", 18, false, 0xFFF2C2D4),
            VacuumRoom("bureau", "Bureau", 19, false, 0xFFEFE4A8),
            VacuumRoom("couloir", "Couloir", 20, false, 0xFFD5C6F2),
            VacuumRoom("entree", "Entrée", 21, false, 0xFFB8E2C8)
        )
    )

    val weather: WeatherData = WeatherData(
        locationName = "Paris (Démo)",
        currentTempC = 9,
        feelsLikeC = 7,
        conditionLabel = "Partiellement nuageux",
        weatherCode = 2,
        highTempC = 11,
        lowTempC = 6,
        windKmh = 21,
        humidityPct = 82,
        uvIndex = 1,
        hourly = listOf(
            HourlyForecast("Maint.", 9, 2),
            HourlyForecast("16h", 10, 1),
            HourlyForecast("17h", 9, 2),
            HourlyForecast("18h", 9, 3),
            HourlyForecast("19h", 8, 61, 0.8),
            HourlyForecast("20h", 8, 61, 1.2),
            HourlyForecast("21h", 8, 3)
        ),
        daily5Days = listOf(
            DailyForecast("Auj.", 2, "Éclaircies", 6, 11, 0.0),
            DailyForecast("Lun.", 61, "Averses", 8, 15, 6.0),
            DailyForecast("Mar.", 3, "Nuageux", 7, 12, 1.0),
            DailyForecast("Mer.", 63, "Pluie", 5, 10, 14.0),
            DailyForecast("Jeu.", 1, "Ensoleillé", 3, 9, 0.0)
        ),
        isLiveLocation = false,
        lastUpdated = "Données locales"
    )

    val media: MediaDeviceState = MediaDeviceState(
        isTvOn = true,
        isShieldOn = true,
        isPlaying = true,
        currentApp = "Netflix",
        mediaTitle = "En lecture sur Shield",
        mediaSubtitle = "TV Salon • HDMI 1",
        volumePct = 22,
        isMuted = false,
        selectedInput = "HDMI 1 (Shield)",
        apps = listOf(
            ShieldApp("netflix", "Netflix", "Netflix", 0xFFE50914),
            ShieldApp("youtube", "YouTube", "YouTube", 0xFFFF0000),
            ShieldApp("prime", "Prime Video", "Prime Video", 0xFF00A8E1),
            ShieldApp("disney", "Disney+", "Disney+", 0xFF113CCF),
            ShieldApp("plex", "Plex", "Plex", 0xFFE5A00D),
            ShieldApp("canal", "Canal+", "myCANAL", 0xFF18181B),
            ShieldApp("spotify", "Spotify", "Spotify", 0xFF1DB954),
            ShieldApp("twitch", "Twitch", "Twitch", 0xFF9146FF)
        )
    )

    val shutters: List<Shutter> = listOf(
        Shutter(
            entityId = "cover.volet_cuisine_1",
            name = "Volet Cuisine 1",
            room = "Cuisine",
            positionPct = 100,
            stateLabel = "Ouvert"
        ),
        Shutter(
            entityId = "cover.volet_cuisine_2",
            name = "Volet Cuisine 2",
            room = "Cuisine",
            positionPct = 80,
            stateLabel = "Entrouvert"
        ),
        Shutter(
            entityId = "cover.volet_salon_1",
            name = "Volet Salon 1",
            room = "Salon",
            positionPct = 100,
            stateLabel = "Ouvert"
        ),
        Shutter(
            entityId = "cover.volet_salon_2",
            name = "Volet Salon 2",
            room = "Salon",
            positionPct = 50,
            stateLabel = "Entrouvert"
        ),
        Shutter(
            entityId = "cover.volet_chambre",
            name = "Volet Chambre",
            room = "Chambre",
            positionPct = 0,
            stateLabel = "Fermé"
        )
    )

    val scenes: List<QuickScene> = listOf(
        QuickScene(
            id = "cinema",
            name = "Cinéma",
            subtitle = "Tamise salon & Shield",
            iconType = SceneIconType.CINEMA,
            accentHex = 0xFFA855F7
        ),
        QuickScene(
            id = "goodnight",
            name = "Bonne nuit",
            subtitle = "Tout éteindre & fermer",
            iconType = SceneIconType.GOODNIGHT,
            accentHex = 0xFF6366F1
        ),
        QuickScene(
            id = "away",
            name = "Départ",
            subtitle = "Éteindre & aspirateur",
            iconType = SceneIconType.AWAY,
            accentHex = 0xFF10B981
        ),
        QuickScene(
            id = "morning",
            name = "Réveil",
            subtitle = "Ouvrir volets & doux",
            iconType = SceneIconType.MORNING,
            accentHex = 0xFFF59E0B
        )
    )

    val roomSensors: List<RoomSensor> = listOf(
        RoomSensor("sensor.temp_salon", "Salon", 21.4, 48),
        RoomSensor("sensor.temp_cuisine", "Cuisine", 20.8, 52),
        RoomSensor("sensor.temp_chambre", "Chambre", 19.2, 50)
    )

    val energy: EnergySummary = EnergySummary(
        currentPowerW = 420,
        todayKwh = 8.4,
        tariffLabel = "Heures pleines"
    )
}
