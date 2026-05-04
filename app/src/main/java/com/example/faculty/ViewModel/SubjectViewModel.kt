package com.example.faculty.ViewModel

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.faculty.datastore.TokenManager
import com.example.faculty.`interface`.RetrofitInstance
import com.example.faculty.model.SubjectRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SubjectViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    fun createSubject(
        context: Context,
        subjectName: String,
        onSuccess: () -> Unit
    ){
         viewModelScope.launch {
             try {
                 isLoading = true

                 val tokenManager = TokenManager(context)

                 val token = tokenManager.getToken().first()

                 val response = RetrofitInstance.api.createSubject(
                     token = "Bearer $token",
                     request = SubjectRequest(subjectName)

                 )
                 Log.d("token","faculty_token: ${token}")
                 Log.d("subject_name", "Response: ${response}")
                 Log.d("faculty_id", "Response: ${response.subject.faculty_id}")

                 if(response.success){
                     Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                     onSuccess()
                 }else{
                     Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()
                 }




             }catch (e: Exception){
                 Toast.makeText(context,"Error: ${e.message}", Toast.LENGTH_SHORT).show()
             }finally {
                 isLoading = false
             }

         }
    }
}