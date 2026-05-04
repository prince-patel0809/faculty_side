package com.example.faculty.ViewModel

import android.content.Context
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.faculty.datastore.TokenManager
import com.example.faculty.`interface`.RetrofitInstance
import com.example.faculty.model.StartLectureRequest
import com.example.faculty.model.Subject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream



class LectureViewModel : ViewModel() {
    var isLoading by mutableStateOf(false)
         private set
    var lectureId by mutableStateOf<String?>(null)
        private set

    var isLectureStarted by mutableStateOf(false)
        private set

    fun startLecture(
        context: Context,
        subjectId: String,
        latitude: Double,
        longitude: Double,
    ){
        viewModelScope.launch {
            try {
                isLoading = true

                val token = TokenManager(context).getToken().first()

                val response = RetrofitInstance.api.startLecture(
                    token = "Bearer $token",
                    request = StartLectureRequest(
                        subject_id = subjectId,
                        latitude = latitude,
                        longitude = longitude
                    )
                )

                // ✅ 🔥 THIS WAS MISSING
                lectureId = response.lecture.id
                isLectureStarted = true

                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()

            } catch (e: Exception){
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false   // ✅ ALWAYS RESET
            }
        }
    }


//    END LECTURE

    fun endLecture(context: Context,subjectName: String ) {
        viewModelScope.launch {
            try {
                isLoading = true

                val token = TokenManager(context).getToken().first()

                val id = lectureId

                if (id == null) {
                    Toast.makeText(context, "Lecture not started", Toast.LENGTH_SHORT).show()
                    isLoading = false   // ✅ FIX
                    return@launch
                }

                val response = RetrofitInstance.api.endLecture(
                    "Bearer $token",
                    id
                )

                if (response.isSuccessful) {

                    val body = response.body()

                    if (body != null) {

                        // ✅ USE PASSED VALUE (NOT subject object)
                        val safeFileName =
                            subjectName.replace("[^a-zA-Z0-9]".toRegex(), "_") + ".xlsx"

                        // 📁 SAVE FILE IN DOWNLOADS
                        val file = File(
                            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                            safeFileName
                        )

                        val inputStream = body.byteStream()
                        val outputStream = FileOutputStream(file)

                        inputStream.copyTo(outputStream)

                        outputStream.close()
                        inputStream.close()

                        Toast.makeText(
                            context,
                            "Downloaded: ${file.absolutePath}",
                            Toast.LENGTH_LONG
                        ).show()

                        // 🔥 OPEN FILE HERE
                        openExcelFile(context, file)

                        // ✅ RESET STATE
                        isLectureStarted = false
                        lectureId = null
                    } else {
                        Toast.makeText(context, "Empty file response", Toast.LENGTH_SHORT).show()
                    }

                } else {
                    Toast.makeText(context, "API Error: ${response.code()}", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false   // ✅ ALWAYS RESET
            }
        }
    }

    fun openExcelFile(context: Context, file: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(
                    uri,
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                )
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }

            context.startActivity(intent)

        } catch (e: Exception) {
            Toast.makeText(context, "No app found to open Excel", Toast.LENGTH_SHORT).show()
        }
    }
}