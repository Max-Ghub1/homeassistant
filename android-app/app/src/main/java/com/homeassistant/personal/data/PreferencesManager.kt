package com.homeassistant.personal.data

import android.content.Context

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences("ha_personal_prefs", Context.MODE_PRIVATE)

    fun loadConfig(): HaConfig {
        return HaConfig(
            baseUrl = prefs.getString("base_url", "http://homeassistant.local:8123") ?: "http://homeassistant.local:8123",
            externalUrl = prefs.getString("external_url", "") ?: "",
            accessToken = prefs.getString("access_token", "") ?: "",
            userName = prefs.getString("user_name", "Maison") ?: "Maison",
            demoMode = prefs.getBoolean("demo_mode", true),
            darkMode = prefs.getBoolean("dark_mode", false),
            keepScreenOn = prefs.getBoolean("keep_screen_on", false),
            vacuumEntityId = prefs.getString("vacuum_entity", "vacuum.roborock") ?: "vacuum.roborock",
            tvEntityId = prefs.getString("tv_entity", "media_player.tv_salon") ?: "media_player.tv_salon",
            shieldEntityId = prefs.getString("shield_entity", "media_player.nvidia_shield") ?: "media_player.nvidia_shield",
            shieldRemoteEntityId = prefs.getString("shield_remote_entity", "remote.nvidia_shield") ?: "remote.nvidia_shield"
        )
    }

    fun saveConfig(config: HaConfig) {
        prefs.edit()
            .putString("base_url", config.baseUrl.trim().trimEnd('/'))
            .putString("external_url", config.externalUrl.trim().trimEnd('/'))
            .putString("access_token", config.accessToken.trim())
            .putString("user_name", config.userName.trim().ifEmpty { "Maison" })
            .putBoolean("demo_mode", config.demoMode)
            .putBoolean("dark_mode", config.darkMode)
            .putBoolean("keep_screen_on", config.keepScreenOn)
            .putString("vacuum_entity", config.vacuumEntityId.trim())
            .putString("tv_entity", config.tvEntityId.trim())
            .putString("shield_entity", config.shieldEntityId.trim())
            .putString("shield_remote_entity", config.shieldRemoteEntityId.trim())
            .apply()
    }
}
