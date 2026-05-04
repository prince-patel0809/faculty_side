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
import com.example.faculty.model.LoginRequest
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private  set

    fun login(
        context: Context,
        request: LoginRequest,
        onSuccess: () -> Unit
    ){
        viewModelScope.launch {
            try {
                isLoading = true

                val response = RetrofitInstance.api.loginFaculty(request)

                if (response.success){

//                    SAVE TOKEN
                    val tokenManager = TokenManager(context)
                    tokenManager.saveToken(response.token)

                    Toast.makeText(context, response.message, Toast.LENGTH_SHORT)

//                    NAVIGATE
                    onSuccess()
                }else{
                    Toast.makeText(context, response.message, Toast.LENGTH_SHORT)
                }

            }catch (e: Exception){
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }

    }
}