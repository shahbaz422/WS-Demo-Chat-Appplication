package app.md.chatappdemo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import app.md.chatappdemo.data.local.dao.ChatDao
import app.md.chatappdemo.data.local.dao.MessageDao
import app.md.chatappdemo.data.local.dao.PendingMessageDao
import app.md.chatappdemo.data.local.entity.ChatEntity
import app.md.chatappdemo.data.local.entity.MessageEntity
import app.md.chatappdemo.data.local.entity.PendingMessageEntity

@Database(
    entities = [ChatEntity::class, MessageEntity::class, PendingMessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun messageDao(): MessageDao
    abstract fun pendingMessageDao(): PendingMessageDao
}
