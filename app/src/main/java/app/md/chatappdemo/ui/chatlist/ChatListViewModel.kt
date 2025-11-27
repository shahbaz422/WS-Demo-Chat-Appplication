package app.md.chatappdemo.ui.chatlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.md.chatappdemo.data.repository.ChatRepository
import app.md.chatappdemo.domain.model.ConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val repository: ChatRepository
) : ViewModel() {

    val isOnline: StateFlow<Boolean> = repository.isOnline

    val chats = repository.chats.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val status: StateFlow<ConnectionStatus> = repository.status

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events

    init {
        viewModelScope.launch {
            repository.errors.collect { _events.emit(it) }
        }
        viewModelScope.launch {
            repository.ensureDefaultChat()
            chats.value
        }
    }

    fun onChatOpened(chatId: Long) {
        viewModelScope.launch {
            repository.clearUnread(chatId)
        }
    }

    suspend fun reconnectSocket() {
        repository.reconnectSocket()
    }
}
