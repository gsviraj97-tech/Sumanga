package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.ViewModelProvider
import com.example.data.database.AppDatabase
import com.example.data.database.RadarBaselineEntity
import com.example.data.database.RadarSessionEntity
import com.example.data.repository.RadarRepository
import com.example.ui.RadarViewModel
import com.example.ui.RadarViewModelFactory
import com.example.util.Localization
import com.example.ui.theme.BorderMuted
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.RadarDarkCard
import com.example.ui.theme.RadarGlowGreen
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize Room Database & Repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = RadarRepository(database.radarDao())
        
        // Instantiate ViewModel
        val factory = RadarViewModelFactory(repository)
        val viewModel: RadarViewModel by viewModels { factory }
        
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) { innerPadding ->
                    RadarMainScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun RadarMainScreen(
    viewModel: RadarViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sessions by viewModel.sessions.collectAsState()
    val baseline by viewModel.baseline.collectAsState()
    val isExporting by viewModel.isExporting.collectAsState()
    val lang by viewModel.selectedLanguage.collectAsState()
    
    val showAddDialog by viewModel.showAddDialog.collectAsState()
    val showSettingsDialog by viewModel.showSettingsDialog.collectAsState()
    var showCreatorDialog by remember { mutableStateOf(false) }
    
    var activeTab by remember { mutableIntStateOf(0) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // Top Utility Toolbar: Language Selection & Creator Info
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Brand Logo/Details
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "RL",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (lang == "si") "රේඩාර් ලොගර්" else "Radar Logger",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            
            // Toggles
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Language Selection Segment
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // English Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (lang == "en") MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { viewModel.setLanguage("en") }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "EN",
                            color = if (lang == "en") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    
                    // Sinhala Button
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (lang == "si") MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable { viewModel.setLanguage("si") }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "සිංහල",
                            color = if (lang == "si") Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                
                // Creator Profile Button
                IconButton(
                    onClick = { showCreatorDialog = true },
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "About Creator",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // 1. Hero Animated Radar Header Banner
        RadarHeroHeader(
            lang = lang,
            sessionsCount = sessions.size,
            onLogClick = { viewModel.openAddDialog() },
            onSettingsClick = { viewModel.openSettingsDialog() },
            onExportClick = { viewModel.exportAndSharePdf(context) },
            isExporting = isExporting
        )
        
        // 2. Navigation Tabs
        TabRow(
            selectedTabIndex = activeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTab]),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        ) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                modifier = Modifier.testTag("tab_overview"),
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(Localization.translate("tab_subsystems", lang), fontWeight = FontWeight.Bold)
                    }
                }
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                modifier = Modifier.testTag("tab_history"),
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(Localization.translate("tab_history", lang) + " (${sessions.size})", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
        
        // 3. Tab Contents
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (activeTab == 0) {
                SubsystemGridScreen(
                    lang = lang,
                    sessions = sessions,
                    baseline = baseline ?: RadarBaselineEntity()
                )
            } else {
                SessionLogsScreen(
                    lang = lang,
                    sessions = sessions,
                    onEditClick = { viewModel.openAddDialog(it) },
                    onDeleteClick = { viewModel.deleteSession(it.id) {} }
                )
            }
        }
    }
    
    // 4. Overlays & Dialogs
    if (showAddDialog) {
        AddEditSessionDialog(
            lang = lang,
            viewModel = viewModel,
            onDismiss = { viewModel.closeAddDialog() }
        )
    }
    
    if (showSettingsDialog) {
        BaselineSettingsDialog(
            lang = lang,
            viewModel = viewModel,
            onDismiss = { viewModel.closeSettingsDialog() }
        )
    }

    if (showCreatorDialog) {
        CreatorInfoDialog(
            lang = lang,
            onDismiss = { showCreatorDialog = false }
        )
    }
}

@Composable
fun Modifier.fillSome(): Modifier = this.fillMaxSize() // Typos-free filler helper

