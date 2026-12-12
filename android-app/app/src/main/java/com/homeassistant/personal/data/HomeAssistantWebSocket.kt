package com.homeassistant.personal.data

import okhttp3.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class HomeAssistantWebSocket(
    private val onStateChanged: (entityId: String, state: String, attributes: JSONObject) -> Unit,
    private val onStatusChanged: (WsConnectionState) -> Unit
) {
    private val client = OkHttpClient.Builder()
        .pingInterval(25, TimeUnit.SECONDS)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var activeUrl: String? = null

    fun connect(baseUrl: String, accessToken: String) {
        if (baseUrl.isBlank() || accessToken.isBlank()) {
            disconnect()
            return
        }
        val wsUrl = baseUrl.trimEnd('/')
            .replaceFirst("https://", "wss://")
            .replaceFirst("http://", "ws://") + "/api/websocket"

        if (wsUrl == activeUrl && webSocket != null) return

        disconnect()
        activeUrl = wsUrl
        onStatusChanged(WsConnectionState.CONNECTING)

        val request = Request.Builder().url(wsUrl).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onMessage(ws: WebSocket, text: String) {
                try {
                    val json = JSONObject(text)
                    when (json.optString("type")) {
                        "auth_required" -> {
                            val authMsg = JSONObject()
                                .put("type", "auth")
                                .put("access_token", accessToken)
                            ws.send(authMsg.toString())
                        }
                        "auth_ok" -> {
                            onStatusChanged(WsConnectionState.LIVE)
                            val subMsg = JSONObject()
                                .put("id", 1)
                                .put("type", "subscribe_events")
                                .put("event_type", "state_changed")
                            ws.send(subMsg.toString())
                        }
                        "auth_invalid" -> {
                            onStatusChanged(WsConnectionState.OFFLINE)
                            ws.close(1000, "Invalid token")
                        }
                        "event" -> {
                            val eventData = json.optJSONObject("event")?.optJSONObject("data") ?: return
                            val entityId = eventData.optString("entity_id")
                            val newState = eventData.optJSONObject("new_state") ?: return
                            val stateStr = newState.optString("state")
                            val attrs = newState.optJSONObject("attributes") ?: JSONObject()
                            if (entityId.isNotBlank()) {
                                onStateChanged(entityId, stateStr, attrs)
                            }
                        }
                    }
                } catch (_: Exception) {
                    // Ignore malformed frame
                }
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                if (webSocket === ws) {
                    webSocket = null
                    activeUrl = null
                    onStatusChanged(WsConnectionState.OFFLINE)
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                if (webSocket === ws) {
                    webSocket = null
                    activeUrl = null
                    onStatusChanged(WsConnectionState.OFFLINE)
                }
            }
        })
    }

    fun disconnect() {
        webSocket?.close(1000, "Closing")
        webSocket = null
        activeUrl = null
        onStatusChanged(WsConnectionState.OFFLINE)
    }
}
