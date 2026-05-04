package com.example.faculty.`interface`

import com.example.faculty.model.LoginRequest
import com.example.faculty.model.LoginResponse
import com.example.faculty.model.RegisterRequest
import com.example.faculty.model.RegisterResponse
import com.example.faculty.model.StartLectureRequest
import com.example.faculty.model.StartLectureResponse
import com.example.faculty.model.SubjectRequest
import com.example.faculty.model.SubjectResponse
import com.example.faculty.model.SubjectsResponse
import okhttp3.ResponseBody
import retrofit2.Response

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming

interface ApiInterface {

    @POST("faculty/register")
    suspend fun registerFaculty(

        @Body request: RegisterRequest

    ): RegisterResponse


    @POST("faculty/login")
    suspend fun loginFaculty(
        @Body request: LoginRequest
    ): LoginResponse


    @POST("subjects/create")
    suspend fun createSubject(
        @Header("Authorization") token: String,
        @Body request: SubjectRequest
    ): SubjectResponse

    @GET("subjects/get")
    suspend fun getSubjects(
        @Header("Authorization") token: String
    ): SubjectsResponse

    @POST("lectures/start")
    suspend fun startLecture(
        @Header("Authorization")  token: String,
        @Body request: StartLectureRequest
    ): StartLectureResponse

    @POST("lectures/end/{lecture_id}")
    @Streaming
    suspend fun endLecture(
        @Header("Authorization") token: String,
        @Path("lecture_id") lectureId: String
    ): Response<ResponseBody>


}