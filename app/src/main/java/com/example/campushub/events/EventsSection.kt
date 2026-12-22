package com.example.campushub.events

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.campushub.data.RetrofitClient
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.http.*

private interface EventsApi {
    @GET("events")
    suspend fun getEvents(): EventsResponse

    @POST("events")
    suspend fun createEvent(@Header("Authorization") token: String, @Body body: JsonObject): JsonObject

    @POST("events/{id}/rsvp")
    suspend fun rsvp(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body body: JsonObject
    ): JsonObject

    @GET("timetable")
    suspend fun getTimetable(@Header("Authorization") token: String): TimetableResponse
}

private data class EventsResponse(val events: List<Event>)

private data class TimetableResponse(
    @SerializedName("timetable") val slots: List<TimetableSlot>
)

private enum class Page { LIST, DETAILS, CREATE, TIMETABLE }

@Composable
fun EventsSection(
    token: String,
    userId: Int,
    role: String?,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val api = remember { RetrofitClient.retrofit.create(EventsApi::class.java) }
    val scope = rememberCoroutineScope()
    // نسخة محفوظة من الجدول تظهر لو السيرفر مش متاح
    val prefs = LocalContext.current.getSharedPreferences("timetable_cache", Context.MODE_PRIVATE)
    val cacheKey = "user_$userId"

    var page by remember { mutableStateOf(Page.LIST) }
    var events by remember { mutableStateOf<List<Event>>(emptyList()) }
    var slots by remember { mutableStateOf<List<TimetableSlot>>(emptyList()) }
    var selected by remember { mutableStateOf<Event?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun run(action: suspend () -> Unit) {
        scope.launch {
            try {
                message = null
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                message = "Error: ${e.message}"
            }
        }
    }

    fun loadEvents() = run { events = api.getEvents().events }

    fun loadTimetable() = run {
        prefs.getString(cacheKey, null)?.let {
            slots = Gson().fromJson(it, TimetableResponse::class.java).slots
        }
        val response = api.getTimetable("Bearer $token")
        slots = response.slots
        prefs.edit().putString(cacheKey, Gson().toJson(response)).apply()
    }

    fun back() {
        message = null
        if (page == Page.LIST) onExit() else page = Page.LIST
    }

    LaunchedEffect(Unit) { loadEvents() }
    BackHandler { back() }

    Column(modifier = modifier) {
        TextButton(onClick = { back() }) { Text("Back") }
        message?.let { Text(it) }

        when (page) {
            Page.LIST -> EventsScreen(
                events = events,
                onEventClick = { selected = it; page = Page.DETAILS },
                onRefresh = { loadEvents() },
                onCreateClick = {
                    if (role == "Instructor" || role == "Admin") page = Page.CREATE
                    else message = "Only instructors can create events"
                },
                onTimetableClick = { page = Page.TIMETABLE; loadTimetable() }
            )

            Page.DETAILS -> selected?.let { event ->
                fun answer(status: String) = run {
                    api.rsvp("Bearer $token", event.id, JsonObject().apply {
                        addProperty("status", status)
                    })
                    message = "Saved: $status"
                }
                EventDetailsScreen(
                    event = event,
                    onGoingClick = { answer("Going") },
                    onNotGoingClick = { answer("Not Going") }
                )
            }

            Page.CREATE -> CreateEventScreen(
                onCreate = { title, description, date, location ->
                    run {
                        api.createEvent("Bearer $token", JsonObject().apply {
                            addProperty("title", title)
                            addProperty("description", description)
                            addProperty("event_date", date.trim())
                            addProperty("location", location)
                        })
                        events = api.getEvents().events
                        page = Page.LIST
                    }
                },
                onBack = { back() }
            )

            Page.TIMETABLE -> TimetableScreen(timetable = slots, onRefresh = { loadTimetable() })
        }
    }
}
