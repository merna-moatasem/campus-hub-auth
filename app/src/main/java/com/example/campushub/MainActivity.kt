package com.example.campushub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.campushub.ui.theme.CampusHubTheme
import com.example.campushub.data.AnnouncementViewModel
import com.example.campushub.data.Announcement

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            CampusHubTheme {
                var showSplash by remember { mutableStateOf(true) }
                LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(1500)
                    showSplash = false
                }
                if (showSplash) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        com.example.campushub.auth.SplashScreen()
                    }
                } else Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {

    val viewModel: AnnouncementViewModel = viewModel()

    var showCourses by remember { mutableStateOf(false) }

    if (showCourses) {
        androidx.activity.compose.BackHandler { showCourses = false }
        Column(modifier = modifier) {
            TextButton(onClick = { showCourses = false }) { Text("Back to Announcements") }
            CoursesScreen()
        }
        return
    }

    var showEvents by remember { mutableStateOf(false) }

    if (showEvents) {
        com.example.campushub.events.EventsSection(
            token = viewModel.userToken.value.orEmpty(),
            userId = viewModel.userId.value ?: 0,
            role = viewModel.userRole.value,
            onExit = { showEvents = false },
            modifier = modifier
        )
        return
    }

    var showGrades by remember { mutableStateOf(false) }
    var showAdmin by remember { mutableStateOf(false) }

    if (showGrades) {
        androidx.activity.compose.BackHandler { showGrades = false }
        androidx.compose.foundation.layout.Box(modifier = modifier) {
            com.example.campushub.grades.GradesScreen(
                onBack = { showGrades = false },
                token = viewModel.userToken.value.orEmpty(),
                viewModel = androidx.lifecycle.viewmodel.compose.viewModel<com.example.campushub.grades.GradesViewModel>(
                    key = viewModel.userToken.value
                )
            )
        }
        return
    }

    if (showAdmin) {
        androidx.activity.compose.BackHandler { showAdmin = false }
        Column(modifier = modifier) {
            TextButton(onClick = { showAdmin = false }) { Text("Back to Announcements") }
            com.example.campushub.navigation.AppNavigation(viewModel.userToken.value.orEmpty())
        }
        return
    }

    var showRegister by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }

    if (showRegister) {
        com.example.campushub.auth.RegisterRoute(
            onDone = { showRegister = false },
            modifier = modifier
        )
        return
    }

    if (showProfile) {
        com.example.campushub.auth.ProfileRoute(
            token = viewModel.userToken.value.orEmpty(),
            onBack = { showProfile = false },
            onLogout = {
                showProfile = false
                viewModel.logout()
            },
            onNameChanged = { viewModel.updateName(it) },
            modifier = modifier
        )
        return
    }

    val loginEmail = remember { mutableStateOf("") }
    val loginPassword = remember { mutableStateOf("") }

    val announcementTitle = remember { mutableStateOf("") }
    val announcementContent = remember { mutableStateOf("") }

    val showCreateAnnouncement = remember { mutableStateOf(false) }

    val selectedAnnouncement =
        remember { mutableStateOf<Announcement?>(null) }

    val editingAnnouncement =
        remember { mutableStateOf<Announcement?>(null) }

    val editTitle = remember { mutableStateOf("") }
    val editContent = remember { mutableStateOf("") }

    val deletingAnnouncement =
        remember { mutableStateOf<Announcement?>(null) }

    var expanded by remember { mutableStateOf(false) }
    var selectedCourseId by remember { mutableStateOf<Int?>(null) }
    var selectedCourseName by remember { mutableStateOf("All Courses") }

    LaunchedEffect(Unit) {
        viewModel.loadAnnouncements()
    }

    Column(
        modifier = modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        if (!viewModel.isLoggedIn.value) {

            Text(
                "Campus Hub Login",
                style = MaterialTheme.typography.headlineSmall
            )

            TextField(
                value = loginEmail.value,
                onValueChange = { loginEmail.value = it },
                label = { Text("Email") }
            )

            TextField(
                value = loginPassword.value,
                onValueChange = { loginPassword.value = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation()
            )

            Button(
                onClick = {
                    viewModel.login(
                        loginEmail.value,
                        loginPassword.value
                    )
                },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Login")
            }

            TextButton(onClick = { showRegister = true }) {
                Text("Create New Account")
            }

            if (viewModel.loginMessage.value != null) {
                Text(viewModel.loginMessage.value!!)
            }

        } else {

            Text(
                "University Announcements 📢",
                style = MaterialTheme.typography.headlineSmall
            )

            Text("Welcome ${viewModel.userName.value ?: ""}")

            Text("Role: ${viewModel.userRole.value ?: ""}")

            androidx.compose.foundation.layout.Row {
                TextButton(onClick = { showProfile = true }) { Text("Profile") }
                TextButton(onClick = { viewModel.logout() }) { Text("Logout") }
            }

            Button(onClick = { showCourses = true }) {
                Text("My Courses")
            }

            Button(onClick = { showEvents = true }) {
                Text("Events & Timetable")
            }

            Button(onClick = { showGrades = true }) {
                Text("Grades")
            }

            if (viewModel.userRole.value == "Admin") {
                Button(onClick = { showAdmin = true }) {
                    Text("Admin Panel")
                }
            }

            // COURSE FILTER

            Text(
                "Filter by Course",
                modifier = Modifier.padding(top = 16.dp)
            )

            Button(
                onClick = { expanded = true }
            ) {
                Text(selectedCourseName)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {

                DropdownMenuItem(
                    text = { Text("All Courses") },
                    onClick = {
                        selectedCourseId = null
                        selectedCourseName = "All Courses"
                        expanded = false
                        viewModel.loadAnnouncements(null)
                    }
                )

                DropdownMenuItem(
                    text = { Text("Computer Science") },
                    onClick = {
                        selectedCourseId = 1
                        selectedCourseName = "Computer Science"
                        expanded = false
                        viewModel.loadAnnouncements(1)
                    }
                )

                DropdownMenuItem(
                    text = { Text("Database") },
                    onClick = {
                        selectedCourseId = 2
                        selectedCourseName = "Database"
                        expanded = false
                        viewModel.loadAnnouncements(2)
                    }
                )

                DropdownMenuItem(
                    text = { Text("Mobile Application") },
                    onClick = {
                        selectedCourseId = 3
                        selectedCourseName = "Mobile Application"
                        expanded = false
                        viewModel.loadAnnouncements(3)
                    }
                )
            }

            // ANNOUNCEMENTS LIST

            if (viewModel.isLoading.value) {
                Text("Loading announcements...")
            }

            if (viewModel.errorMessage.value != null) {
                Text("Error: ${viewModel.errorMessage.value}")
            }

            viewModel.announcements.value.forEach { announcement ->

                Card(
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            "📢 ${announcement.title}",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text(
                            announcement.content,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        Button(
                            onClick = {
                                selectedAnnouncement.value = announcement

                                viewModel.readMessage.value = null

                                val token = viewModel.userToken.value

                                if (token != null) {
                                    viewModel.markAnnouncementAsRead(
                                        token = token,
                                        id = announcement.id
                                    )
                                }
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("View Details")
                        }

                        // DOCTOR CONTROLS

                        if (viewModel.userRole.value in listOf("Instructor", "Admin")) {

                            Button(
                                onClick = {
                                    editingAnnouncement.value = announcement
                                    editTitle.value = announcement.title
                                    editContent.value = announcement.content
                                }
                            ) {
                                Text("Edit Announcement")
                            }

                            Button(
                                onClick = {
                                    deletingAnnouncement.value = announcement
                                }
                            ) {
                                Text("Delete Announcement")
                            }
                        }
                    }
                }
            }

            // CREATE BUTTON

            if (viewModel.userRole.value in listOf("Instructor", "Admin")) {

                Button(
                    onClick = {
                        showCreateAnnouncement.value = true
                    },
                    modifier = Modifier.padding(top = 20.dp)
                ) {
                    Text("Create Announcement")
                }
            }

            if (viewModel.publishMessage.value != null) {
                Text(viewModel.publishMessage.value!!)
            }

            if (viewModel.editMessage.value != null) {
                Text(viewModel.editMessage.value!!)
            }

            if (viewModel.deleteMessage.value != null) {
                Text(viewModel.deleteMessage.value!!)
            }
        }

        // VIEW DETAILS AND READ STATUS

        if (selectedAnnouncement.value != null) {

            AlertDialog(
                onDismissRequest = {
                    selectedAnnouncement.value = null
                },
                title = {
                    Text(selectedAnnouncement.value!!.title)
                },
                text = {
                    Column {
                        Text(selectedAnnouncement.value!!.content)

                        if (viewModel.isMarkingAsRead.value) {
                            Text(
                                "Saving read status...",
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }

                        if (viewModel.readMessage.value != null) {
                            Text(
                                viewModel.readMessage.value!!,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            selectedAnnouncement.value = null
                        }
                    ) {
                        Text("Close")
                    }
                }
            )
        }

        // CREATE ANNOUNCEMENT

        if (showCreateAnnouncement.value) {

            AlertDialog(
                onDismissRequest = {
                    showCreateAnnouncement.value = false
                },
                title = {
                    Text("Create Announcement")
                },
                text = {
                    Column {
                        TextField(
                            value = announcementTitle.value,
                            onValueChange = {
                                announcementTitle.value = it
                            },
                            label = { Text("Announcement Title") }
                        )

                        TextField(
                            value = announcementContent.value,
                            onValueChange = {
                                announcementContent.value = it
                            },
                            label = { Text("Announcement Content") }
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !viewModel.isPublishing.value,
                        onClick = {
                            val token = viewModel.userToken.value
                            val userId = viewModel.userId.value

                            if (
                                announcementTitle.value.isNotBlank() &&
                                announcementContent.value.isNotBlank() &&
                                token != null &&
                                userId != null
                            ) {
                                viewModel.createAnnouncement(
                                    token = token,
                                    title = announcementTitle.value,
                                    content = announcementContent.value,
                                    courseId = selectedCourseId,
                                    createdBy = userId
                                )

                                announcementTitle.value = ""
                                announcementContent.value = ""
                                showCreateAnnouncement.value = false
                            }
                        }
                    ) {
                        Text("Publish")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showCreateAnnouncement.value = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // EDIT ANNOUNCEMENT

        if (editingAnnouncement.value != null) {

            AlertDialog(
                onDismissRequest = {
                    editingAnnouncement.value = null
                },
                title = {
                    Text("Edit Announcement")
                },
                text = {
                    Column {
                        TextField(
                            value = editTitle.value,
                            onValueChange = { editTitle.value = it },
                            label = { Text("Title") }
                        )

                        TextField(
                            value = editContent.value,
                            onValueChange = { editContent.value = it },
                            label = { Text("Content") }
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !viewModel.isEditing.value,
                        onClick = {
                            val token = viewModel.userToken.value
                            val announcement = editingAnnouncement.value

                            if (
                                token != null &&
                                announcement != null &&
                                editTitle.value.isNotBlank() &&
                                editContent.value.isNotBlank()
                            ) {
                                viewModel.updateAnnouncement(
                                    token = token,
                                    id = announcement.id,
                                    title = editTitle.value,
                                    content = editContent.value,
                                    courseId = announcement.course_id
                                )

                                editingAnnouncement.value = null
                            }
                        }
                    ) {
                        Text("Save Changes")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            editingAnnouncement.value = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        // DELETE ANNOUNCEMENT

        if (deletingAnnouncement.value != null) {

            AlertDialog(
                onDismissRequest = {
                    deletingAnnouncement.value = null
                },
                title = {
                    Text("Delete Announcement")
                },
                text = {
                    Text("Are you sure you want to delete this announcement?")
                },
                confirmButton = {
                    TextButton(
                        enabled = !viewModel.isDeleting.value,
                        onClick = {
                            val token = viewModel.userToken.value
                            val announcement = deletingAnnouncement.value

                            if (token != null && announcement != null) {
                                viewModel.deleteAnnouncement(
                                    token = token,
                                    id = announcement.id
                                )

                                deletingAnnouncement.value = null
                            }
                        }
                    ) {
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            deletingAnnouncement.value = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}