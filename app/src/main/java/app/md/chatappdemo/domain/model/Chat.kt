package app.md.chatappdemo.domain.model

data class Chat(
    val id: Long,
    val title: String,
    val lastMessagePreview: String?,
    val lastMessageTime: Long?,
    val unreadCount: Int
)
