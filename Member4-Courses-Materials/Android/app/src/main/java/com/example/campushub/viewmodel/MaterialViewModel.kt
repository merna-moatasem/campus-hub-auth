package com.example.campushub.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.mutableStateOf
import com.example.campushub.data.model.Material
import com.example.campushub.data.repository.MaterialRepository
import kotlinx.coroutines.launch

class MaterialViewModel : ViewModel() {

    private val repository = MaterialRepository()

    var materials = mutableStateOf<List<Material>>(emptyList())
        private set

    fun loadMaterials(courseId: Int) {
        viewModelScope.launch {
            try {
                materials.value = repository.getMaterials(courseId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}