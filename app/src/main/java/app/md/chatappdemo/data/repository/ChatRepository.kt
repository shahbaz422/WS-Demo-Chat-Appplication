package app.md.chatappdemo.data.repository

import app.md.chatappdemo.domain.model.Chat
import app.md.chatappdemo.domain.model.ConnectionStatus
import app.md.chatappdemo.domain.model.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {
    val chats: Flow<List<Chat>>
    val status: StateFlow<ConnectionStatus>
    val errors: SharedFlow<String>
    val isOnline: StateFlow<Boolean>


    fun observeMessages(chatId: Long): Flow<List<Message>>
    suspend fun ensureDefaultChat(): Long
    suspend fun sendMessage(chatId: Long, text: String)
    suspend fun retryFailed(chatId: Long)
    suspend fun clearUnread(chatId: Long)
    suspend fun onNetworkChange(isOnline: Boolean)
    suspend fun reconnectSocket()
}
