package com.example.ui

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Assessment
import com.example.data.AuditLog
import com.example.data.ChatMessage
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ObserverScreen(
    viewModel: ClinicalObserverViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()

    // 1. Collect flows
    val assessments by viewModel.assessments.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val patientState by viewModel.patientStatus.collectAsState()

    // 2. Navigation Tab Selection state
    var selectedTab by remember { mutableStateOf("dashboard") }

    // Form inputs state
    var inputPain by remember { mutableStateOf(3f) }
    var inputDyspnea by remember { mutableStateOf("Absent") }
    var inputRespRate by remember { mutableStateOf("18") }
    var inputAccessory by remember { mutableStateOf("Negative") }
    var inputNotes by remember { mutableStateOf("") }

    // Chat scroll controller
    val chatListState = rememberLazyListState()

    // Automatically scroll chat to bottom when messages list size changes
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(BentoLavender, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "JS",
                                color = BentoDarkPurple,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Jeremiah Smith",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Ref: #PAL-9942",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .background(
                                color = BentoLavender,
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(Color(0xFF10B981), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "LIVE LINK",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoDarkPurple,
                            letterSpacing = 0.5.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = BentoCardBg,
                tonalElevation = 0.dp
            ) {
                // Dashboard
                NavigationBarItem(
                    selected = selectedTab == "dashboard",
                    onClick = { selectedTab = "dashboard" },
                    icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_btn_dashboard")
                )
                // Observe
                NavigationBarItem(
                    selected = selectedTab == "observe",
                    onClick = { selectedTab = "observe" },
                    icon = { Icon(Icons.Default.Healing, contentDescription = "Observe") },
                    label = { Text("Observe", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_btn_observe")
                )
                // Comms
                NavigationBarItem(
                    selected = selectedTab == "comms",
                    onClick = { selectedTab = "comms" },
                    icon = { Icon(Icons.Default.Forum, contentDescription = "Comms") },
                    label = { Text("Comms", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_btn_comms")
                )
                // Logs
                NavigationBarItem(
                    selected = selectedTab == "logs",
                    onClick = { selectedTab = "logs" },
                    icon = { Icon(Icons.Default.ListAlt, contentDescription = "Logs") },
                    label = { Text("Logs", fontSize = 10.sp) },
                    modifier = Modifier.testTag("nav_btn_logs")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    fadeIn() with fadeOut()
                },
                label = "TabTransition"
            ) { targetTab ->
                when (targetTab) {
                    "dashboard" -> {
                        DashboardView(
                            patientState = patientState,
                            assessments = assessments,
                            onLogProtocolClick = { protocol ->
                                viewModel.logProtocol(protocol)
                                Toast.makeText(context, "$protocol standard sequence logged.", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    "observe" -> {
                        ObserveFormView(
                            painValue = inputPain,
                            onPainChanged = { inputPain = it },
                            dyspnea = inputDyspnea,
                            onDyspneaChanged = { inputDyspnea = it },
                            respRate = inputRespRate,
                            onRespRateChanged = { inputRespRate = it },
                            accessory = inputAccessory,
                            onAccessoryChanged = { inputAccessory = it },
                            notes = inputNotes,
                            onNotesChanged = { inputNotes = it },
                            onSubmit = {
                                val rateNum = inputRespRate.toIntOrNull() ?: 18
                                viewModel.commitAssessment(
                                    pain = inputPain.toInt(),
                                    dyspnea = inputDyspnea,
                                    rr = rateNum,
                                    accessory = inputAccessory,
                                    notes = inputNotes
                                )
                                keyboardController?.hide()
                                Toast.makeText(context, "Clinical entry committed successfully.", Toast.LENGTH_LONG).show()
                                // Reset fields
                                inputPain = 3f
                                inputDyspnea = "Absent"
                                inputRespRate = "18"
                                inputAccessory = "Negative"
                                inputNotes = ""
                                // Redirect to dashboard
                                selectedTab = "dashboard"
                            }
                        )
                    }

                    "comms" -> {
                        CommsView(
                            chatMessages = chatMessages,
                            chatListState = chatListState,
                            onEscalateClick = {
                                viewModel.escalateAlert()
                                Toast.makeText(context, "Emergency Telemetry alerts broadcasted.", Toast.LENGTH_LONG).show()
                            },
                            onSendMessage = { text ->
                                viewModel.sendChatMessage(text)
                            }
                        )
                    }

                    "logs" -> {
                        LogsView(auditLogs = auditLogs)
                    }
                }
            }
        }
    }
}

// ==========================================
// VIEW 1: DASHBOARD
// ==========================================
@Composable
fun DashboardView(
    patientState: PatientState,
    assessments: List<Assessment>,
    onLogProtocolClick: (String) -> Unit
) {
    val context = LocalContext.current
    
    val latestAssessment = remember(assessments) {
        assessments.maxByOrNull { it.timestamp }
    }
    
    val painValue = latestAssessment?.painIntensity ?: 2
    val respRateValue = latestAssessment?.respiratoryRate ?: 16
    val dyspneaValue = latestAssessment?.dyspneaStatus ?: "Absent"
    val accessoryValue = latestAssessment?.accessoryMuscle ?: "Negative"
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Bento Panel 1: 7-Day Trend (Hero Grid Block)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoCardBg),
            border = BorderStroke(1.dp, BentoLightGrey.copy(alpha = 0.3f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Analytics,
                            contentDescription = null,
                            tint = BentoMediumGrey,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "7D COMFORT TREND",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = BentoMediumGrey,
                            letterSpacing = 1.sp
                        )
                    }
                    
                    Surface(
                        color = BentoPrimary,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "STABLE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                SymptomTrendLineChart(
                    assessments = assessments,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Patient status stabilized. Pain management protocol highly responsive.",
                    fontSize = 12.sp,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                    color = BentoMediumGrey,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        // Bento Panels 2 & 3: Side-by-side Bento Grid Row!
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Bento Box 2: Current Pain (Solid Deep Purple Card)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoPrimary),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PAIN (NRS)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f),
                        letterSpacing = 0.5.sp
                    )
                    
                    val formattedPain = if (painValue < 10) "0$painValue" else "$painValue"
                    Text(
                        text = formattedPain,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Light,
                        color = Color.White,
                        lineHeight = 38.sp
                    )
                    
                    // Simple progress pill
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(3.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = (painValue.toFloat() / 10f).coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(Color.White, RoundedCornerShape(3.dp))
                        )
                    }
                    
                    val comfortText = when {
                        painValue <= 3 -> "Satisfactory"
                        painValue <= 6 -> "Mild Distress"
                        else -> "Severe Distress"
                    }
                    Text(
                        text = comfortText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            
            // Bento Box 3: Respiratory Status (Light Purple Card)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(160.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = BentoLavender),
                border = BorderStroke(1.dp, BentoAccent.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "BREATHING",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoDarkPurple,
                        letterSpacing = 0.5.sp
                    )
                    
                    Text(
                        text = "$respRateValue bpm",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = BentoDarkPurple
                    )
                    
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(BentoDarkPurple, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Depth: Regular",
                                fontSize = 10.sp,
                                color = BentoDarkPurple,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .background(BentoDarkPurple, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pattern: Stable",
                                fontSize = 10.sp,
                                color = BentoDarkPurple,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
        
        // Bento Box 4: Next Intervention / Protocol Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onLogProtocolClick("Subcutaneous Medication") },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = BentoWhite),
            border = BorderStroke(2.dp, BentoPrimary)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(BentoPrimary.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = "Medical",
                            tint = BentoPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "NEXT PROTOCOL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BentoMediumGrey,
                            letterSpacing = 0.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Subcutaneous Morphine",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = BentoText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Due at 18:00 (In 42m)",
                            fontSize = 11.sp,
                            color = BentoPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Log Protocol",
                    tint = BentoMediumGrey,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// Symptom Line Chart Component
@Composable
fun SymptomTrendLineChart(
    assessments: List<Assessment>,
    modifier: Modifier = Modifier
) {
    if (assessments.isEmpty()) {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No clinical telemetry recorded.",
                fontSize = 12.sp,
                color = BentoMediumGrey
            )
        }
        return
    }

    // We take the latest 7 assessments, sorted ASC by date to render left-to-right
    val chartData = remember(assessments) {
        assessments.sortedBy { it.timestamp }.takeLast(7)
    }

    val maxVal = 10f
    val mainColor = BentoPrimary
    val gridColor = BentoLightGrey

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // Padding adjustments inside Canvas
        val leftPadding = 40f
        val rightPadding = 25f
        val topPadding = 30f
        val bottomPadding = 40f

        val chartWidth = width - leftPadding - rightPadding
        val chartHeight = height - topPadding - bottomPadding

        // 1. Draw horizontal grid lines & text values (0, 3, 5, 8, 10 for Pain NRS)
        val gridLines = listOf(0, 3, 5, 8, 10)
        gridLines.forEach { index ->
            val ratio = index.toFloat() / maxVal
            val y = topPadding + (chartHeight - (ratio * chartHeight))
            
            // Grid line
            drawLine(
                color = gridColor.copy(alpha = 0.3f),
                start = Offset(leftPadding, y),
                end = Offset(width - rightPadding, y),
                strokeWidth = 1f
            )
        }

        // 2. Map coordinates for line
        if (chartData.isNotEmpty()) {
            val points = mutableListOf<Offset>()
            val xSteps = if (chartData.size > 1) chartWidth / (chartData.size - 1) else chartWidth

            chartData.forEachIndexed { index, item ->
                val x = leftPadding + (index * xSteps)
                val yRatio = item.painIntensity.toFloat() / maxVal
                val y = topPadding + (chartHeight - (yRatio * chartHeight))
                points.add(Offset(x, y))
            }

            // Draw Area Gradient Path under the curve
            if (points.size > 1) {
                val fillPath = Path().apply {
                    moveTo(points.first().x, topPadding + chartHeight)
                    points.forEach { pt ->
                        lineTo(pt.x, pt.y)
                    }
                    lineTo(points.last().x, topPadding + chartHeight)
                    close()
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(mainColor.copy(alpha = 0.25f), Color.Transparent),
                        startY = topPadding,
                        endY = topPadding + chartHeight
                    )
                )
            }

            // Draw connecting lines
            for (i in 0 until points.size - 1) {
                drawLine(
                    color = mainColor,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 8f,
                    cap = StrokeCap.Round
                )
            }

            // Draw circular handles & text indicators
            points.forEachIndexed { idx, pt ->
                // Outer circle wrapper
                drawCircle(
                    color = Color.White,
                    radius = 12f,
                    center = pt
                )
                
                // Core circle
                drawCircle(
                    color = when {
                        chartData[idx].painIntensity >= 7 -> ComfortRed
                        chartData[idx].painIntensity >= 4 -> ComfortAmber
                        else -> ComfortEmerald
                    },
                    radius = 8f,
                    center = pt
                )
            }
        }
    }

    // Weekday labels below Canvas in Compose
    val dates = remember(chartData) {
        val sdf = SimpleDateFormat("E", Locale.getDefault())
        chartData.map { sdf.format(Date(it.timestamp)) }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 18.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        dates.forEach { dayText ->
            Text(
                text = dayText,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = BentoMediumGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(36.dp)
            )
        }
    }
}


// ==========================================
// VIEW 2: CLINICAL ASSESSMENT ENTRY FORM
// ==========================================
@Composable
fun ObserveFormView(
    painValue: Float,
    onPainChanged: (Float) -> Unit,
    dyspnea: String,
    onDyspneaChanged: (String) -> Unit,
    respRate: String,
    onRespRateChanged: (String) -> Unit,
    accessory: String,
    onAccessoryChanged: (String) -> Unit,
    notes: String,
    onNotesChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Form Title
        Text(
            text = "Clinical Assessment Entry",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // 1. Pain intensity
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Slate200)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "1. Pain Intensity (NRS 0-10)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate700
                )
                
                Slider(
                    value = painValue,
                    onValueChange = onPainChanged,
                    valueRange = 0f..10f,
                    steps = 9,
                    colors = SliderDefaults.colors(
                        thumbColor = Slate800,
                        activeTrackColor = Slate800,
                        inactiveTrackColor = Slate200
                    ),
                    modifier = Modifier.testTag("slider_pain")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("0 (None)", fontSize = 11.sp, color = Slate400, fontWeight = FontWeight.SemiBold)
                    
                    Box(
                        modifier = Modifier
                            .background(Slate200, RoundedCornerShape(4.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = painValue.toInt().toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate800
                        )
                    }

                    Text("10 (Severe)", fontSize = 11.sp, color = Slate400, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // 2. Respiratory status
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Slate200)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "2. Respiratory Status",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate700
                )

                // Dyspnea Segmented Pills
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Dyspnea metric:", fontSize = 12.sp, color = Slate400)
                    
                    val options = listOf("Absent", "Mild", "Moderate", "Severe")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        options.forEach { option ->
                            val selected = option == dyspnea
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) Slate800 else Slate50)
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) Slate800 else Slate200,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { onDyspneaChanged(option) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("dyspnea_pill_$option")
                            ) {
                                Text(
                                    text = if (option == "Absent") "Absent - Normal" else option,
                                    color = if (selected) Color.White else Slate700,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Divider(color = Slate200)

                // Sub-grid respiratory values
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Resp Rate (bpm)", fontSize = 12.sp, color = Slate400)
                        
                        OutlinedTextField(
                            value = respRate,
                            onValueChange = { newVal ->
                                if (newVal.all { it.isDigit() } && newVal.length <= 3) {
                                    onRespRateChanged(newVal)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_resp_rate"),
                            textStyle = TextStyle(fontSize = 14.sp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Accessory Muscle", fontSize = 12.sp, color = Slate400)
                        
                        val options = listOf("Negative", "Intermittent")
                        var expanded by remember { mutableStateOf(false) }

                        Box {
                            OutlinedButton(
                                onClick = { expanded = true },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Slate400),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("accessory_dropdown_trigger")
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = accessory,
                                        fontSize = 13.sp,
                                        color = Slate800,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(
                                        Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = Slate700,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(Color.White)
                            ) {
                                options.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option, fontSize = 13.sp) },
                                        onClick = {
                                            onAccessoryChanged(option)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Narrative Clinical Notes
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Slate200)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "3. Clinical Narrative Notes",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate700
                )
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = onNotesChanged,
                    placeholder = { Text("Enter detail records or nurse visual responses here...", fontSize = 12.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .testTag("input_notes"),
                    maxLines = 4,
                    shape = RoundedCornerShape(8.dp),
                    textStyle = TextStyle(fontSize = 13.sp)
                )
            }
        }

        // Submit Button
        Button(
            onClick = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("commit_record_btn"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Slate800,
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Commit to Patient Record",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
        }
    }
}


// ==========================================
// VIEW 3: COMMS (CHAT & EMERGENCY ALERT)
// ==========================================
@Composable
fun CommsView(
    chatMessages: List<ChatMessage>,
    chatListState: LazyListState,
    onEscalateClick: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    var textMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Red Emergency Warning / Alert escalation Box
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = ComfortAmberBg),
            border = BorderStroke(1.dp, ComfortAmber)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Protocol Escalation",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = ComfortAmberText
                )
                
                Button(
                    onClick = onEscalateClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .testTag("escalate_to_physician_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ComfortAmberText,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Escalate Alert To Physician", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Live Chat Container
        Box(
            modifier = Modifier
                .weight(1f)
                .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header of conversation
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate50)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Coordination Stream",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate700
                    )
                }

                Divider(color = Slate200)

                // Chat stream scroll area
                LazyColumn(
                    state = chatListState,
                    modifier = Modifier
                        .weight(1f)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chatMessages) { msg ->
                        ChatBubble(message = msg)
                    }
                }

                Divider(color = Slate200)

                // Input bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Slate50)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = textMessage,
                        onValueChange = { textMessage = it },
                        placeholder = { Text("Type coordination note...", fontSize = 12.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_text"),
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        textStyle = TextStyle(fontSize = 13.sp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    IconButton(
                        onClick = {
                            if (textMessage.isNotBlank()) {
                                onSendMessage(textMessage)
                                textMessage = ""
                            }
                        },
                        modifier = Modifier
                            .background(Slate800, CircleShape)
                            .testTag("chat_send_btn")
                    ) {
                        Icon(
                            Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val isMe = !message.isPhysician

    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    val timeStr = sdf.format(Date(message.timestamp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        // Broadcaster title
        Text(
            text = message.senderName,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Slate400,
            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
        )

        // Bubble body
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 12.dp,
                        topEnd = 12.dp,
                        bottomStart = if (isMe) 12.dp else 0.dp,
                        bottomEnd = if (isMe) 0.dp else 12.dp
                    )
                )
                .background(if (isMe) Slate800 else Slate200)
                .padding(10.dp)
        ) {
            Column {
                Text(
                    text = message.messageText,
                    fontSize = 12.sp,
                    color = if (isMe) Color.White else Slate800
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = timeStr,
                    fontSize = 8.sp,
                    color = if (isMe) Color.White.copy(alpha = 0.6f) else Slate400,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}


// ==========================================
// VIEW 4: SYSTEM AUDIT LOGS
// ==========================================
@Composable
fun LogsView(auditLogs: List<AuditLog>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header
        Text(
            text = "Audit Logs",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (auditLogs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No logs currently tracked.", color = Slate400, fontSize = 12.sp)
                    }
                }
            } else {
                items(auditLogs) { log ->
                    LogItemCard(log = log)
                }
            }
        }
    }
}

@Composable
fun LogItemCard(log: AuditLog) {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    val timeStr = sdf.format(Date(log.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (log.isAlert) ComfortRedBg else Color.White
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (log.isAlert) ComfortRed else Slate200
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(8.dp)
                    .background(
                        color = if (log.isAlert) ComfortRed else ComfortEmerald,
                        shape = CircleShape
                    )
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.actorName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (log.isAlert) ComfortRedText else Slate950
                    )
                    Text(
                        text = timeStr,
                        fontSize = 9.sp,
                        color = Slate400
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = log.actionDescription,
                    fontSize = 11.sp,
                    color = if (log.isAlert) ComfortRedText else Slate700,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
