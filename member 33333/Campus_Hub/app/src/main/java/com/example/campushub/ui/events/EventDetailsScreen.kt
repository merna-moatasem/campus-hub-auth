
package com.example.campushub.ui.events

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.campushub.data.model.Event

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailsScreen(
    event: Event,
    onGoingClick: () -> Unit,
    onNotGoingClick: () -> Unit
) {
    var selectedStatus by remember {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Event Details") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = event.title,
                style = MaterialTheme.typography.headlineMedium
            )

            HorizontalDivider()

            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = event.description ?: "No description available"
            )

            Text(
                text = "Date & Time",
                style = MaterialTheme.typography.titleMedium
            )

            Text(event.eventDate)

            Text(
                text = "Location",
                style = MaterialTheme.typography.titleMedium
            )

            Text(event.location ?: "Not specified")

            HorizontalDivider()

            Text(
                text = "Are you attending?",
                style = MaterialTheme.typography.titleLarge
            )

            Button(
                onClick = {
                    selectedStatus = "Going"
                    onGoingClick()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Going")
            }

            OutlinedButton(
                onClick = {
                    selectedStatus = "Not Going"
                    onNotGoingClick()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Not Going")
            }

            selectedStatus?.let {
                Text(
                    text = "Your response: $it",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
