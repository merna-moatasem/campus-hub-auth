
package com.example.campushub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.campushub.data.local.AppDatabase
import com.example.campushub.data.repository.EventRepository
import com.example.campushub.data.repository.TimetableRepository
import com.example.campushub.ui.CampusHubNavigation
import com.example.campushub.viewmodel.AuthViewModel
import com.example.campushub.viewmodel.EventViewModel
import com.example.campushub.viewmodel.TimetableViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val database = remember {
                Room.databaseBuilder(
                    applicationContext,
                    AppDatabase::class.java,
                    "campus_hub_database"
                ).build()
            }

            val eventViewModel: EventViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>
                    ): T {
                        if (modelClass.isAssignableFrom(EventViewModel::class.java)) {
                            @Suppress("UNCHECKED_CAST")
                            return EventViewModel(EventRepository()) as T
                        }
                        throw IllegalArgumentException("Unknown ViewModel")
                    }
                }
            )

            val timetableViewModel: TimetableViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(
                        modelClass: Class<T>
                    ): T {
                        if (modelClass.isAssignableFrom(TimetableViewModel::class.java)) {
                            @Suppress("UNCHECKED_CAST")
                            return TimetableViewModel(
                                TimetableRepository(database.timetableDao())
                            ) as T
                        }
                        throw IllegalArgumentException("Unknown ViewModel")
                    }
                }
            )

            val authViewModel: AuthViewModel = viewModel()

            val events by eventViewModel.events.collectAsState()
            val timetable by timetableViewModel.timetable.collectAsState()
            val token by authViewModel.token.collectAsState()
            val loginError by authViewModel.error.collectAsState()
            val isLoading by authViewModel.isLoading.collectAsState()

            LaunchedEffect(Unit) {
                timetableViewModel.loadLocalTimetable()
            }

            LaunchedEffect(token) {
                if (!token.isNullOrBlank()) {
                    eventViewModel.loadEvents()
                    timetableViewModel.refreshTimetable(token!!)
                }
            }

            CampusHubNavigation(
                events = events,
                timetable = timetable,

                isLoggedIn = !token.isNullOrBlank(),
                loginError = loginError,
                isLoading = isLoading,

                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },

                onLogout = {
                    authViewModel.logout()
                },

                onRefreshEvents = {
                    eventViewModel.loadEvents()
                },

                onRefreshTimetable = {
                    token?.let {
                        timetableViewModel.refreshTimetable(it)
                    }
                },

                onGoingClick = { eventId ->
                    token?.let {
                        eventViewModel.rsvpEvent(it, eventId, "Going")
                    }
                },

                onNotGoingClick = { eventId ->
                    token?.let {
                        eventViewModel.rsvpEvent(it, eventId, "Not Going")
                    }
                },

                onCreateEvent = { title, description, date, location ->
                    token?.let {
                        eventViewModel.createEvent(
                            token = it,
                            title = title,
                            description = description,
                            eventDate = date,
                            location = location
                        )
                    }
                }
            )
        }
    }
}
