package com.example.campushub.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {

    private val repository = AdminRepository()

    private val _students = MutableStateFlow(0)
    val students: StateFlow<Int> = _students

    private val _doctors = MutableStateFlow(0)
    val doctors: StateFlow<Int> = _doctors

    private val _courses = MutableStateFlow(0)
    val courses: StateFlow<Int> = _courses

    private val _grades = MutableStateFlow(0)
    val grades: StateFlow<Int> = _grades

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadStatistics(token: String) {
        viewModelScope.launch {
            try {
                val result = repository.getStatistics(token)

                _students.value = result.totalStudents
                _doctors.value = result.totalInstructors
                _courses.value = result.totalCourses
                _grades.value = result.totalGrades

                _error.value = null

            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load statistics"
            }
        }
    }
}