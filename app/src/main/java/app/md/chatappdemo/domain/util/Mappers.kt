package app.md.chatappdemo.domain.util

import app.md.chatappdemo.data.local.entity.ChatEntity
import app.md.chatappdemo.data.local.entity.MessageEntity
import app.md.chatappdemo.domain.model.Chat
import app.md.chatappdemo.domain.model.Message


fun ChatEntity.toDomain() = Chat(id, title, lastMessagePreview, lastMessageTime, unreadCount)

fun MessageEntity.toDomain() = Message(id, chatId, content, timestamp, isIncoming, status)

