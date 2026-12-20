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
import java.io.File
import java.io.FileOutputStream
import com.example.campushub.ui.theme.CampusHubTheme

data class Course(
    val name: String,
    val code: String,
    val instructor: String
)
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
fun CoursesScreen() {

    val courses = listOf(
        Course("Android Development", "CS401", "Dr. Ahmed"),
        Course("Software Engineering", "CS304", "Dr. Mohamed"),
        Course("Artificial Intelligence", "CS302", "Dr. Ali"),
        Course("Mobile Application", "CS303", "Dr. Sara")
    )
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
            onBack = {
                selectedCourse = null
            }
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
                onValueChange = {
                    searchText = it
                },
                label = {
                    Text("Search Courses")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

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

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "Course Code: ${course.code}"
                            )

                            Text(
                                text = "Instructor: ${course.instructor}"
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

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
@Composable
fun CourseDetailsScreen(
    course: Course,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    val pdfFileName = when (course.code) {
        "CS401" -> "Android_Development_Intro.pdf"
        "CS304" -> "Software_Engineering_Intro.pdf"
        "CS302" -> "Artificial_Intelligence_Intro.pdf"
        "CS303" -> "Mobile_Application_Development_Intro.pdf"
        else -> ""
    }
    val materials = when (course.code) {

        "CS401" -> listOf(
            "Lecture 1 - Introduction to Android",
            "Lecture 2 - Kotlin Basics",
            "Lecture 3 - Jetpack Compose",
            "Assignment 1"
        )

        "CS304" -> listOf(
            "Lecture 1 - Introduction to Software Engineering",
            "Lecture 2 - Software Processes",
            "Lecture 3 - Agile Development",
            "Assignment 1"
        )

        "CS302" -> listOf(
            "Lecture 1 - Introduction to AI",
            "Lecture 2 - Search Algorithms",
            "Lecture 3 - Knowledge Representation",
            "Assignment 1"
        )

        "CS303" -> listOf(
            "Lecture 1 - Mobile Applications",
            "Lecture 2 - User Interface Design",
            "Lecture 3 - Application Development",
            "Assignment 1"
        )

        else -> emptyList()
    }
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
                        text = material,
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            openPdf(context, pdfFileName)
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

    val pdfDirectory = File(context.cacheDir, "pdfs")
    pdfDirectory.mkdirs()

    val pdfFile = File(pdfDirectory, fileName)

    context.assets.open(fileName).use { input ->
        FileOutputStream(pdfFile).use { output ->
            input.copyTo(output)
        }
    }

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