package com.example.faculty.ViewModel

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.faculty.datastore.TokenManager
import com.example.faculty.`interface`.RetrofitInstance
import com.example.faculty.model.RegisterRequest
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {

    var isloading by mutableStateOf(false)
    private  set

    fun register(
        context: Context,
        request: RegisterRequest,
        onSuccess: () -> Unit
    ){
        viewModelScope.launch {
            try {
                isloading = true

                val response = RetrofitInstance.api.registerFaculty(request)
//                SAVE TOKEN
                val tokenManager = TokenManager(context)
                tokenManager.saveToken(response.token)

                Toast.makeText(context, response.message, Toast.LENGTH_SHORT).show()

//                NAVIGATE
                onSuccess()
            }catch (e: Exception){
                Toast.makeText(context,"Error: ${e.message}", Toast.LENGTH_SHORT ).show()
            }finally {
                isloading = false
            }

        }
    }
}