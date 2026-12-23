package com.vknxworks.frigatectrl.data

import android.os.Handler
import android.os.Looper
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject

/**
 * Frigate's websocket (/ws) — the same channel the web UI uses.
 *  - PTZ: topic "<camera>/ptz", payload MOVE_UP/DOWN/LEFT/RIGHT, ZOOM_IN/OUT, FOCUS_IN/OUT, STOP, preset_<name>
 *  - Toggles: "<camera>/<feature>/set" ON|OFF; Frigate answers on "<camera>/<feature>/state"
 *  - Sending "onConnect" makes Frigate publish "camera_activity" with every camera's current settings.
 * Incoming messages are delivered on the main thread to [onMessage].
 */
class FrigateSocket(private val api: FrigateApi) {
    @Volatile private var ws: WebSocket? = null
    @Volatile var connected = false
        private set
    private val main = Handler(Looper.getMainLooper())
    private val pending = mutableListOf<String>()

    var onMessage: ((topic: String, payload: String) -> Unit)? = null
    /** The connection failed or the server closed it (on the main thread). */
    var onDisconnected: (() -> Unit)? = null

    @Synchronized
    fun connect() {
        if (ws != null) return
        val req = Request.Builder().url(api.wsUrl("/ws")).build()
        ws = api.wsHttp.newWebSocket(req, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (!mine(webSocket)) return
                connected = true
                synchronized(pending) { pending.forEach { webSocket.send(it) }; pending.clear() }
            }
            override fun onMessage(webSocket: WebSocket, text: String) {
                if (!mine(webSocket)) return
                val o = try { JSONObject(text) } catch (_: Exception) { return }
                val topic = o.optString("topic")
                val payload = o.opt("payload")?.toString().orEmpty()
                main.post { onMessage?.invoke(topic, payload) }
            }
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                if (!drop(webSocket)) return
                main.post { onDisconnected?.invoke() }
            }
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (!drop(webSocket)) return
                main.post { onDisconnected?.invoke() }
            }
        })
    }

    /** [s] is still the connection in use, not one that was closed and replaced since. */
    @Synchronized
    private fun mine(s: WebSocket) = ws === s

    /** Forgets [s] when it is the connection in use. */
    @Synchronized
    private fun drop(s: WebSocket): Boolean {
        if (ws !== s) return false
        connected = false
        ws = null
        return true
    }

    fun publish(topic: String, payload: String) {
        val msg = JSONObject().put("topic", topic).put("payload", payload).put("retain", false).toString()
        val sock = ws
        if (sock != null && connected) sock.send(msg)
        else {
            synchronized(pending) { pending += msg }
            connect()
        }
    }

    fun send(camera: String, ptzCommand: String) = publish("$camera/ptz", ptzCommand)

    /** Ask Frigate for the current per-camera settings (answered as "camera_activity"). */
    fun requestState() = publish("onConnect", "")

    @Synchronized
    fun close() {
        ws?.close(1000, null)
        ws = null
        connected = false
        synchronized(pending) { pending.clear() }
    }
}
