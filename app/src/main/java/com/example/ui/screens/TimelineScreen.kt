package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.GlowUpViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TimelineScreen(viewModel: GlowUpViewModel) {
    val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()
    val premiumUnlocked by viewModel.premiumUnlocked.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()

    // Exporting video simulation states
    var exportingVideo by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableStateOf(0f) }
    var exportComplete by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }

    // Start video timeline compile
    LaunchedEffect(exportingVideo) {
        if (exportingVideo) {
            exportComplete = false
            exportProgress = 0f
            for (i in 1..100) {
                exportProgress = i / 100f
                delay(30) // ~3 seconds total render
            }
            exportComplete = true
            exportingVideo = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- Header Block ---
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "AURA TIMELINE",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GlowPremiumGold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Glow-Up Journey",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
            }
            
            IconButton(
                onClick = { viewModel.clearAllProgressHistory() },
                modifier = Modifier.testTag("reset_history_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset Timeline data", tint = GlowRose)
            }
        }

        // --- Viral Export Video Feature Card (Editorial Aesthetic) ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(GlowPremiumGold.copy(0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("VIRAL EXPORT", fontSize = 10.sp, color = GlowPremiumGold, fontWeight = FontWeight.Bold)
                    }

                    Icon(Icons.Default.OndemandVideo, contentDescription = null, tint = GlowCyan)
                }

                Text(
                    text = "TikTok / Reels Aesthetic Compiler",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextWhite
                )

                Text(
                    text = "Animate your transformations from Day 1 to peak scores. Adds smooth panning, metric widgets, and rhythmic bass slide overlays automatically.",
                    fontSize = 12.sp,
                    color = TextMuted,
                    lineHeight = 18.sp
                )

                Button(
                    onClick = { showExportDialog = true ; exportingVideo = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("compile_video_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GlowCyan, contentColor = SpaceBlack)
                ) {
                    Icon(Icons.Default.MovieFilter, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("GENERATE TRANSFORMATION VIDEO", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        Text(
            text = "CHRONOLOGICAL SCAN history",
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 1.5.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        if (allProgress.isEmpty()) {
            // Empty view fallback
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.History, contentDescription = null, tint = TextMuted, modifier = Modifier.size(48.dp))
                    Text("No scans recorded yet.", fontSize = 15.sp, color = TextWhite)
                    Text("Visit Scanner tab to analyze selfie & build timeline.", fontSize = 12.sp, color = TextMuted)
                }
            }
        } else {
            // Chronological list showing line connectors beautifully
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                allProgress.forEachIndexed { index, progress ->
                    val isLast = index == allProgress.size - 1

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Timeline Left Indicator Dot & Line Connector
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(32.dp)
                        ) {
                            // Active glowing circle dot
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(GlowPremiumGold)
                                    .border(4.dp, CardDark, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(SpaceBlack))
                            }

                            // Connecting Line Below
                            if (!isLast) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(110.dp)
                                        .background(BorderDark)
                                )
                            }
                        }

                        // Right Card content containing info (Editorial Aesthetic)
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CardDark)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = progress.dateLabel,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = TextWhite
                                        )
                                        Text(
                                            text = progress.presetType,
                                            fontSize = 11.sp,
                                            color = TextMuted
                                        )
                                    }

                                    // Score bubble indicator
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(GlowPremiumGold.copy(0.1f))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "AURA ${progress.overallScore}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            color = GlowPremiumGold
                                        )
                                    }
                                }

                                Text(
                                    text = progress.analysisText,
                                    fontSize = 12.sp,
                                    color = TextWhite.copy(0.8f),
                                    lineHeight = 18.sp,
                                    maxLines = 2
                                )

                                Divider(color = BorderDark, thickness = 1.dp)

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Colors: " + progress.outfitColor,
                                        fontSize = 11.sp,
                                        color = GlowCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    // Quick Delete Icon
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Delete entries",
                                        tint = TextMuted,
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { viewModel.deleteScanProgress(progress.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Export Simulation Dialog Modal ---
        if (showExportDialog) {
            AlertDialog(
                onDismissRequest = { if (!exportingVideo) showExportDialog = false },
                title = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MovieFilter, contentDescription = null, tint = GlowCyan)
                        Text(
                            text = "Video Compiler Engine",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (exportingVideo) {
                            Text("Compiling transformation scans...", color = TextWhite)
                            
                            // Progress bar
                            LinearProgressIndicator(
                                progress = { exportProgress },
                                modifier = Modifier.fillMaxWidth().height(6.dp),
                                color = GlowCyan,
                                trackColor = BorderDark
                            )

                            // Simulated compiling actions text
                            val statusText = when {
                                exportProgress < 0.25f -> "• Slicing photos from timeline database..."
                                exportProgress < 0.5f -> "• Adjusting face symmetry alignment anchors..."
                                exportProgress < 0.75f -> "• Rendering glowing Aura overlay bars..."
                                else -> "• Syncing dynamic bass soundtrack sequence..."
                            }
                            Text(statusText, fontSize = 12.sp, color = GlowPremiumGold, textAlign = TextAlign.Center)
                        } else if (exportComplete) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(GlowGreen.copy(0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.DownloadDone, contentDescription = null, tint = GlowGreen, modifier = Modifier.size(36.dp))
                            }

                            Text(
                                text = "Aesthetic transformation video is compiled and ready for sharing on TikTok / Reels!",
                                fontSize = 14.sp,
                                color = TextWhite,
                                textAlign = TextAlign.Center
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(BorderDark)
                                    .padding(12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Compilation Spec:", fontSize = 11.sp, color = TextMuted)
                                    Text("• Duration: 12 seconds", fontSize = 11.sp, color = TextWhite)
                                    Text("• Frame layout: 9:16 Portrait Ultra HD", fontSize = 11.sp, color = TextWhite)
                                    Text("• Size: 32.5 MB", fontSize = 11.sp, color = TextWhite)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    if (exportComplete) {
                        Button(
                            onClick = { showExportDialog = false },
                            colors = ButtonDefaults.buttonColors(containerColor = GlowCyan, contentColor = SpaceBlack)
                        ) {
                            Text("SAVE TO GALLERY")
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showExportDialog = false }) {
                        Text("CLOSE", color = TextMuted)
                    }
                },
                containerColor = CardDark,
                shape = RoundedCornerShape(24.dp)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
