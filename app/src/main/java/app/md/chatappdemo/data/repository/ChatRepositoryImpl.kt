package app.md.chatappdemo.data.repository

import android.content.Context
import android.util.Log
import app.md.chatappdemo.data.local.dao.ChatDao
import app.md.chatappdemo.data.local.dao.MessageDao
import app.md.chatappdemo.data.local.dao.PendingMessageDao
import app.md.chatappdemo.data.local.entity.ChatEntity
import app.md.chatappdemo.data.local.entity.MessageEntity
import app.md.chatappdemo.data.local.entity.PendingMessageEntity
import app.md.chatappdemo.data.websocket.PieHostWebSocketManager
import app.md.chatappdemo.domain.model.Chat
import app.md.chatappdemo.domain.model.ConnectionStatus
import app.md.chatappdemo.domain.model.Message
import app.md.chatappdemo.domain.util.toDomain
import app.md.chatappdemo.util.Constants
import app.md.chatappdemo.util.NetworkMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val chatDao: ChatDao,
    private val messageDao: MessageDao,
    private val pendingDao: PendingMessageDao,
    private val wsManager: PieHostWebSocketManager,
    private val networkMonitor: NetworkMonitor,
    @ApplicationContext private val context: Context
) : ChatRepository {

    private val prefs = context.getSharedPreferences("chat_prefs", Context.MODE_PRIVATE)

    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val isOnline: StateFlow<Boolean> = networkMonitor.isOnline

    private val _errors = MutableSharedFlow<String>()
    override val errors: SharedFlow<String> = _errors

    override val status: StateFlow<ConnectionStatus> = wsManager.status

    override val chats: Flow<List<Chat>> =
        chatDao.observeChats().map { list -> list.map { it.toDomain() } }

    //private val socketUrl = Constants.SOCKET_URL
    private val socketUrl: String
        get() = prefs.getString("ws_url", Constants.SOCKET_URL) ?: Constants.SOCKET_URL

    init {
        wsManager.connect(socketUrl)
        repoScope.launch {
            wsManager.incomingMessages.collect { onIncomingMessage(it) }
        }
        repoScope.launch {
            networkMonitor.isOnline.collect { online ->
                Log.d("ChatRepository", "network isOnline = $online")
                onNetworkChange(online)
            }
        }
    }

    override suspend fun reconnectSocket() {
        wsManager.connect(socketUrl)
    }

    override fun observeMessages(chatId: Long): Flow<List<Message>> =
        messageDao.observeMessages(chatId).map { list -> list.map { it.toDomain() } }

    override suspend fun ensureDefaultChat(): Long {
        val default = ChatEntity(
            id = 1,
            title = "Support Bot",
            lastMessagePreview = null,
            lastMessageTime = null,
            unreadCount = 0
        )
        return chatDao.insert(default)
    }

    override suspend fun sendMessage(chatId: Long, text: String) {
        val now = System.currentTimeMillis()

        val onlineNow = isOnline.value && status.value is ConnectionStatus.Connected
        Log.d("ChatRepository", "sendMessage onlineNow=$onlineNow status=${status.value}")

        val messageId = messageDao.insert(
            MessageEntity(
                chatId = chatId,
                content = text,
                timestamp = now,
                isIncoming = false,
                status = if (onlineNow) "SENDING" else "FAILED"
            )
        )

        if (onlineNow && wsManager.send(text)) {
            messageDao.updateStatus(messageId, "SENT")
        } else {
            messageDao.updateStatus(messageId, "FAILED")
            pendingDao.insert(
                PendingMessageEntity(
                    chatId = chatId,
                    content = text,
                    timestamp = now
                )
            )
            _errors.emit("You are offline. Message will send when back online.")
        }

        updateChatPreview(chatId, text, now, increaseUnread = false)
    }


    override suspend fun retryFailed(chatId: Long) {
        val pending = pendingDao.getAll().filter { it.chatId == chatId }
        if (pending.isEmpty()) return

        val onlineNow = isOnline.value && status.value is ConnectionStatus.Connected
        if (!onlineNow) {
            _errors.emit("Still offline")
            return
        }

        for (p in pending) {
            val sent = wsManager.send(p.content)
            if (sent) {
                val msgId = messageDao.findLatestFailedId(p.chatId, p.content, p.timestamp)
                if (msgId != null) {
                    messageDao.updateStatus(msgId, "SENT")
                }
                pendingDao.delete(p.id)
            }
        }
    }

    override suspend fun onNetworkChange(isOnline: Boolean) {
        if (!isOnline) {
            return
        }

        wsManager.connect(socketUrl)

        val all = pendingDao.getAll()
        for (p in all) {
            if (wsManager.send(p.content)) {
                val msgId = messageDao.findLatestFailedId(p.chatId, p.content, p.timestamp)
                if (msgId != null) {
                    messageDao.updateStatus(msgId, "SENT")
                }
                pendingDao.delete(p.id)
            }
        }
    }


    private suspend fun onIncomingMessage(text: String) {
        val chatId = ensureDefaultChat()
        val now = System.currentTimeMillis()

        messageDao.insert(
            MessageEntity(
                chatId = chatId,
                content = text,
                timestamp = now,
                isIncoming = true,
                status = "SENT"
            )
        )

        updateChatPreview(chatId, text, now, increaseUnread = true)
    }

    private suspend fun updateChatPreview(
        chatId: Long,
        preview: String,
        time: Long,
        increaseUnread: Boolean
    ) {
        ensureDefaultChat()

        val current = chatDao.getChatById(chatId) ?: ChatEntity(
            id = chatId,
            title = "Support Bot",
            lastMessagePreview = null,
            lastMessageTime = null,
            unreadCount = 0
        )

        val unread = if (increaseUnread) {
            current.unreadCount + 1
        } else {
            current.unreadCount
        }

        chatDao.insert(
            ChatEntity(
                id = chatId,
                title = "Support Bot",
                lastMessagePreview = preview.take(50),
                lastMessageTime = time,
                unreadCount = unread
            )
        )
    }




    override suspend fun clearUnread(chatId: Long) {
        chatDao.clearUnread(chatId)
    }
}
