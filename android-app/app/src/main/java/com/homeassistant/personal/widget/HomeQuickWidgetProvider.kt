package com.homeassistant.personal.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.Toast
import com.homeassistant.personal.MainActivity
import com.homeassistant.personal.R
import com.homeassistant.personal.data.HomeAssistantApi
import com.homeassistant.personal.data.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject

class HomeQuickWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_LIGHTS_OFF = "com.homeassistant.personal.widget.ACTION_LIGHTS_OFF"
        const val ACTION_SHUTTERS_OPEN = "com.homeassistant.personal.widget.ACTION_SHUTTERS_OPEN"
        const val ACTION_SHUTTERS_CLOSE = "com.homeassistant.personal.widget.ACTION_SHUTTERS_CLOSE"
        const val ACTION_VACUUM_START = "com.homeassistant.personal.widget.ACTION_VACUUM_START"
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) {
            val views = RemoteViews(context.packageName, R.layout.widget_home_quick)

            val launchIntent = Intent(context, MainActivity::class.java)
            val launchPending = PendingIntent.getActivity(
                context, 0, launchIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_title, launchPending)

            views.setOnClickPendingIntent(R.id.btn_lights_off, actionPendingIntent(context, ACTION_LIGHTS_OFF, 1))
            views.setOnClickPendingIntent(R.id.btn_shutters_open, actionPendingIntent(context, ACTION_SHUTTERS_OPEN, 2))
            views.setOnClickPendingIntent(R.id.btn_shutters_close, actionPendingIntent(context, ACTION_SHUTTERS_CLOSE, 3))
            views.setOnClickPendingIntent(R.id.btn_vacuum_start, actionPendingIntent(context, ACTION_VACUUM_START, 4))

            appWidgetManager.updateAppWidget(widgetId, views)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val action = intent.action ?: return
        if (action !in setOf(ACTION_LIGHTS_OFF, ACTION_SHUTTERS_OPEN, ACTION_SHUTTERS_CLOSE, ACTION_VACUUM_START)) {
            return
        }

        val config = PreferencesManager(context).loadConfig()
        val label = when (action) {
            ACTION_LIGHTS_OFF -> "Extinction des lumières"
            ACTION_SHUTTERS_OPEN -> "Ouverture des volets"
            ACTION_SHUTTERS_CLOSE -> "Fermeture des volets"
            ACTION_VACUUM_START -> "Lancement de l'aspirateur"
            else -> ""
        }

        Toast.makeText(context, label, Toast.LENGTH_SHORT).show()

        if (config.demoMode || config.accessToken.isBlank()) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val api = HomeAssistantApi()
                when (action) {
                    ACTION_LIGHTS_OFF -> api.callService(config, "light", "turn_off", JSONObject().put("entity_id", "all"))
                    ACTION_SHUTTERS_OPEN -> api.callService(config, "cover", "open_cover", JSONObject().put("entity_id", "all"))
                    ACTION_SHUTTERS_CLOSE -> api.callService(config, "cover", "close_cover", JSONObject().put("entity_id", "all"))
                    ACTION_VACUUM_START -> api.callService(config, "vacuum", "start", JSONObject().put("entity_id", config.vacuumEntityId))
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun actionPendingIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, HomeQuickWidgetProvider::class.java).apply { this.action = action }
        return PendingIntent.getBroadcast(
            context, reqCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
