package com.example.faculty

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.faculty.ViewModel.GetSubjectViewModel
import com.example.faculty.ViewModel.SubjectViewModel
import com.example.faculty.datastore.TokenManager
import com.example.faculty.pages.FacultyLoginScreen
import com.example.faculty.pages.FacultyRegistrationScreen
import com.example.faculty.pages.HomeScreen
import com.example.faculty.pages.NewSubjectScreen
import com.example.faculty.pages.StartLectureScreen

@Composable
fun AppNavigation() {

    val navController = rememberNavController()
    val context = LocalContext.current
    val tokenManager = TokenManager(context)

    var startDestination by remember { mutableStateOf<String?>(null) }
    val subjectViewModel: GetSubjectViewModel = viewModel()

    LaunchedEffect(Unit) {
        tokenManager.getToken().collect { token ->
            startDestination = if (token.isNullOrEmpty()) "login" else "home"
        }
    }

    // ✅ WAIT until value is ready
    if (startDestination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // ✅ SAFE (no crash)
    NavHost(
        navController = navController,
        startDestination = startDestination!!
    ) {
        composable("register") { FacultyRegistrationScreen(navController) }
        composable("home") { HomeScreen(navController,subjectViewModel) }
        composable("login") { FacultyLoginScreen(navController) }
        composable("subject") { NewSubjectScreen(navController) }
        composable("start_lecture/{subjectId}") { backStackEntry ->

            val subjectId = backStackEntry.arguments?.getString("subjectId") ?: ""

            StartLectureScreen(
                subjectId = subjectId,
                navController = navController,
                viewModel = subjectViewModel
            )
        }
    }
}