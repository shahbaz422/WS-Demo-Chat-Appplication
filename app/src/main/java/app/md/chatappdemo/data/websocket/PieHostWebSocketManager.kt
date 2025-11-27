package app.md.chatappdemo.data.websocket

import android.util.Log
import app.md.chatappdemo.domain.model.ConnectionStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PieHostWebSocketManager @Inject constructor(
    private val client: OkHttpClient
) {

    private var webSocket: WebSocket? = null
    private var isConnecting: Boolean = false

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _incomingMessages = MutableSharedFlow<String>()
    val incomingMessages: SharedFlow<String> = _incomingMessages

    private val _status = MutableStateFlow<ConnectionStatus>(ConnectionStatus.Disconnected)
    val status: StateFlow<ConnectionStatus> = _status

    fun connect(url: String) {
        try {
            if (webSocket != null || isConnecting) return

            isConnecting = true
            _status.value = ConnectionStatus.Connecting

            val request = Request.Builder().url(url).build()
            webSocket = client.newWebSocket(request, object : WebSocketListener() {

                override fun onOpen(ws: WebSocket, response: Response) {
                    Log.d("WS", "onOpen")
                    isConnecting = false
                    _status.value = ConnectionStatus.Connected
                }

                override fun onMessage(ws: WebSocket, text: String) {
                    Log.d("WS", "onMessage: $text")
                    scope.launch { _incomingMessages.emit(text) }
                }

                override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                    Log.d("WS", "onClosing: $code $reason")
                    isConnecting = false
                    webSocket = null
                    _status.value = ConnectionStatus.Disconnected
                }

                override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                    Log.d("WS", "onClosed: $code $reason")
                    isConnecting = false
                    webSocket = null
                    _status.value = ConnectionStatus.Disconnected
                }

                override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                    Log.e("WS", "onFailure", t)
                    isConnecting = false
                    webSocket = null
                    _status.value = ConnectionStatus.Error(t.message ?: "WebSocket error")
                }
            })
        } catch (e: Exception) {
            e.printStackTrace()
            isConnecting = false
            webSocket = null
            _status.value = ConnectionStatus.Error("WebSocket error")
        }

    }

    //will implement later to disconnect on button clikc
    fun disconnect() {
        webSocket?.close(1000, "Closing")
        webSocket = null
        isConnecting = false
        _status.value = ConnectionStatus.Disconnected
    }

    fun send(text: String): Boolean {
        val ok = webSocket?.send(text) ?: false
        Log.d("WS", "send('$text') -> $ok")
        return ok
    }
}
