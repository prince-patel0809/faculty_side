package com.example.faculty.model

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val college_name: String
)

data class RegisterResponse(
    val success: Boolean,
    val message: String,
    val token: String,
    val faculty_id: String
)