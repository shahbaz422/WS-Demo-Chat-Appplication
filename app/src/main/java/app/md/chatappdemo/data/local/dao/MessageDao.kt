package app.md.chatappdemo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import app.md.chatappdemo.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC")
    fun observeMessages(chatId: Long): Flow<List<MessageEntity>>

    @Insert
    suspend fun insert(message: MessageEntity): Long

    @Query("UPDATE messages SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun clearForChat(chatId: Long)

    @Query("""
        SELECT id FROM messages
        WHERE chatId = :chatId AND content = :content AND timestamp = :timestamp AND status = 'FAILED'
        ORDER BY id DESC LIMIT 1
    """)
    suspend fun findLatestFailedId(
        chatId: Long,
        content: String,
        timestamp: Long
    ): Long?
}