@Composable
fun RadarHeroHeader(
    lang: String,
    sessionsCount: Int,
    onLogClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onExportClick: () -> Unit,
    isExporting: Boolean
) {
    // Rotating sweep angle animation
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweepTransition")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RadarSweepAngle"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Text Panel
            Column(modifier = Modifier.weight(1.5f)) {
                Text(
                    text = Localization.translate("radar_controller", lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 2.sp
                )
                Text(
                    text = Localization.translate("app_title", lang),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = Localization.translate("app_subtitle", lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(14.dp))
                
                // Primary Action Button Row
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onLogClick,
                        modifier = Modifier.testTag("log_run_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = ButtonDefaults.ContentPadding
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(Localization.translate("btn_log_run", lang), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    
                    IconButton(
                        onClick = onSettingsClick,
                        modifier = Modifier
                            .testTag("baseline_button")
                            .border(1.dp, BorderMuted, RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Baseline Setup", tint = MaterialTheme.colorScheme.primary)
                    }

                    IconButton(
                        onClick = onExportClick,
                        enabled = !isExporting,
                        modifier = Modifier
                            .testTag("export_pdf_button")
                            .border(1.dp, BorderMuted, RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(8.dp))
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.Share, contentDescription = "Export PDF", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            // Right Radar Screen Animation
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF001D36)) // Navy background matching Professional Polish
                    .border(1.dp, BorderMuted, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.width / 2f
                    
                    // Draw concentric radar lines
                    drawCircle(Color(0xFF006495).copy(alpha = 0.25f), radius * 0.75f, style = Stroke(0.5f))
                    drawCircle(Color(0xFF006495).copy(alpha = 0.25f), radius * 0.50f, style = Stroke(0.5f))
                    drawCircle(Color(0xFF006495).copy(alpha = 0.25f), radius * 0.25f, style = Stroke(0.5f))
                    
                    // Crosshair grids
                    drawLine(Color(0xFF006495).copy(alpha = 0.25f), Offset(0f, center.y), Offset(size.width, center.y), 0.5f)
                    drawLine(Color(0xFF006495).copy(alpha = 0.25f), Offset(center.x, 0f), Offset(center.x, size.height), 0.5f)
                    
                    // Calculate sweeping sweep vector end-point
                    val angleRad = Math.toRadians(rotationAngle.toDouble())
                    val endX = (center.x + radius * cos(angleRad)).toFloat()
                    val endY = (center.y + radius * sin(angleRad)).toFloat()
                    
                    // Sweeper lines
                    drawLine(
                        color = Color(0xFF00E5FF).copy(alpha = 0.6f),
                        start = center,
                        end = Offset(endX, endY),
                        strokeWidth = 1.5f,
                        cap = StrokeCap.Round
                    )
                }
                // Glowing radar core dot
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(Color(0xFF00E5FF), CircleShape)
                )
            }
        }
    }
}

@Composable
fun SubsystemGridScreen(
    lang: String,
    sessions: List<RadarSessionEntity>,
    baseline: RadarBaselineEntity
) {
    // Current totals are derived from the latest session run in the database.
    // If the database has zero runs recorded, we show the configured baseline.
    val latest = sessions.firstOrNull()
    
    val gridItems = listOf(
        SubsystemCardData("1. Ops HRS", "Ops Day HRS", latest?.opsDay ?: 0.0, latest?.opsMonth ?: 0.0, latest?.opsTotal ?: baseline.opsTotal, true, "Radar system ON-to-OFF time."),
        SubsystemCardData("2. Antenna HRS", "Antenna HRS", latest?.antennaDay ?: 0.0, latest?.antennaMonth ?: 0.0, latest?.antennaTotal ?: baseline.antennaTotal, true, "Calculated as Ops HRS + 5 mins."),
        SubsystemCardData("3. Gen cool", "Gen cool HRS", null, null, latest?.genCool ?: baseline.genCool, false, "Accumulates Antenna Day HRS with previous Gen cool data."),
        SubsystemCardData("4. MFC 01 HRS", "MFC 01 HRS", latest?.mfc01Day ?: 0.0, latest?.mfc01Month ?: 0.0, latest?.mfc01Total ?: baseline.mfc01Total, true, "Calculated as Ops HRS + 5 mins."),
        SubsystemCardData("5. MFC 02 HRS", "MFC 02 HRS", latest?.mfc02Day ?: 0.0, latest?.mfc02Month ?: 0.0, latest?.mfc02Total ?: baseline.mfc02Total, true, "Calculated as Ops HRS + 5 mins."),
        SubsystemCardData("6. SSD HRS", "SSD HRS", latest?.ssdDay ?: 0.0, latest?.ssdMonth ?: 0.0, latest?.ssdTotal ?: baseline.ssdTotal, true, "Calculated as Ops HRS + 5 mins."),
        SubsystemCardData("7. L Band Duplexer", "L-Band Duplexer", null, null, latest?.lBandDuplexer ?: baseline.lBandDuplexer, false, "Calculates accumulated total using SSD Day HRS."),
        SubsystemCardData("8. CFA HRS", "CFA HRS", latest?.cfaDay ?: 0.0, latest?.cfaMonth ?: 0.0, latest?.cfaTotal ?: baseline.cfaTotal, true, "CFA Transmitter working hours (Manual override)."),
        SubsystemCardData("9. Modulator", "Modulator", null, null, latest?.modulatorTotal ?: baseline.modulatorTotal, false, "Modulator trigger running totals (Manual)."),
        SubsystemCardData("10. Thyratron", "Thyratron", null, null, latest?.thyratronTotal ?: baseline.thyratronTotal, false, "Thyratron transmitter switch tubes (Manual)."),
        SubsystemCardData("11. Filament", "Filament", null, null, latest?.filamentTotal ?: baseline.filamentTotal, false, "Filament heater cathode emission (Manual)."),
        SubsystemCardData("12. Maintenance HRS", "Maintenance HRS", null, null, latest?.maintenanceTotal ?: baseline.maintenanceTotal, false, "Recorded hours under technical maintenance (Manual)."),
        SubsystemCardData("13. TBD", "TBD", null, null, latest?.tbdTotal ?: baseline.tbdTotal, false, "Auxiliary sector accumulator (Manual)."),
        SubsystemCardData("14. EHT", "EHT", null, null, latest?.ehtTotal ?: baseline.ehtTotal, false, "Extra High Tension high-voltage trigger lines (Manual).")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = Localization.translate("system_accumulations", lang),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )
        
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 175.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(gridItems) { item ->
                SubsystemStatCard(lang, item)
            }
        }
    }
}

