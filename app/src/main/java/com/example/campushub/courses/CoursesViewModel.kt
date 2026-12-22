
package com.example.campushub.courses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class CoursesViewModel : ViewModel() {

    private val repository = CoursesRepository()

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadCourses(token: String) {
        viewModelScope.launch {
            try {
                val response = repository.getCourses(token)

                _courses.value = response.map {
                    Course(
                        id = it.id,
                        name = it.courseName,
                        code = it.courseCode,
                        doctorName = it.instructor ?: "Not assigned"
                    )
                }

                _error.value = null

            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load courses"
            }
        }
    }
}
