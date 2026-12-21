package com.example.campushub.ui

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.campushub.data.model.Event
import com.example.campushub.data.model.TimetableEntity

import com.example.campushub.ui.auth.LoginScreen
import com.example.campushub.ui.events.CreateEventScreen
import com.example.campushub.ui.events.EventDetailsScreen
import com.example.campushub.ui.events.EventsScreen
import com.example.campushub.ui.timetable.TimetableScreen

@Composable
fun CampusHubNavigation(
    events: List<Event>,
    timetable: List<TimetableEntity>,
    isLoggedIn: Boolean,
    loginError: String?,
    isLoading: Boolean,
    onLoginClick: (String, String) -> Unit,
    onLogout: () -> Unit,
    onRefreshEvents: () -> Unit,
    onRefreshTimetable: () -> Unit,
    onGoingClick: (Int) -> Unit,
    onNotGoingClick: (Int) -> Unit,
    onCreateEvent: (String, String, String, String) -> Unit
) {

    val navController = rememberNavController()

    var selectedEvent by remember {
        mutableStateOf<Event?>(null)
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            navController.navigate("events") {
                popUpTo("login") {
                    inclusive = true
                }
                launchSingleTop = true
            }
        } else {
            navController.navigate("login") {
                popUpTo(0) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = if (isLoggedIn) "events" else "login"
    ) {

        // Login Screen
        composable("login") {
            LoginScreen(
                onLoginClick = onLoginClick,
                errorMessage = loginError,
                isLoading = isLoading
            )
        }

        // Events Screen
        composable("events") {
            EventsScreen(
                events = events,

                onEventClick = { event ->
                    selectedEvent = event
                    navController.navigate("event_details")
                },

                onRefresh = onRefreshEvents,

                onCreateClick = {
                    navController.navigate("create_event")
                },

                onTimetableClick = {
                    navController.navigate("timetable")
                }
            )
        }

        // Create Event Screen
        composable("create_event") {
            CreateEventScreen(
                onCreate = { title, description, date, location ->

                    onCreateEvent(
                        title,
                        description,
                        date,
                        location
                    )

                    navController.popBackStack()
                },

                onBack = {
                    navController.popBackStack()
                }
            )
        }

        // Event Details Screen
        composable("event_details") {
            selectedEvent?.let { event ->

                EventDetailsScreen(
                    event = event,

                    onGoingClick = {
                        onGoingClick(event.id)
                    },

                    onNotGoingClick = {
                        onNotGoingClick(event.id)
                    }
                )
            }
        }

        // Timetable Screen
        composable("timetable") {
            TimetableScreen(
                timetable = timetable,
                onRefresh = onRefreshTimetable
            )
        }
    }
}