package com.example.campushub

import android.os.Bundle
import android.content.Context
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.LaunchedEffect
import com.example.campushub.ui.theme.CampusHubTheme
import com.example.campushub.data.model.Course
import com.example.campushub.viewmodel.CourseViewModel
import com.example.campushub.viewmodel.MaterialViewModel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CampusHubTheme {
                CoursesScreen()
            }
        }
    }
}

@Composable
fun CoursesScreen(
    viewModel: CourseViewModel = viewModel()
) {
    val courses = viewModel.courses.value
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value

    var selectedCourse by remember {
        mutableStateOf<Course?>(null)
    }

    var searchText by remember {
        mutableStateOf("")
    }

    val filteredCourses = courses.filter {
        it.name.contains(searchText, ignoreCase = true) ||
                it.code.contains(searchText, ignoreCase = true)
    }

    if (selectedCourse != null) {
        CourseDetailsScreen(
            course = selectedCourse!!,
            onBack = { selectedCourse = null }
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "CampusHub",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "My Courses",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Search Courses") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                CircularProgressIndicator()

            } else if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )

            } else if (courses.isEmpty()) {
                Text("No courses available")

            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCourses) { course ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                Text(
                                    text = course.name,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text("Course Code: ${course.code}")
                                Text("Instructor: ${course.instructor}")

                                Spacer(modifier = Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        selectedCourse = course
                                    }
                                ) {
                                    Text("View Course")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CourseDetailsScreen(
    course: Course,
    onBack: () -> Unit,
    viewModel: MaterialViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(course.id) {
        viewModel.loadMaterials(course.id)
    }

    val materials = viewModel.materials.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Button(onClick = onBack) {
            Text("Back")
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = course.name,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Course Code: ${course.code}",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Instructor: ${course.instructor}",
            fontSize = 18.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Course Materials",
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(15.dp))

        materials.forEach { material ->

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = material.title,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            openPdf(context, material.fileName)
                        }
                    ) {
                        Text("Open")
                    }
                }
            }
        }
    }
}


fun openPdf(context: Context, fileName: String) {
    val repository = com.example.campushub.data.repository.MaterialRepository()

    kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.Dispatchers.IO
    ).launch {
        try {
            val pdfFile = repository.downloadPdf(context, fileName)

            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    pdfFile
                )

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/pdf")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }

                context.startActivity(
                    Intent.createChooser(intent, "Open PDF")
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
