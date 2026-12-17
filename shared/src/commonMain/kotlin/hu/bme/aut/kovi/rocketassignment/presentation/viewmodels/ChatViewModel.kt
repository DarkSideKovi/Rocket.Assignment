package hu.bme.aut.kovi.rocketassignment.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatRepository
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatSocket
import hu.bme.aut.kovi.rocketassignment.domain.repository.ChatSocketSignal
import hu.bme.aut.kovi.rocketassignment.presentation.state.ChatUiState
import hu.bme.aut.kovi.rocketassignment.domain.DataResult
import hu.bme.aut.kovi.rocketassignment.domain.manager.SessionManager
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatEvent
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatMessage
import hu.bme.aut.kovi.rocketassignment.domain.models.ChatPartner
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val chatRepository: ChatRepository,
    private val chatSocket: ChatSocket,
    private val sessionManager: SessionManager
) : ViewModel() {
    private var socketJob: Job? = null
    private var connectedUserId: String? = null
    private val _state = MutableStateFlow(ChatUiState())
    val uiState = _state.asStateFlow()

    fun loadPartnerListForLoggedInUser() {
        val loggedInUserId = sessionManager.loggedInUserId.value
        if (loggedInUserId != null)
            loadPartnerList(loggedInUserId)
    }

    fun loadPartnerList(userId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            when(val res = chatRepository.getPartners(userId)) {
                is DataResult.Loading -> _state.update { it.copy(isLoading = true) }
                is DataResult.Error -> _state.update { it.copy(isLoading = false, error = res.message) }
                is DataResult.Success -> _state.update {
                    it.copy(isLoading = false, error = null, inboxPartners = res.data)
                }
            }
        }
    }

    fun selectPartner(partnerId: String?) {
        viewModelScope.launch {
            if(_state.value.inboxPartners.isEmpty()) return@launch

            if(partnerId != null) {
                _state.update { currentState ->

                    val updatedPartners = currentState.inboxPartners.map { inboxItem ->
                        if (inboxItem.partner.id == partnerId) {
                            inboxItem.copy(unreadCount = 0)
                        } else inboxItem
                    }

                    val selPartner = updatedPartners.find { it.partner.id == partnerId }

                    currentState.copy(
                        isLoading = false,
                        messages = emptyList(),
                        inboxPartners = updatedPartners,
                        selectedPartner = selPartner
                    )
                }
            } else {
                _state.update { it.copy(isLoading = false, messages = emptyList(), selectedPartner = null) }
            }

        }
    }

    fun loadMessagesBetween(authorId: String, recipientId: String) {
        viewModelScope.launch {
            _state.update { it.copy(isMessagesLoading = true) }
            when (val res = chatRepository.getMessages(authorId, recipientId)) {
                is DataResult.Loading -> _state.update { it.copy(isMessagesLoading = true) }
                is DataResult.Error -> _state.update { it.copy(isMessagesLoading = false, error = res.message) }
                is DataResult.Success -> {
                    _state.update { it.copy(isMessagesLoading = false, error = null, messages = res.data) }
                }
            }
        }
    }

    fun sendMessage(authorId: String, recipientId: String, message: ChatMessage) {
        viewModelScope.launch {
            _state.update { it.copy(isSending = true) }
            val res = chatRepository.sendMessage(authorId, recipientId, message)
            _state.update { current ->
                val messages = if (current.messages.any { it.id == message.id }) {
                    current.messages
                } else {
                    current.messages + message
                }
                current.copy(isSending = false, messages = messages)
            }
            if (res is DataResult.Success) {
                refreshPartnerList(authorId)
            }
        }
    }

    fun connect(userId: String) {
        if (socketJob?.isActive == true && connectedUserId == userId) return
        socketJob?.cancel()
        connectedUserId = userId
        socketJob = viewModelScope.launch {
            chatSocket.connect(userId).collect { signal ->
                when (signal) {
                    ChatSocketSignal.Connected -> onSocketConnected(userId)
                    is ChatSocketSignal.Event -> onChatEvent(userId, signal.event)
                }
            }
        }
    }

    private suspend fun onSocketConnected(userId: String) {
        val partnerId = _state.value.selectedPartner?.partner?.id
        if (partnerId != null) reloadOpenThread(userId, partnerId)
        refreshPartnerList(userId)
    }

    private suspend fun reloadOpenThread(authorId: String, partnerId: String) {
        when (val res = chatRepository.getMessages(authorId, partnerId)) {
            is DataResult.Loading -> Unit
            is DataResult.Error -> _state.update { it.copy(isMessagesLoading = false, error = res.message) }
            is DataResult.Success -> _state.update {
                it.copy(isMessagesLoading = false, error = null, messages = res.data)
            }
        }
    }

    private fun onChatEvent(userId: String, event: ChatEvent) {
        when (event) {
            is ChatEvent.Message -> onIncomingMessage(userId, event.message)
            is ChatEvent.Read -> onMessagesRead(userId, event)
        }
    }

    private fun onIncomingMessage(userId: String, message: ChatMessage) {
        val state = _state.value
        if (state.messages.any { it.id == message.id }) return

        val openPartnerId = state.selectedPartner?.partner?.id
        val messagePartnerId = if (message.senderId == userId) message.receiverId else message.senderId
        val threadOpen = openPartnerId == messagePartnerId

        if (threadOpen) {
            _state.update { current ->
                if (current.messages.any { it.id == message.id }) current
                else current.copy(
                    messages = current.messages + message,
                    inboxPartners = current.inboxPartners.withLatest(messagePartnerId, message, clearUnread = true),
                    selectedPartner = current.selectedPartner?.withLatest(messagePartnerId, message, clearUnread = true)
                )
            }
            viewModelScope.launch {
                chatRepository.markIncomingRead(userId, messagePartnerId)
            }
            return
        }

        if (state.inboxPartners.none { it.partner.id == messagePartnerId }) {
            viewModelScope.launch { refreshPartnerList(userId) }
            return
        }

        val incrementUnread = message.receiverId == userId
        _state.update { current ->
            current.copy(
                inboxPartners = current.inboxPartners.withLatest(messagePartnerId, message, incrementUnread)
            )
        }
    }

    private fun onMessagesRead(userId: String, event: ChatEvent.Read) {
        if (event.readerId != userId) return
        _state.update { current ->
            current.copy(
                inboxPartners = current.inboxPartners.map { partner ->
                    if (partner.partner.id == event.partnerId) partner.copy(unreadCount = 0) else partner
                },
                selectedPartner = current.selectedPartner?.let { selected ->
                    if (selected.partner.id == event.partnerId) selected.copy(unreadCount = 0) else selected
                }
            )
        }
    }

    private suspend fun refreshPartnerList(userId: String) {
        when (val res = chatRepository.getPartners(userId)) {
            is DataResult.Success -> _state.update {
                it.copy(inboxPartners = res.data, error = null)
            }
            is DataResult.Error -> _state.update { it.copy(error = res.message) }
            is DataResult.Loading -> Unit
        }
    }
}

private fun List<ChatPartner>.withLatest(
    partnerId: String,
    message: ChatMessage,
    incrementUnread: Boolean = false,
    clearUnread: Boolean = false
): List<ChatPartner> = map { partner ->
    if (partner.partner.id == partnerId) {
        partner.withLatest(partnerId, message, incrementUnread, clearUnread)
    } else {
        partner
    }
}

private fun ChatPartner.withLatest(
    partnerId: String,
    message: ChatMessage,
    incrementUnread: Boolean = false,
    clearUnread: Boolean = false
): ChatPartner {
    if (partner.id != partnerId) return this
    val unread = when {
        clearUnread -> 0
        incrementUnread -> unreadCount + 1
        else -> unreadCount
    }
    return copy(lastMessage = message, unreadCount = unread)
}