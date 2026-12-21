
package com.example.campushub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.model.Event
import com.example.campushub.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EventViewModel(
    private val repository: EventRepository
) : ViewModel() {

    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _created = MutableStateFlow(false)
    val created: StateFlow<Boolean> = _created

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun loadEvents() {
        viewModelScope.launch {
            _isLoading.value = true

            val result = repository.getEvents()

            result.onSuccess {
                _events.value = it
                _error.value = null
            }

            result.onFailure {
                _error.value = it.message
            }

            _isLoading.value = false
        }
    }

    fun createEvent(
        token: String,
        title: String,
        description: String,
        eventDate: String,
        location: String
    ) {
        viewModelScope.launch {
            _created.value = false
            _error.value = null
            _isLoading.value = true

            val result = repository.createEvent(
                token,
                title,
                description,
                eventDate,
                location
            )

            result.onSuccess {
                _created.value = true
                loadEvents()
            }

            result.onFailure {
                _error.value = it.message
            }

            _isLoading.value = false
        }
    }

    fun rsvpEvent(
        token: String,
        eventId: Int,
        status: String
    ) {
        viewModelScope.launch {
            val result = repository.rsvpEvent(
                token = token,
                eventId = eventId,
                status = status
            )

            result.onSuccess {
                _error.value = null
                loadEvents()
            }

            result.onFailure {
                _error.value = it.message
            }
        }
    }
}
