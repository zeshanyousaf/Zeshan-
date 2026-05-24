package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.geometry.Offset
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

@Composable
fun ScannerScreen(viewModel: GlowUpViewModel) {
    val scanningActive by viewModel.scanningActive.collectAsStateWithLifecycle()
    val scanningProgress by viewModel.scanningProgress.collectAsStateWithLifecycle()
    val scannedResult by viewModel.scannedResult.collectAsStateWithLifecycle()
    val selectedPreset by viewModel.selectedPreset.collectAsStateWithLifecycle()
    val descriptionText by viewModel.customUserDescription.collectAsStateWithLifecycle()
    val customPrompt by viewModel.customUserPrompt.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()
    
    // Choose which tab inside styled recommendations to display: 0=Hair, 1=Skincare, 2=Style/Fit
    var styleTabSelected by remember { mutableStateOf(0) }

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
                    text = "AI BIOMETRIC",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GlowPremiumGold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Aesthetic Scanner",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
            }
            
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE2B842).copy(0.12f))
                    .border(1.dp, Color(0xFFE2B842).copy(0.3f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Gemini 3.5 AI", fontSize = 11.sp, color = GlowPremiumGold, fontWeight = FontWeight.Bold)
            }
        }

        if (!scanningActive && scannedResult == null) {
            // --- STATE A: CONFIGURATION (Select Profile Preset & Upload Camera Demo) ---
            Text(
                text = "1. CHOOSE A SELFIE MODEL PROFILE",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            // Select Preset horizontal list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Unpolished Grooming Starter" to "Baselines, posture correction needed",
                    "Aesthetic Gym Hobbyist" to "Solid athletic alignment, minor skincare",
                    "K-Beauty Skincare Enthusiast" to "Glass skin glaze, medium symmetry",
                    "Business Executive Transformation" to "Perfect posture presence, high executive symmetry"
                ).forEach { (presetName, subText) ->
                    val isSelected = selectedPreset == presetName
                    val cardBorder = if (isSelected) GlowPremiumGold else BorderDark
                    val cardBg = if (isSelected) GlowPremiumGold.copy(0.04f) else CardDark

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, cardBorder, RoundedCornerShape(16.dp))
                            .clickable { viewModel.setPreset(presetName) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { viewModel.setPreset(presetName) },
                                colors = RadioButtonDefaults.colors(selectedColor = GlowPremiumGold, unselectedColor = TextMuted)
                            )
                            Column {
                                Text(presetName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                Text(subText, fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // Write custom note
            Text(
                text = "2. ADD CUSTOM SELFIE DETAILS (OPTIONAL)",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            OutlinedTextField(
                value = customPrompt,
                onValueChange = { viewModel.customUserPrompt.value = it },
                label = { Text("Describe hair, posture etc.", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = GlowPremiumGold,
                    unfocusedBorderColor = BorderDark,
                    focusedContainerColor = CardDark,
                    unfocusedContainerColor = CardDark
                ),
                modifier = Modifier.fillMaxWidth().testTag("custom_details_input"),
                shape = RoundedCornerShape(16.dp)
            )

            // TRIGGER ACTIVE SCAN BUTTON
            Button(
                onClick = { viewModel.runSelfieScan() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("scan_selfie_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlowPremiumGold, contentColor = SpaceBlack)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SCAN SIMULATED SELFIE", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }

        } else if (scanningActive) {
            // --- STATE B: ACTIVE SCANNING ANIMATING OVERLAY ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    // Moving scan bar line animation
                    val infiniteTransition = rememberInfiniteTransition(label = "scan")
                    val yOffsetFraction by infiniteTransition.animateFloat(
                        initialValue = 0.05f,
                        targetValue = 0.95f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1500, easing = LinearEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "bar"
                    )

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val barY = size.height * yOffsetFraction
                        // Red laser scanning bar
                        drawLine(
                            color = Color(0xFFFF3D00).copy(0.7f),
                            start = Offset(0f, barY),
                            end = Offset(size.width, barY),
                            strokeWidth = 6.dp.toPx()
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(GlowPremiumGold.copy(0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = GlowPremiumGold,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Text(
                            text = "BIOMETRIC TRIANGULATION...",
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GlowPremiumGold,
                            letterSpacing = 2.sp
                        )

                        Text(
                            text = "Analyzing $selectedPreset Facial Symmetry",
                            fontSize = 14.sp,
                            color = TextWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        // Progress linear bar
                        Box(
                            modifier = Modifier
                                .width(180.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(BorderDark)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(scanningProgress)
                                    .background(GlowPremiumGold)
                            )
                        }

                        Text(
                            text = "${(scanningProgress * 100).toInt()}% completed",
                            fontSize = 12.sp,
                            color = TextMuted,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

        } else if (scannedResult != null) {
            // --- STATE C: RESULTS ANALYSIS PANEL ---
            val res = scannedResult!!

            // Overall Score Premium Arc Header Card (Editorial Aesthetic)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "OVERALL GLOW-UP INDEX",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GlowPremiumGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )

                    // Big Glowing Circular Arc
                    Box(
                        modifier = Modifier.size(130.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { res.overallScore.toFloat() / 100f },
                            modifier = Modifier.fillMaxSize(),
                            color = GlowPremiumGold,
                            strokeWidth = 10.dp,
                            trackColor = BorderDark
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${res.overallScore}",
                                fontSize = 48.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = TextWhite,
                                lineHeight = 48.sp
                            )
                            Text(
                                text = "/100",
                                fontSize = 11.sp,
                                color = TextMuted,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Text(
                        text = "Aura Rank: " + when {
                            res.overallScore < 60 -> "Aesthetic Grasshopper"
                            res.overallScore < 75 -> "Rising Star"
                            res.overallScore < 88 -> "Aura Maximizer"
                            else -> "Chiseled Olympian"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = GlowPremiumGold
                    )
                }
            }

            // Biometric Traits breakdown progress bars
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Biometric Trait Ratings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)

                    Divider(color = BorderDark, thickness = 1.dp)

                    TraitProgressBar(label = "Skin Clarity Index", score = res.skinClarityScore, color = GlowCyan)
                    TraitProgressBar(label = "Facial Symmetry Profile", score = res.symmetryScore, color = GlowPremiumGold)
                    TraitProgressBar(label = "Shoulder & Posture Alignment", score = res.postureScore, color = GlowGreen)
                    TraitProgressBar(label = "Grooming & Hairline Symmetry", score = res.groomingScore, color = Color(0xFFA855F7))
                    TraitProgressBar(label = "Confidence / Smile Expression", score = res.confidenceScore, color = GlowRose)
                }
            }

            // AI Breakdown Paragraph
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.BubbleChart, contentDescription = null, tint = GlowPremiumGold, modifier = Modifier.size(20.dp))
                        Text("AI Biometric Feedback", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    }
                    Text(
                        text = res.analysisText,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = TextWhite.copy(0.85f),
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Direct Action Guidelines", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlowPremiumGold)
                    Text(
                        text = res.recommendations,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Start
                    )
                }
            }

            // --- Custom Styling Ideas tab selector panel ---
            Text(
                text = "PERSONALIZED HARMONY IDEAS",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            // Styled Tab Headers Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                listOf(
                    0 to "Hairstyle",
                    1 to "Skincare",
                    2 to "Wardrobe"
                ).forEach { (idx, label) ->
                    val isSelected = styleTabSelected == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) GlowPremiumGold else Color.Transparent)
                            .clickable { styleTabSelected = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                            color = if (isSelected) SpaceBlack else TextMuted
                        )
                    }
                }
            }

            // Dynamic Tab Content Box
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when (styleTabSelected) {
                        0 -> { // Hair
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ContentCut, contentDescription = null, tint = GlowPremiumGold, modifier = Modifier.size(18.dp))
                                Text("Recommended Hairstyle Concept", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            }
                            Text(
                                text = res.hairIdea,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlowPremiumGold
                            )
                            Text(
                                text = "This style counters horizontal bone structures by introducing textured layering and volume on top to expand facial height proportions and define jawlines.",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                        1 -> { // Skincare
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Face, contentDescription = null, tint = GlowCyan, modifier = Modifier.size(18.dp))
                                Text("Suggested Routine Sequence", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            }
                            Text(
                                text = res.skincareRoutine,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlowCyan
                            )
                            Text(
                                text = "Follow steps morning and night. Double cleansing removes sebum build-ups cleanly without stripping natural moisture buffers.",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                        else -> { // Wardrobe Outfit Match
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.ColorLens, contentDescription = null, tint = GlowGreen, modifier = Modifier.size(18.dp))
                                Text("Seasonal Wardrobe Color Palettes", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                            }
                            Text(
                                text = res.outfitColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = GlowGreen
                            )
                            Text(
                                text = "These structured fabric colors highlight and enhance your skin clarity index by providing healthy color contrast levels.",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Return Button to trigger new scan
            Button(
                onClick = { viewModel.run { customUserPrompt.value = ""; runSelfieScan() /* restart or let user clear */ } ; viewModel.run { customUserPrompt.value = "" } ; viewModel.setPreset(selectedPreset) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("new_scan_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BorderDark, contentColor = TextWhite)
            ) {
                Icon(Icons.Default.Clear, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("SCAN ANOTHER SELFIE", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun TraitProgressBar(label: String, score: Int, color: Color) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextWhite.copy(0.9f))
            Text("$score / 100", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = color)
        }
        
        // Progress horizontal bar container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(CircleShape)
                .background(BorderDark)
        ) {
            val progressWidth = score.toFloat() / 100f
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progressWidth)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(color.copy(0.7f), color)
                        )
                    )
            )
        }
    }
}
