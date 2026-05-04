package com.example.faculty.pages


import android.R
import android.R.attr.onClick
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.faculty.ViewModel.SubjectViewModel

// ════════════════════════════════════════════════════════════════
//  COLORS
// ════════════════════════════════════════════════════════════════

private val BgStart       = Color(0xFFEBEFF7)
private val BgEnd         = Color(0xFFF6F8FC)
private val CardWhite     = Color(0xFFFFFFFF)
private val FieldBg       = Color(0xFFEDEFF5)

private val SubtitleGray  = Color(0xFF7A8AA0)
private val LabelBlue     = Color(0xFF2B5EE8)
private val LabelGray     = Color(0xFF8895AB)
private val TipGreen      = Color(0xFF2E9B6B)
private val TipBg         = Color(0xFFD8EFE5)
private val AvatarBg      = Color(0xFFE8C9A8)
private val AvatarFg      = Color(0xFFD4956A)



// ════════════════════════════════════════════════════════════════
//  ROOT SCREEN
// ════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewSubjectScreen(
    navController: NavHostController,
    viewModel: SubjectViewModel = viewModel()
) {

    val context = LocalContext.current

    // ── Local state for the form fields ──────────────────────────
    var subjectName       by remember { mutableStateOf("") }
    var categoryExpanded  by remember { mutableStateOf(false) }
    var selectedCategory  by remember { mutableStateOf("Theory") }
    var credits           by remember { mutableStateOf(4.0f) }



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(colors = listOf(BgStart, BgEnd))
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {

            // ── TOP APP BAR ───────────────────────────────────────
            TopBar()

            Spacer(Modifier.height(28.dp))

            // ── PAGE HEADING ──────────────────────────────────────
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text       = "New Subject",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 36.sp,
                    color      = DarkText,
                    lineHeight = 42.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text       = "Organize your attendance by adding a new academic subject to your dashboard.",
                    fontSize   = 15.sp,
                    color      = SubtitleGray,
                    lineHeight = 22.sp
                )
            }

            Spacer(Modifier.height(28.dp))

            // ── FORM CARD ─────────────────────────────────────────
            Card(
                modifier  = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape     = RoundedCornerShape(28.dp),
                colors    = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {

                    // ── Subject Name label ────────────────────────
                    Text(
                        text       = "Subject Name",
                        fontWeight = FontWeight.Bold,
                        fontSize   = 15.sp,
                        color      = LabelBlue
                    )

                    Spacer(Modifier.height(10.dp))

                    // ── Subject Name field ────────────────────────
                    OutlinedTextField(
                        value         = subjectName,
                        onValueChange = { subjectName = it },
                        modifier      = Modifier
                            .fillMaxWidth()
                            .height(58.dp),
                        placeholder   = {
                            Text(
                                text     = "e.g. Advanced Mathematics",
                                color    = Color(0xFFB0B8C8),
                                fontSize = 14.sp
                            )
                        },
                        trailingIcon  = {
                            Icon(
                                imageVector        = Icons.Filled.Bookmark,
                                contentDescription = null,
                                tint               = Color(0xFF7A8AA0),
                                modifier           = Modifier.size(20.dp)
                            )
                        },
                        singleLine    = true,
                        shape         = RoundedCornerShape(30.dp),
                        colors        = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = FieldBg,
                            focusedContainerColor   = FieldBg,
                            unfocusedBorderColor    = Color.Transparent,
                            focusedBorderColor      = PrimaryBlue.copy(alpha = 0.5f),
                            cursorColor             = PrimaryBlue
                        )
                    )

                    Spacer(Modifier.height(18.dp))

                    // ── Category + Credits row ────────────────────
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        // ── CATEGORY dropdown ─────────────────────
                        Box(modifier = Modifier.weight(1f)) {

                                    Spacer(Modifier.height(4.dp))
                                    Row(
                                        modifier          = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {


                                    }
                                }
                            }

                        }

                        // ── CREDITS stepper ───────────────────────
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(78.dp)
                                .clip(RoundedCornerShape(20.dp)),
                            color    = FieldBg,
                            shape    = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(
                                    start  = 16.dp,
                                    top    = 12.dp,
                                    end    = 12.dp,
                                    bottom = 12.dp
                                )
                            ) {
                                Text(
                                    text          = "CREDITS",
                                    fontSize      = 10.sp,
                                    fontWeight    = FontWeight.Bold,
                                    color         = LabelGray,
                                    letterSpacing = 1.1.sp
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    modifier          = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text       = String.format("%.1f", credits),
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize   = 16.sp,
                                        color      = DarkText
                                    )
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            imageVector        = Icons.Filled.KeyboardArrowUp,
                                            contentDescription = "Increase",
                                            tint               = LabelGray,
                                            modifier           = Modifier
                                                .size(18.dp)
                                                .clickable {
                                                    if (credits < 10f) credits += 0.5f
                                                }
                                        )
                                        Icon(
                                            imageVector        = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = "Decrease",
                                            tint               = LabelGray,
                                            modifier           = Modifier
                                                .size(18.dp)
                                                .clickable {
                                                    if (credits > 0.5f) credits -= 0.5f
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(26.dp))

                    // ── Create button ─────────────────────────────
                    Button(
                        onClick   = {
                            if (subjectName.isBlank()){
                                Toast.makeText(context,"Enter subject Name", Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            viewModel.createSubject(
                                context,
                                subjectName
                            ){
//                                Navigate After Success
                                navController.navigate("home"){
                                    popUpTo("subject"){inclusive = true}
                                }

                            }
                        },
                        enabled = !viewModel.isLoading,
                        modifier  = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(3.dp),
                        shape     = RoundedCornerShape(28.dp),
                        colors    = ButtonDefaults.buttonColors(
                            containerColor = PrimaryBlue,
                            contentColor   = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {

                        if (viewModel.isLoading){
                            CircularProgressIndicator(
                                color = Color.Blue,
                                modifier = Modifier.size(20.dp)
                            )
                        }else{
                            Text(
                                text       = "Create",
                                fontWeight = FontWeight.Bold,
                                fontSize   = 18.sp
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(
                                modifier         = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector        = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint               = Color.White,
                                    modifier           = Modifier.size(16.dp)
                                )
                            }
                        }


                    }
                }
            }

            Spacer(Modifier.height(24.dp))


            Spacer(Modifier.height(32.dp))
        }


// ════════════════════════════════════════════════════════════════
//  TOP APP BAR
// ════════════════════════════════════════════════════════════════
@Composable
fun TopBar() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = BgStart,
                shape = RoundedCornerShape(bottomEnd = 0.dp)
            )
            .padding(
                start  = 16.dp,
                end    = 20.dp,
                top    = 52.dp,
                bottom = 16.dp
            )
    ) {
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Back arrow + title
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector        = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint               = DarkText,
                    modifier           = Modifier.size(22.dp)
                )
                Text(
                    text       = "My Haajri",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize   = 20.sp,
                    color      = PrimaryBlue
                )
            }

            // Student + avatar
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text     = "Faculty",
                    fontSize = 15.sp,
                    color    = SubtitleGray,
                    fontWeight = FontWeight.Medium
                )
                // Small avatar circle
                Box(
                    modifier         = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AvatarBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector        = Icons.Filled.Person,
                        contentDescription = null,
                        tint               = AvatarFg,
                        modifier           = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}


@Composable
fun buildProTipText(): androidx.compose.ui.text.AnnotatedString {
    return androidx.compose.ui.text.buildAnnotatedString {
        pushStyle(
            androidx.compose.ui.text.SpanStyle(
                fontWeight = FontWeight.ExtraBold,
                color      = TipGreen
            )
        )
        append("Pro-tip: ")
        pop()
        pushStyle(
            androidx.compose.ui.text.SpanStyle(
                fontWeight = FontWeight.Normal,
                color      = TipGreen
            )
        )
        append("You can later assign specific schedules and GPS locations for automatic attendance marking for this subject.")
        pop()
    }
}

// ════════════════════════════════════════════════════════════════
//  PREVIEW
// ════════════════════════════════════════════════════════════════
@Preview(
    showBackground = true,
    showSystemUi   = true,
    device         = "spec:width=390dp,height=844dp,dpi=420",
    name           = "MyHaajri – New Subject"
)
@Composable
fun NewSubjectScreenPreview() {
    MaterialTheme {
        NewSubjectScreen(navController = rememberNavController())
    }
}