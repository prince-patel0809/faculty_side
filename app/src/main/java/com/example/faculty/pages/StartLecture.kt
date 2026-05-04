package com.example.faculty.pages



import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.faculty.ViewModel.GetSubjectViewModel
import com.example.faculty.ViewModel.LectureViewModel
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

// ════════════════════════════════════════════════════════════════
//  COLORS
// ════════════════════════════════════════════════════════════════

private val BgColor        = Color(0xFFEDF0F7)
private val CardWhite      = Color(0xFFFFFFFF)
private val SubtitleGray   = Color(0xFF8895AB)
private val LabelGray      = Color(0xFFA0ABBE)
private val AccentBlue     = Color(0xFF2B5EE8)
private val GpsGreen       = Color(0xFF1A9E6A)
private val GpsDark        = Color(0xFF0E6647)
private val AvatarBg       = Color(0xFFEDC9A8)
private val AvatarFg       = Color(0xFFD4956A)
private val BadgeBg        = Color(0xFFE8ECF8)
private val MapGreen       = Color(0xFFB5CEAF)
private val MapBg          = Color(0xFFF0F4ED)
private val InfoBlue       = Color(0xFFBCC8E8)
private val LocationDot    = Color(0xFF2B5EE8)


@SuppressLint("MissingPermission")
fun getCurrentLocation(
    context: Context,
    onLocation: (Location) -> Unit
) {
    val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    fusedLocationClient.getCurrentLocation(
        Priority.PRIORITY_HIGH_ACCURACY,
        null
    ).addOnSuccessListener { location ->
        location?.let {
            onLocation(it)
        }
    }
}



