package com.eugene.calculatorappai.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun sendMessage(userInput: String) {
        if (userInput.isBlank()) return

        // Agregar mensaje del usuario
        _messages.update { it + Message("user", userInput) }
        _isLoading.value = true

        viewModelScope.launch {
            val response = ChatRepository.getAIResponse(userInput)
            _isLoading.value = false
            if (response != null) {
                _messages.update { it + Message("assistant", response) }
            } else {
                // Manejar error (podrías agregar un mensaje de error visible)
                _messages.update { it + Message("assistant", "Lo siento, hubo un error.") }
            }
        }
    }
}