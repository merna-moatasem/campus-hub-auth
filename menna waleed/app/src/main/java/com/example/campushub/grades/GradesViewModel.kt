
package com.example.campushub.grades

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class GradesViewModel : ViewModel() {

    private val repository = GradesRepository()

    private val _grades = MutableStateFlow<List<Grade>>(emptyList())
    val grades: StateFlow<List<Grade>> = _grades

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadGrades(token: String) {
        viewModelScope.launch {
            try {
                _grades.value = repository.getGrades(token)
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load grades"
            }
        }
    }
}
