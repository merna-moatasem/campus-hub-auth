package com.example.campushub.grades

data class Grade(
    val id: Int,
    val studentName: String,
    val courseName: String,
    val score: Double,
    val maxScore: Double
)