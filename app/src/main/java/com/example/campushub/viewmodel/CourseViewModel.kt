package com.example.campushub.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campushub.data.model.Course
import com.example.campushub.data.repository.CourseRepository
import kotlinx.coroutines.launch

class CourseViewModel : ViewModel() {

    private val repository = CourseRepository()

    var courses = mutableStateOf<List<Course>>(emptyList())
        private set

    var isLoading = mutableStateOf(true)
        private set

    var error = mutableStateOf<String?>(null)
        private set

    init {
        loadCourses()
    }

    private fun loadCourses() {
        viewModelScope.launch {
            try {
                isLoading.value = true
                error.value = null
                courses.value = repository.getCourses()
            } catch (e: Exception) {
                e.printStackTrace()
                error.value = "Failed to load courses: ${e.message}"
            }
            finally {
                isLoading.value = false
            }
        }
    }
}