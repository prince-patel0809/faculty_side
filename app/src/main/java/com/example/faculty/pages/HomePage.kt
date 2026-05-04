package com.example.faculty.pages


import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.faculty.ViewModel.GetSubjectViewModel
import com.example.faculty.datastore.TokenManager
import com.example.faculty.model.Subject
import kotlinx.coroutines.launch

// ════════════════════════════════════════════════════════════════
//  COLORS
// ════════════════════════════════════════════════════════════════

private val BgGray       = Color(0xFFF0F2F8)
private val CardWhite    = Color(0xFFFFFFFF)
private val TealGreen    = Color(0xFF1E8E6E)
private val DarkNavy     = Color(0xFF1A2A4A)
private val SubtitleGray = Color(0xFF7A8AA0)
private val IconBgGreen  = Color(0xFFD6F0E8)
private val IconBgBlue   = Color(0xFFDDE8FF)
private val IconBgTeal   = Color(0xFFD0EDF5)
private val BadgeBg      = Color(0xFFE4ECFF)

// ════════════════════════════════════════════════════════════════
//  ACTIVITY ENTRY POINT
// ════════════════════════════════════════════════════════════════

// ════════════════════════════════════════════════════════════════
//  ROOT SCREEN  —  Scaffold holds TopBar + BottomNav + FAB + Body
// ════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun HomeScreen(
    navController: NavHostController,
    viewModel: GetSubjectViewModel = viewModel()
) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 🔄 Fetch subjects
    LaunchedEffect(Unit) {
        viewModel.fetchSubjects(context)
    }

    Scaffold(
        containerColor = BgGray,

        // 🔹 TOP BAR
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgGray),
                title = {
                    Text(
                        text = "My Haajri",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    Text(
                        text = "Logout",
                        color = PrimaryBlue,
                        modifier = Modifier
                            .padding(end = 16.dp)
                            .clickable {

                                val tokenManager = TokenManager(context)

                                scope.launch {
                                    tokenManager.clearToken()

                                    navController.navigate("login") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                }
                            }
                    )
                }
            )
        },

        // 🔹 FAB
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("subject") },
                containerColor = PrimaryBlue
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
            }
        }

    ) { innerPadding ->

        // 🔥 MAIN CONTENT
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            // 🔄 LOADER
            if (viewModel.isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            // 👋 GREETING
            item {
                Text(
                    text = "Hello, Faculty 👋",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))
            }




            // 📌 TITLE
            item {
                Text(
                    text = "Your Subjects",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))
            }

            // ✅ ALL SUBJECTS LIST
            items(viewModel.subjects) { subject ->

                SubjectCard(
                    icon = Icons.Default.MenuBook,
                    iconBg = IconBgBlue,
                    iconTint = PrimaryBlue,
                    name = subject.subject_name,
                    onClick = {
                        navController.navigate("start_lecture/${subject.id}")
                    }
                    )

                Spacer(Modifier.height(12.dp))
            }
        }
    }
}


// ════════════════════════════════════════════════════════════════
//  COMPOSABLE — Subject Card
// ════════════════════════════════════════════════════════════════
@Composable
fun SubjectCard(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    name: String,
    onClick: () -> Unit
) {
    Card(
        modifier  = Modifier.fillMaxWidth().clickable { onClick() },
        shape     = RoundedCornerShape(18.dp),
        colors    = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circular icon
            Box(
                modifier         = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint     = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))

            // Name + meta
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize   = 16.sp,
                    color      = DarkNavy,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
            }

            // Three-dot icon button
            Box(
                modifier         = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(BgGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "More options",
                    tint     = SubtitleGray,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

