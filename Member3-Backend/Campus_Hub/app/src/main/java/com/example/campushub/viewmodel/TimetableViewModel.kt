
package com.example.campushub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.model.TimetableEntity
import com.example.campushub.data.repository.TimetableRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TimetableViewModel(
    private val repository: TimetableRepository
) : ViewModel() {

    private val _timetable =
        MutableStateFlow<List<TimetableEntity>>(emptyList())

    val timetable: StateFlow<List<TimetableEntity>> = _timetable

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadLocalTimetable() {
        viewModelScope.launch {
            repository.getLocalTimetable().collect {
                _timetable.value = it
            }
        }
    }

    fun refreshTimetable(token: String) {
        viewModelScope.launch {
            val result = repository.refreshTimetable(token)

            result.onSuccess {
                _timetable.value = it
                _error.value = null
            }

            result.onFailure {
                _error.value = it.message
            }
        }
    }
}