// ════════════════════════════════════════════════════════════════
//  ROOT SCREEN
// ════════════════════════════════════════════════════════════════
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartLectureScreen(
    subjectId: String,
    navController: NavController,
    viewModel: GetSubjectViewModel,
    lectureViewModel: LectureViewModel = viewModel()
) {

    val context = LocalContext.current

    var currentLocation by remember { mutableStateOf<Location?>(null) }

    // 🔐 Permission launcher
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            getCurrentLocation(context) {
                currentLocation = it
            }
        }
    }

    // 🔄 Load subjects + ask permission
    LaunchedEffect(Unit) {

        if (viewModel.subjects.isEmpty()) {
            viewModel.fetchSubjects(context)
        }

        launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    // 🔄 Loader
    if (viewModel.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    // 🔍 Find subject
    val subject = viewModel.subjects.find { it.id == subjectId }

    if (subject == null) {
        Text("Subject not found: $subjectId")
        return
    }

    // 🎨 UI
    Scaffold(
        containerColor = BgColor,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BgColor),
                title = { Text("My Haajri", color = AccentBlue) }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {

            Text("Start Lecture", fontSize = 30.sp, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(20.dp))

            // 📘 SUBJECT
            Card(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ACTIVE SUBJECT", fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = subject.subject_name,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // 🗺 Fake Map UI
            MapCard()

            Spacer(Modifier.height(20.dp))

            // 📍 LOCATION
            Text("Latitude: ${currentLocation?.latitude ?: "--"}")
            Text("Longitude: ${currentLocation?.longitude ?: "--"}")

            Spacer(Modifier.height(30.dp))

            // 🚀 BUTTON
            Button(
                onClick = {

                    val lat = currentLocation?.latitude ?: return@Button
                    val lng = currentLocation?.longitude ?: return@Button

                    if (!lectureViewModel.isLectureStarted) {

                        // 🚀 START
                        lectureViewModel.startLecture(
                            context,
                            subject.id,
                            lat,
                            lng
                        )

                    } else {

                        // 🛑 END
                        lectureViewModel.endLecture(context,subject.subject_name)
                    }
                },
                enabled = !lectureViewModel.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
            ) {

                if (lectureViewModel.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        if (lectureViewModel.isLectureStarted)
                            "End Lecture"
                        else
                            "Start Lecture"
                    )
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  ACTIVE SUBJECT CARD
// ════════════════════════════════════════════════════════════════
@Composable
fun ActiveSubjectCard() {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(24.dp),
        colors    = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(
                    start = 20.dp, top = 20.dp,
                    end   = 90.dp, bottom = 20.dp
                )
            ) {
                Text(
                    text          = "ACTIVE SUBJECT",
                    fontSize      = 11.sp,
                    fontWeight    = FontWeight.Bold,
                    color         = LabelGray,
                    letterSpacing = 1.2.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text       = "Advanced Data\nStructures",
                    fontSize   = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color      = DarkText,
                    lineHeight = 32.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text     = "Professor Dr. Sarah Jenkins • CS-402",
                    fontSize = 13.sp,
                    color    = SubtitleGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Watermark book icon – bottom right
            Icon(
                imageVector = Icons.Outlined.MenuBook,
                contentDescription = null,
                tint     = Color(0xFFE4E8F0),
                modifier = Modifier
                    .size(80.dp)
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  LOCATION TILE  (shared shell for Campus + GPS)
// ════════════════════════════════════════════════════════════════
@Composable
fun LocationTile(
    modifier: Modifier = Modifier,
    topSlot: @Composable () -> Unit,
    label: String,
    value: String,
    valueColor: Color
) {
    Card(
        modifier  = modifier,
        shape     = RoundedCornerShape(22.dp),
        colors    = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(
                start = 16.dp, top = 18.dp,
                end   = 16.dp, bottom = 18.dp
            )
        ) {
            topSlot()
            Spacer(Modifier.height(14.dp))
            Text(
                text          = label,
                fontSize      = 10.sp,
                fontWeight    = FontWeight.Bold,
                color         = LabelGray,
                letterSpacing = 1.1.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text       = value,
                fontSize   = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color      = valueColor
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  GPS PULSE ICON  (dark green circle with ring)
// ════════════════════════════════════════════════════════════════
@Composable
fun GpsPulseIcon() {
    Box(
        modifier         = Modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(GpsDark),
        contentAlignment = Alignment.Center
    ) {
        // Outer ring
        Canvas(modifier = Modifier.size(34.dp)) {
            drawCircle(
                color  = GpsGreen.copy(alpha = 0.45f),
                radius = size.minDimension / 2f,
                style  = Stroke(width = 3.dp.toPx())
            )
        }
        // Inner filled dot
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(GpsGreen)
        )
    }
}

// ════════════════════════════════════════════════════════════════
//  MAP CARD  (static stylised map)
// ════════════════════════════════════════════════════════════════
@Composable
fun MapCard() {
    Card(
        modifier  = Modifier
            .fillMaxWidth()
            .height(200.dp),
        shape     = RoundedCornerShape(24.dp),
        colors    = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {

            // ── Map background ────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MapBg)
            ) {
                // Draw simple street-grid lines on canvas
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val strokePx = 2.dp.toPx()
                    val roadColor = Color(0xFFFFFFFF)
                    val blockColor = MapGreen

                    // Fill green blocks
                    val blockW = w * 0.55f
                    val blockH = h * 0.70f
                    val bx = (w - blockW) / 2f
                    val by = (h - blockH) / 2f

                    drawRect(
                        color  = blockColor,
                        topLeft = Offset(bx, by),
                        size   = Size(blockW, blockH)
                    )

                    // Main horizontal roads
                    for (i in 1..4) {
                        val y = h * (i / 5f)
                        drawLine(roadColor, Offset(0f, y), Offset(w, y), strokePx * 1.5f)
                    }
                    // Main vertical roads
                    for (i in 1..4) {
                        val x = w * (i / 5f)
                        drawLine(roadColor, Offset(x, 0f), Offset(x, h), strokePx * 1.5f)
                    }
                    // Fine grid on green block
                    for (i in 1..6) {
                        val y = by + blockH * (i / 7f)
                        drawLine(roadColor.copy(alpha = 0.6f), Offset(bx, y), Offset(bx + blockW, y), strokePx * 0.8f)
                    }
                    for (i in 1..6) {
                        val x = bx + blockW * (i / 7f)
                        drawLine(roadColor.copy(alpha = 0.6f), Offset(x, by), Offset(x, by + blockH), strokePx * 0.8f)
                    }
                }

                // Blue location dot in centre
                Box(
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    // Pulse ring
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(LocationDot.copy(alpha = 0.20f))
                            .align(Alignment.Center)
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(LocationDot)
                            .border(2.dp, Color.White, CircleShape)
                            .align(Alignment.Center)
                    )
                }
            }

            // ── Bottom label strip ────────────────────────────────
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter),
                color = CardWhite.copy(alpha = 0.96f),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            ) {
                Row(
                    modifier          = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(LocationDot)
                    )
                    Text(
                        text       = "Main Hall, Block C • 2m Accuracy",
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = DarkText
                    )
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════
//  INFO NOTICE
// ════════════════════════════════════════════════════════════════
@Composable
fun InfoNotice() {
    Row(
        modifier          = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Info,
            contentDescription = null,
            tint     = InfoBlue,
            modifier = Modifier
                .size(18.dp)
                .padding(top = 1.dp)
        )
        Text(
            text       = "By starting the lecture, your location will be verified against the university's geofence. Please ensure your GPS remains active.",
            fontSize   = 13.sp,
            color      = SubtitleGray,
            lineHeight = 20.sp
        )
    }
}

