package com.example.faculty.pages

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.faculty.ViewModel.LoginViewModel
import com.example.faculty.model.LoginRequest


private val AccentBlue    = Color(0xFF2351E5)
private val BgStart       = Color(0xFFEEF2F8)
private val BgEnd         = Color(0xFFF8F9FC)
private val CardWhite     = Color(0xFFFFFFFF)
private val FieldBg       = Color(0xFFECEFF5)
private val SubtitleGray  = Color(0xFF7A8AA0)
private val IconGray      = Color(0xFFADB8CC)
private val DividerColor  = Color(0xFFCDD5E0)
private val HeaderBg      = Color(0xFFF0F4FA)


@Composable
fun FacultyLoginScreen(
    navController: NavController,
    viewModel: LoginViewModel = viewModel()
) {

    val context = LocalContext.current


    // Local UI state – email & password fields + password visibility
    var email         by remember { mutableStateOf("") }
    var password      by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BgStart, BgEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // ── HEADER SECTION ────────────────────────────────────────
            HeaderSection()

            // ── HEADING TEXT ──────────────────────────────────────────
            Spacer(Modifier.height(32.dp))
            Column(modifier = Modifier.padding(horizontal = 28.dp)) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = DarkText, fontWeight = FontWeight.ExtraBold)) {
                            append("Faculty ")
                        }
                        withStyle(SpanStyle(color = AccentBlue, fontWeight = FontWeight.ExtraBold)) {
                            append("Login")
                        }
                    },
                    fontSize = 34.sp,
                    lineHeight = 40.sp
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Access your dashboard to manage attendance, schedules and student records.",
                    fontSize = 15.sp,
                    color = SubtitleGray,
                    lineHeight = 22.sp
                )
            }

            Spacer(Modifier.height(32.dp))

            // ── LOGIN CARD ────────────────────────────────────────────
            LoginCard(
                email = email,
                onEmailChange = { email = it },
                password = password,
                onPasswordChange = { password = it },
                passwordVisible = passwordVisible,
                onTogglePassword = { passwordVisible = !passwordVisible },

                // ✅ REQUIRED PARAMS
                isLoading = viewModel.isLoading,

                onLoginClick = {

                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Fill all fields", Toast.LENGTH_SHORT).show()
                        return@LoginCard
                    }

                    viewModel.login(
                        context,
                        LoginRequest(email, password)
                    ) {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            )

            Spacer(Modifier.height(36.dp))

            // Login Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = buildAnnotatedString {
                        append(" Not have an account?  ")
                        withStyle(style = SpanStyle(color = PrimaryBlue, fontWeight = FontWeight.SemiBold)) {
                            append("Sign-Up here")
                        }
                    },
                    fontSize = 14.sp,
                    color = TextGray,
                    modifier = Modifier.clickable {
                        navController.navigate("register")
                    }
                )
            }

            // ── VERIFICATION OPTIONS DIVIDER ──────────────────────────
            VerificationDivider()

            Spacer(Modifier.height(28.dp))

            // ── QR + BIOMETRIC ROW ────────────────────────────────────
            VerificationOptionsRow()

            Spacer(Modifier.height(40.dp))

            // ── SUPPORT BUTTON (floating circle bottom-right) ─────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 28.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                SupportButton()
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  HEADER  (white card top section with logo)
// ════════════════════════════════════════════════════════════════
@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    bottomStart = 0.dp,
                    bottomEnd   = 36.dp
                )
            )
            .background(HeaderBg)
            .padding(start = 28.dp, top = 52.dp, end = 28.dp, bottom = 28.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.Top
        ) {
            // Brand text
            Column {
                Text(
                    text       = "My Haajri",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 22.sp,
                    color      = AccentBlue
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text          = "ACADEMIC PORTAL",
                    fontSize      = 11.sp,
                    fontWeight    = FontWeight.SemiBold,
                    color         = SubtitleGray,
                    letterSpacing = 1.6.sp
                )
            }

            // Graduation cap icon button
            Box(
                modifier         = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFDDE4F0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.Filled.School,
                    contentDescription = "Academic Portal",
                    tint               = AccentBlue,
                    modifier           = Modifier.size(26.dp)
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  LOGIN CARD
// ════════════════════════════════════════════════════════════════
@Composable
fun LoginCard(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePassword: () -> Unit,
    isLoading: Boolean,
    onLoginClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(24.dp)) {

            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = onPasswordChange,
                label = { Text("Password") },
                visualTransformation = if (passwordVisible)
                    VisualTransformation.None
                else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = onTogglePassword) {
                        Icon(
                            imageVector = if (passwordVisible)
                                Icons.Default.Visibility
                            else Icons.Default.VisibilityOff,
                            contentDescription = null
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = onLoginClick,
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {

                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text("Login")
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  VERIFICATION OPTIONS  —  divider with centered label
// ════════════════════════════════════════════════════════════════
@Composable
fun VerificationDivider() {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier  = Modifier.weight(1f),
            thickness = 1.dp,
            color     = DividerColor
        )
        Text(
            text          = "  VERIFICATION OPTIONS  ",
            fontSize      = 11.sp,
            fontWeight    = FontWeight.SemiBold,
            color         = SubtitleGray,
            letterSpacing = 1.2.sp
        )
        HorizontalDivider(
            modifier  = Modifier.weight(1f),
            thickness = 1.dp,
            color     = DividerColor
        )
    }
}

// ════════════════════════════════════════════════════════════════
//  VERIFICATION OPTIONS ROW  (QR + Biometric)
// ════════════════════════════════════════════════════════════════
@Composable
fun VerificationOptionsRow() {
    Row(
        modifier              = Modifier
            .fillMaxWidth()
            .padding(horizontal = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // QR Access tile
        VerificationTile(
            modifier    = Modifier.weight(1f),
            icon        = Icons.Outlined.QrCode2,
            label       = "QR ACCESS",
            highlighted = false
        )
        // Biometric tile
        VerificationTile(
            modifier    = Modifier.weight(1f),
            icon        = Icons.Outlined.Fingerprint,
            label       = "BIOMETRIC",
            highlighted = true
        )
    }
}

@Composable
fun VerificationTile(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    highlighted: Boolean
) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(
            containerColor = if (highlighted) Color(0xFFECF0FB) else CardWhite
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (highlighted) 0.dp else 1.dp)
    ) {
        Column(
            modifier          = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = label,
                tint               = AccentBlue,
                modifier           = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text          = label,
                fontSize      = 11.sp,
                fontWeight    = FontWeight.Bold,
                color         = AccentBlue,
                letterSpacing = 1.2.sp
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  SUPPORT BUTTON  (circle icon, bottom-right)
// ════════════════════════════════════════════════════════════════
@Composable
fun SupportButton() {
    Box(
        modifier         = Modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(CardWhite),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector        = Icons.Outlined.SupportAgent,
            contentDescription = "Support",
            tint               = AccentBlue,
            modifier           = Modifier.size(26.dp)
        )
    }
}

