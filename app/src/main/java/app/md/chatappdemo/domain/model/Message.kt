package app.md.chatappdemo.domain.model

data class Message(
    val id: Long,
    val chatId: Long,
    val content: String,
    val timestamp: Long,
    val isIncoming: Boolean,
    val status: String
)
