package app.md.chatappdemo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import app.md.chatappdemo.data.local.entity.PendingMessageEntity

@Dao
interface PendingMessageDao {
    @Query("SELECT * FROM pending_messages")
    suspend fun getAll(): List<PendingMessageEntity>

    @Insert
    suspend fun insert(pending: PendingMessageEntity): Long

    @Query("DELETE FROM pending_messages WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM pending_messages")
    suspend fun clearAll()
}
