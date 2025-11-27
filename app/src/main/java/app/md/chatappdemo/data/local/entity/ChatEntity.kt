package app.md.chatappdemo.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val lastMessagePreview: String?,
    val lastMessageTime: Long?,
    val unreadCount: Int
)