data class SubsystemCardData(
    val title: String,
    val subtitle: String,
    val dayVal: Double?,
    val monthVal: Double?,
    val totalVal: Double,
    val tripleMode: Boolean,
    val description: String
)

@Composable
fun SubsystemStatCard(lang: String, data: SubsystemCardData) {
    var showInfo by remember { mutableStateOf(false) }
    
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { showInfo = !showInfo }
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Header Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = data.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Details",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = data.subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(10.dp))
            
            if (data.tripleMode && data.dayVal != null && data.monthVal != null) {
                // Shows Day, Month, Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(Localization.translate("day_label", lang), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(String.format(Locale.US, "%.2f", data.dayVal), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(Localization.translate("month_label", lang), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(String.format(Locale.US, "%.2f", data.monthVal), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    Column {
                        Text(Localization.translate("total_label", lang), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(String.format(Locale.US, "%.2f", data.totalVal), fontSize = 12.sp, color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Black)
                    }
                }
            } else {
                // Running Single Total
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(Localization.translate("status", lang), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Localization.translate("active", lang), fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(Localization.translate("cumulative_total", lang), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = String.format(Locale.US, "%.2f Hrs", data.totalVal),
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            
            AnimatedVisibility(visible = showInfo) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(BorderMuted))
                    Text(
                        text = data.description,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SessionLogsScreen(
    lang: String,
    sessions: List<RadarSessionEntity>,
    onEditClick: (RadarSessionEntity) -> Unit,
    onDeleteClick: (RadarSessionEntity) -> Unit
) {
    if (sessions.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CalendarToday,
                contentDescription = null,
                tint = BorderMuted,
                modifier = Modifier.size(54.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = Localization.translate("no_sessions", lang),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = Localization.translate("no_sessions_desc", lang),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
                lineHeight = 16.sp
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sessions, key = { it.id }) { session ->
                SessionCard(
                    lang = lang,
                    session = session,
                    onEditClick = onEditClick,
                    onDeleteClick = onDeleteClick
                )
            }
        }
    }
}

@Composable
fun SessionCard(
    lang: String,
    session: RadarSessionEntity,
    onEditClick: (RadarSessionEntity) -> Unit,
    onDeleteClick: (RadarSessionEntity) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Row: Date & Time Run
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = session.date,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 16.sp
                    )
                }
                
                Text(
                    text = "${session.onTime} - ${session.offTime}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 14.sp
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Subsystems Summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = String.format(Locale.US, Localization.translate("ops_duration", lang), session.opsDay),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (expanded) Localization.translate("collapse", lang) else Localization.translate("view_details", lang),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
            
            if (session.notes.isNotEmpty()) {
                Text(
                    text = String.format(Locale.US, Localization.translate("remarks", lang), session.notes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    Spacer(modifier = Modifier.height(1.dp).fillMaxWidth().background(BorderMuted))
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Text(
                        text = Localization.translate("detailed_sector", lang),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = 1.sp
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    val details = listOf(
                        "Ops HRS" to session.opsDay,
                        "Antenna HRS" to session.antennaDay,
                        "Gen cool" to session.antennaDay, // Adding/accumulating Antenna
                        "MFC 01 HRS" to session.mfc01Day,
                        "MFC 02 HRS" to session.mfc02Day,
                        "SSD HRS" to session.ssdDay,
                        "L Band Duplexer" to session.ssdDay, // Adding/accumulating SSD
                        "CFA HRS" to session.cfaDay,
                        "Modulator" to session.modulatorDay,
                        "Thyratron" to session.thyratronDay,
                        "Filament" to session.filamentDay,
                        "Maintenance HRS" to session.maintenanceDay,
                        "TBD" to session.tbdDay,
                        "EHT" to session.ehtDay
                    )
                    
                    // Display details in 2 columns
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in details.indices step 2) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(details[i].first, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(String.format(Locale.US, "%.2f", details[i].second), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, fontFamily = FontFamily.Monospace)
                                }
                                Spacer(modifier = Modifier.width(20.dp))
                                if (i + 1 < details.size) {
                                    Row(modifier = Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(details[i + 1].first, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(String.format(Locale.US, "%.2f", details[i + 1].second), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, fontFamily = FontFamily.Monospace)
                                    }
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    // Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = { onEditClick(session) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(Localization.translate("btn_edit", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        Button(
                            onClick = { onDeleteClick(session) },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = Color.White),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(Localization.translate("btn_delete", lang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddEditSessionDialog(
    lang: String,
    viewModel: RadarViewModel,
    onDismiss: () -> Unit
) {
    val date by viewModel.formDate.collectAsState()
    val onTime by viewModel.formOnTime.collectAsState()
    val offTime by viewModel.formOffTime.collectAsState()
    val notes by viewModel.formNotes.collectAsState()
    val editingId by viewModel.editingSessionId.collectAsState()
    
    // Day hours states
    val opsDay by viewModel.formOpsDay.collectAsState()
    val antennaDay by viewModel.formAntennaDay.collectAsState()
    val mfc01Day by viewModel.formMfc01Day.collectAsState()
    val mfc02Day by viewModel.formMfc02Day.collectAsState()
    val ssdDay by viewModel.formSsdDay.collectAsState()
    val cfaDay by viewModel.formCfaDay.collectAsState()
    
    val modulatorDay by viewModel.formModulatorDay.collectAsState()
    val thyratronDay by viewModel.formThyratronDay.collectAsState()
    val filamentDay by viewModel.formFilamentDay.collectAsState()
    val maintenanceDay by viewModel.formMaintenanceDay.collectAsState()
    val tbdDay by viewModel.formTbdDay.collectAsState()
    val ehtDay by viewModel.formEhtDay.collectAsState()
    
    var manualMode by remember { mutableStateOf(false) }
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header Title
                Text(
                    text = if (editingId == 0) Localization.translate("dialog_title_new", lang) else Localization.translate("dialog_title_edit", lang),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    letterSpacing = 1.sp
                )
                Text(
                    text = if (lang == "si") "වේලාවන් අනුව උප පද්ධති ස්වයංක්‍රීයව ගණනය කෙරේ." else "Times will auto-calculate sector runtimes. Toggle Manual Override if needed.",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Form Fields (Scrollable list of inputs)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Date, ON Time, OFF Time
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = date,
                            onValueChange = { viewModel.formDate.value = it },
                            label = { Text(Localization.translate("label_date", lang)) },
                            modifier = Modifier.weight(1.2f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = onTime,
                            onValueChange = { 
                                viewModel.formOnTime.value = it
                                if (!manualMode) viewModel.recalculateFormValues()
                            },
                            label = { Text(Localization.translate("label_on_time", lang)) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                        OutlinedTextField(
                            value = offTime,
                            onValueChange = { 
                                viewModel.formOffTime.value = it
                                if (!manualMode) viewModel.recalculateFormValues()
                            },
                            label = { Text(Localization.translate("label_off_time", lang)) },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }

                    // Auto Calculation Trigger Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { 
                                manualMode = !manualMode 
                            }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp))
                                    .background(
                                        if (manualMode) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        RoundedCornerShape(3.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(Localization.translate("label_manual_override", lang), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                        
                        OutlinedButton(
                            onClick = { viewModel.recalculateFormValues() },
                            shape = RoundedCornerShape(6.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (lang == "si") "ස්වයං-ගණනය" else "Auto-Calc", fontSize = 10.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(4.dp).fillMaxWidth().background(BorderMuted))
                    
                    // Sector Day Runtimes
                    Text(
                        text = if (lang == "si") "උප පද්ධති දෛනික වැඩ කරන වේලාවන්" else "SUPSYSTEM DAY WORKING HOURS",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )

                    // Triple sectors: Ops, Antenna, MFC1, MFC2, SSD, CFA
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = opsDay,
                            onValueChange = { if (manualMode) viewModel.formOpsDay.value = it },
                            label = { Text("1. Ops Day Hrs") },
                            enabled = manualMode,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                        OutlinedTextField(
                            value = antennaDay,
                            onValueChange = { if (manualMode) viewModel.formAntennaDay.value = it },
                            label = { Text("2. Antenna Day") },
                            enabled = manualMode,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = mfc01Day,
                            onValueChange = { if (manualMode) viewModel.formMfc01Day.value = it },
                            label = { Text("4. MFC 01 Day") },
                            enabled = manualMode,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                        OutlinedTextField(
                            value = mfc02Day,
                            onValueChange = { if (manualMode) viewModel.formMfc02Day.value = it },
                            label = { Text("5. MFC 02 Day") },
                            enabled = manualMode,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ssdDay,
                            onValueChange = { if (manualMode) viewModel.formSsdDay.value = it },
                            label = { Text("6. SSD Day") },
                            enabled = manualMode,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                        OutlinedTextField(
                            value = cfaDay,
                            onValueChange = { viewModel.formCfaDay.value = it },
                            label = { Text("8. CFA Day (Manual)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }

                    // Single running sectors: Modulator, Thyratron, Filament, Maintenance, TBD, EHT
                    Spacer(modifier = Modifier.height(4.dp).fillMaxWidth().background(BorderMuted))
                    Text(
                        text = if (lang == "si") "තනි ධාවන සමුච්චිත එකතු කිරීම්" else "SINGLE RUNNING TOTAL ADDITIONS (DAY)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary,
                        letterSpacing = 1.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = modulatorDay,
                            onValueChange = { viewModel.formModulatorDay.value = it },
                            label = { Text("9. Modulator Day") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                        OutlinedTextField(
                            value = thyratronDay,
                            onValueChange = { viewModel.formThyratronDay.value = it },
                            label = { Text("10. Thyratron") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = filamentDay,
                            onValueChange = { viewModel.formFilamentDay.value = it },
                            label = { Text("11. Filament") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                        OutlinedTextField(
                            value = maintenanceDay,
                            onValueChange = { viewModel.formMaintenanceDay.value = it },
                            label = { Text("12. Maintenance") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tbdDay,
                            onValueChange = { viewModel.formTbdDay.value = it },
                            label = { Text("13. TBD") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                        OutlinedTextField(
                            value = ehtDay,
                            onValueChange = { viewModel.formEhtDay.value = it },
                            label = { Text("14. EHT") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp).fillMaxWidth().background(BorderMuted))

                    // Notes Field
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { viewModel.formNotes.value = it },
                        label = { Text(Localization.translate("label_notes", lang)) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = BorderMuted)
                    )
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                // Footer buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Localization.translate("btn_cancel", lang), color = MaterialTheme.colorScheme.primary)
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = { 
                            viewModel.saveSession {} 
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Localization.translate("btn_save", lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BaselineSettingsDialog(
    lang: String,
    viewModel: RadarViewModel,
    onDismiss: () -> Unit
) {
    val bOps by viewModel.baseOps.collectAsState()
    val bAntenna by viewModel.baseAntenna.collectAsState()
    val bGenCool by viewModel.baseGenCool.collectAsState()
    val bMfc01 by viewModel.baseMfc01.collectAsState()
    val bMfc02 by viewModel.baseMfc02.collectAsState()
    val bSsd by viewModel.baseSsd.collectAsState()
    val bLBand by viewModel.baseLBand.collectAsState()
    val bCfa by viewModel.baseCfa.collectAsState()
    val bModulator by viewModel.baseModulator.collectAsState()
    val bThyratron by viewModel.baseThyratron.collectAsState()
    val bFilament by viewModel.baseFilament.collectAsState()
    val bMaintenance by viewModel.baseMaintenance.collectAsState()
    val bTbd by viewModel.baseTbd.collectAsState()
    val bEht by viewModel.baseEht.collectAsState()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Build, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Localization.translate("baseline_title", lang),
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = Localization.translate("baseline_desc", lang),
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Fields Scrollable List
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bOps,
                            onValueChange = { viewModel.baseOps.value = it },
                            label = { Text("1. Ops Total") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bAntenna,
                            onValueChange = { viewModel.baseAntenna.value = it },
                            label = { Text("2. Antenna Total") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bGenCool,
                            onValueChange = { viewModel.baseGenCool.value = it },
                            label = { Text("3. Gen Cool") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bMfc01,
                            onValueChange = { viewModel.baseMfc01.value = it },
                            label = { Text("4. MFC 01 Total") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bMfc02,
                            onValueChange = { viewModel.baseMfc02.value = it },
                            label = { Text("5. MFC 02 Total") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bSsd,
                            onValueChange = { viewModel.baseSsd.value = it },
                            label = { Text("6. SSD Total") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bLBand,
                            onValueChange = { viewModel.baseLBand.value = it },
                            label = { Text("7. L Band Duplexer") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bCfa,
                            onValueChange = { viewModel.baseCfa.value = it },
                            label = { Text("8. CFA Total") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bModulator,
                            onValueChange = { viewModel.baseModulator.value = it },
                            label = { Text("9. Modulator") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bThyratron,
                            onValueChange = { viewModel.baseThyratron.value = it },
                            label = { Text("10. Thyratron") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bFilament,
                            onValueChange = { viewModel.baseFilament.value = it },
                            label = { Text("11. Filament") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bMaintenance,
                            onValueChange = { viewModel.baseMaintenance.value = it },
                            label = { Text("12. Maintenance") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bTbd,
                            onValueChange = { viewModel.baseTbd.value = it },
                            label = { Text("13. TBD") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bEht,
                            onValueChange = { viewModel.baseEht.value = it },
                            label = { Text("14. EHT") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(14.dp))
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Localization.translate("btn_cancel", lang), color = MaterialTheme.colorScheme.primary)
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = { viewModel.saveBaselineSettings {} },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(Localization.translate("btn_save_baselines", lang), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CreatorInfoDialog(
    lang: String,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderMuted),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Icon
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = Localization.translate("creator_title", lang),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = Localization.translate("creator_label", lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 2.dp, bottom = 16.dp)
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Details Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Name Row
                        Column {
                            Text(
                                text = Localization.translate("creator_name_label", lang).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = Localization.translate("creator_name", lang),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        // Email Row
                        Column {
                            Text(
                                text = Localization.translate("creator_email_label", lang).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = Localization.translate("creator_email", lang),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        // Phone Row
                        Column {
                            Text(
                                text = Localization.translate("creator_phone_label", lang).uppercase(),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = Localization.translate("creator_phone", lang),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(Localization.translate("btn_cancel", lang), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

