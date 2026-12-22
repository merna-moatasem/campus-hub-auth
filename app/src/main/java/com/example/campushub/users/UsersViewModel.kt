
package com.example.campushub.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UsersViewModel : ViewModel() {

    private val repository = UsersRepository()

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadUsers(token: String) {
        viewModelScope.launch {
            try {
                val response = repository.getUsers(token)

                _users.value = response.map {
                    User(
                        id = it.id,
                        name = it.fullName,
                        email = it.email,
                        role = it.role
                    )
                }

                _error.value = null

            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load users"
            }
        }
    }

    fun addUser(user: User) {
        _users.value = _users.value + user
    }

    fun deleteUser(id: Int) {
        _users.value = _users.value.filterNot { it.id == id }
    }
}
