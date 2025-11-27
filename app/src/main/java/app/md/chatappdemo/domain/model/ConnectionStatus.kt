package app.md.chatappdemo.domain.model

sealed class ConnectionStatus {
    data object Connecting : ConnectionStatus()
    data object Connected : ConnectionStatus()
    data object Disconnected : ConnectionStatus()
    data class Error(val message: String) : ConnectionStatus()
}
