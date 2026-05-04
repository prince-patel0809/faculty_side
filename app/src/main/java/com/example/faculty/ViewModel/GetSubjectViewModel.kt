package com.example.faculty.ViewModel

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.faculty.datastore.TokenManager
import com.example.faculty.`interface`.RetrofitInstance
import com.example.faculty.model.Subject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class GetSubjectViewModel: ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
    var subjects by mutableStateOf<List<Subject>>(emptyList())
        private set

    fun fetchSubjects(context: Context){
        viewModelScope.launch {
            try {
                isLoading = true

                val token = TokenManager(context).getToken().first()

                val res = RetrofitInstance.api.getSubjects("Bearer $token")

                if (res.success){
                    subjects = res.subjects
                }else{
                    Toast.makeText(context,"Failed to load subjects", Toast.LENGTH_SHORT).show()
                }
            }catch (e: Exception){
                Toast.makeText(context,"Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }finally {
                isLoading = false

            }
        }
    }

}