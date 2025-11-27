package app.md.chatappdemo.ui.chatdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.md.chatappdemo.data.repository.ChatRepository
import app.md.chatappdemo.domain.model.ConnectionStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatDetailViewModel @Inject constructor(
    private val repository: ChatRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val chatId: Long = savedStateHandle["chatId"] ?: 1L

    val messages = repository.observeMessages(chatId).stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val status: StateFlow<ConnectionStatus> = repository.status
    val isOnline: StateFlow<Boolean> = repository.isOnline

    val input = MutableStateFlow("")

    private val _events = MutableSharedFlow<String>()
    val events: SharedFlow<String> = _events

    init {
        viewModelScope.launch {
            repository.errors.collect { _events.emit(it) }
        }
    }

    fun send() {
        val text = input.value.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            repository.sendMessage(chatId, text)
        }
        input.value = ""
    }

    fun retryFailed() {
        viewModelScope.launch {
            repository.retryFailed(chatId)
        }
    }
}
