package com.example.faculty.model

data class SubjectRequest(
    val subject_name: String
)

data class SubjectResponse(
    val success: Boolean,
    val message: String,
    val subject: Subject
)

