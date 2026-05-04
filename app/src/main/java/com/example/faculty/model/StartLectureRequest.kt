package com.example.faculty.model

data class StartLectureRequest(
    val subject_id: String,
    val latitude: Double,
    val longitude: Double
)

data class StartLectureResponse(
    val success: Boolean,
    val message: String,
    val lecture: Lecture   // ✅ ADD THIS
)

data class Lecture(
    val id: String
)