package app.md.chatappdemo.di

import android.content.Context
import androidx.room.Room
import app.md.chatappdemo.data.local.AppDatabase
import app.md.chatappdemo.data.local.dao.ChatDao
import app.md.chatappdemo.data.local.dao.MessageDao
import app.md.chatappdemo.data.local.dao.PendingMessageDao
import app.md.chatappdemo.data.repository.ChatRepository
import app.md.chatappdemo.data.repository.ChatRepositoryImpl
import app.md.chatappdemo.data.websocket.PieHostWebSocketManager
import app.md.chatappdemo.util.NetworkMonitor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "chat_db").build()

    @Provides fun provideChatDao(db: AppDatabase): ChatDao = db.chatDao()


    @Provides fun provideMessageDao(db: AppDatabase): MessageDao = db.messageDao()
    @Provides fun providePendingDao(db: AppDatabase): PendingMessageDao = db.pendingMessageDao()

    @Provides
    @Singleton
    fun provideRepository(
        chatDao: ChatDao,
        messageDao: MessageDao,
        pendingDao: PendingMessageDao,
        ws: PieHostWebSocketManager,
        monitor: NetworkMonitor,
        @ApplicationContext context: Context
    ): ChatRepository = ChatRepositoryImpl(chatDao, messageDao, pendingDao, ws, monitor, context)
}
