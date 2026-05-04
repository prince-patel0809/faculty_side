package com.example.faculty.model

data class SubjectsResponse(
    val success: Boolean,
    val subjects: List<Subject>
)

data class Subject(
    val id: String,
    val subject_name: String,
    val faculty_id: String,
    val created_at: String
)