package com.example.campushub.data

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class AnnouncementViewModel : ViewModel() {

    var announcements = mutableStateOf<List<Announcement>>(emptyList())
        private set

    var isLoading = mutableStateOf(false)
        private set

    var errorMessage = mutableStateOf<String?>(null)
        private set

    var publishMessage = mutableStateOf<String?>(null)
        private set

    var isPublishing = mutableStateOf(false)
        private set

    var editMessage = mutableStateOf<String?>(null)
        private set

    var isEditing = mutableStateOf(false)
        private set

    var deleteMessage = mutableStateOf<String?>(null)
        private set

    var isDeleting = mutableStateOf(false)
        private set

    var loginMessage = mutableStateOf<String?>(null)
        private set

    var isLoggedIn = mutableStateOf(false)
        private set

    var userToken = mutableStateOf<String?>(null)
        private set

    var userId = mutableStateOf<Int?>(null)
        private set

    var userRole = mutableStateOf<String?>(null)
        private set

    var userName = mutableStateOf<String?>(null)
        private set

    var readMessage = mutableStateOf<String?>(null)
        private set

    var isMarkingAsRead = mutableStateOf(false)
        private set

    var announcementReadStatus = mutableStateOf<Int?>(null)
        private set

    private val repository = AnnouncementRepository()

    // LOGOUT

    fun logout() {
        isLoggedIn.value = false
        userToken.value = null
        userId.value = null
        userRole.value = null
        userName.value = null
        loginMessage.value = null
        publishMessage.value = null
        editMessage.value = null
        deleteMessage.value = null
        readMessage.value = null
    }

    fun updateName(name: String) {
        userName.value = name
    }

    // LOGIN

    fun login(email: String, password: String) {
        viewModelScope.launch {
            loginMessage.value = "Logging in..."

            try {
                val response = repository.login(email, password)

                userToken.value = response.token
                userId.value = response.user.id
                userRole.value = response.user.role
                userName.value = response.user.name

                isLoggedIn.value = true

                loginMessage.value = "Welcome ${response.user.name}!"

            } catch (e: Exception) {
                loginMessage.value =
                    "Login failed: ${e.message ?: "Unknown error"}"
            }
        }
    }

    // LOAD ANNOUNCEMENTS

    fun loadAnnouncements(courseId: Int? = null) {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null

            try {
                announcements.value =
                    repository.getAnnouncements(courseId)

            } catch (e: Exception) {
                errorMessage.value =
                    e.message ?: "Failed to load announcements"

            } finally {
                isLoading.value = false
            }
        }
    }

    // CREATE ANNOUNCEMENT

    fun createAnnouncement(
        token: String,
        title: String,
        content: String,
        courseId: Int?,
        createdBy: Int
    ) {
        viewModelScope.launch {
            isPublishing.value = true
            publishMessage.value = null

            try {
                repository.createAnnouncement(
                    token = token,
                    title = title,
                    content = content,
                    courseId = courseId,
                    createdBy = createdBy
                )

                publishMessage.value =
                    "Announcement published successfully!"

                loadAnnouncements()

            } catch (e: Exception) {
                publishMessage.value =
                    "Failed to publish: ${e.message ?: "Unknown error"}"

            } finally {
                isPublishing.value = false
            }
        }
    }

    // UPDATE ANNOUNCEMENT

    fun updateAnnouncement(
        token: String,
        id: Int,
        title: String,
        content: String,
        courseId: Int?
    ) {
        viewModelScope.launch {
            isEditing.value = true
            editMessage.value = null

            try {
                repository.updateAnnouncement(
                    token = token,
                    id = id,
                    title = title,
                    content = content,
                    courseId = courseId
                )

                editMessage.value =
                    "Announcement updated successfully!"

                loadAnnouncements()

            } catch (e: Exception) {
                editMessage.value =
                    "Failed to update: ${e.message ?: "Unknown error"}"

            } finally {
                isEditing.value = false
            }
        }
    }

    // DELETE ANNOUNCEMENT

    fun deleteAnnouncement(token: String, id: Int) {
        viewModelScope.launch {
            isDeleting.value = true
            deleteMessage.value = null

            try {
                repository.deleteAnnouncement(
                    token = token,
                    id = id
                )

                deleteMessage.value =
                    "Announcement deleted successfully!"

                loadAnnouncements()

            } catch (e: Exception) {
                deleteMessage.value =
                    "Failed to delete: ${e.message ?: "Unknown error"}"

            } finally {
                isDeleting.value = false
            }
        }
    }

    // MARK ANNOUNCEMENT AS READ

    fun markAnnouncementAsRead(token: String, id: Int) {
        viewModelScope.launch {
            isMarkingAsRead.value = true
            readMessage.value = null

            try {
                val response =
                    repository.markAnnouncementAsRead(token, id)

                readMessage.value =
                    response.message ?: "Announcement marked as read!"

                announcementReadStatus.value = 1

            } catch (e: Exception) {
                readMessage.value =
                    "Failed to mark as read: ${e.message ?: "Unknown error"}"

            } finally {
                isMarkingAsRead.value = false
            }
        }
    }

    // GET ANNOUNCEMENT READ STATUS

    fun getAnnouncementReadStatus(token: String, id: Int) {
        viewModelScope.launch {
            try {
                val response =
                    repository.getAnnouncementReadStatus(token, id)

                announcementReadStatus.value = response.is_read

            } catch (e: Exception) {
                readMessage.value =
                    "Failed to get read status: ${e.message ?: "Unknown error"}"
            }
        }
    }
}