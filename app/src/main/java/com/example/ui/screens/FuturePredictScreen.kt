package com.example.ui.screens

import androidx.compose.animation.*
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
fun FuturePredictScreen(viewModel: GlowUpViewModel) {
    val futurePath by viewModel.futureStylePath.collectAsStateWithLifecycle()
    val goalText by viewModel.futureUserGoal.collectAsStateWithLifecycle()
    val generating by viewModel.futureGenerating.collectAsStateWithLifecycle()
    val forecastPlan by viewModel.futureForecastPlan.collectAsStateWithLifecycle()
    val premiumUnlocked by viewModel.premiumUnlocked.collectAsStateWithLifecycle()

    val scrollState = rememberScrollState()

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
                    text = "FUTURE PREDICTION",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GlowPremiumGold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Future You Preview",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
            }
            
            // Premium/Free Switcher badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (premiumUnlocked) GlowPremiumGold.copy(0.12f) else BorderDark)
                    .clickable { viewModel.unlockPremiumToggle() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (premiumUnlocked) "PREMIUM UNLOCKED" else "MOCK FREE TIER",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (premiumUnlocked) GlowPremiumGold else TextMuted
                )
            }
        }

        // --- Pricing/Ads Warning for Monetization ---
        if (!premiumUnlocked) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .background(GlowPremiumGold.copy(0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = GlowPremiumGold)
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("Unlock Premium Glow ($7.99/mo)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text("Gets unlimited AI scans, future-prediction modeling, and HD timeline exports.", fontSize = 11.sp, color = TextMuted)
                    }

                    Button(
                        onClick = { viewModel.unlockPremiumToggle() },
                        colors = ButtonDefaults.buttonColors(containerColor = GlowPremiumGold, contentColor = SpaceBlack),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("premium_upgrade_button")
                    ) {
                        Text("UPGRADE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (forecastPlan == null && !generating) {
            // --- STATE A: SETUP STYLE PATHS & TARGET GOAL ---
            Text(
                text = "1. SELECT YOUR ULTIMATE STYLE PATH",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            // Horizontal row cards of paths
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "Physique" to "V-Taper Traps Focus",
                    "Skin Boy" to "Korean Glaze Glow",
                    "Executive" to "Chiseled Posture fit"
                ).forEach { (pathId, subtitle) ->
                    val isSelected = futurePath == pathId
                    val bg = if (isSelected) GlowPremiumGold.copy(0.04f) else CardDark
                    val border = if (isSelected) GlowPremiumGold else BorderDark

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, border, RoundedCornerShape(16.dp))
                            .clickable { viewModel.futureStylePath.value = pathId },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = bg)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = when (pathId) {
                                    "Physique" -> Icons.Default.FitnessCenter
                                    "Skin Boy" -> Icons.Default.Face
                                    else -> Icons.Default.BusinessCenter
                                },
                                contentDescription = null,
                                tint = if (isSelected) GlowPremiumGold else TextMuted
                            )
                            Text(pathId.uppercase(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite, textAlign = TextAlign.Center)
                            Text(subtitle, fontSize = 9.sp, color = TextMuted, textAlign = TextAlign.Center, lineHeight = 12.sp)
                        }
                    }
                }
            }

            Text(
                text = "2. INPUT YOUR TRANSFORMATION ASPIRATION",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = TextMuted,
                letterSpacing = 1.5.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )

            OutlinedTextField(
                value = goalText,
                onValueChange = { viewModel.futureUserGoal.value = it },
                label = { Text("What aesthetic target are you aiming for?", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = GlowPremiumGold,
                    unfocusedBorderColor = BorderDark,
                    focusedContainerColor = CardDark,
                    unfocusedContainerColor = CardDark
                ),
                modifier = Modifier.fillMaxWidth().testTag("future_goal_input"),
                shape = RoundedCornerShape(16.dp)
            )

            // Generate Button
            Button(
                onClick = { viewModel.generateFutureForecast() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("forecast_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GlowPremiumGold, contentColor = SpaceBlack)
            ) {
                Icon(Icons.Default.Insights, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("FORECAST ULTIMATE FORM", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }

        } else if (generating) {
            // --- STATE B: COMPUTING PROGRESS ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .border(1.dp, BorderDark, RoundedCornerShape(24.dp))
                    .background(CardDark),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(color = GlowPremiumGold, strokeWidth = 5.dp)
                    Text(
                        text = "MODELING FUTURE PREFACE...",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GlowPremiumGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Synthesizing facial tissue structure overlays with styling path matrix.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }

        } else if (forecastPlan != null) {
            // --- STATE C: RESULTS PREVIEW & ACTION PLAN ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GlowPremiumGold, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Insights, contentDescription = null, tint = GlowPremiumGold)
                            Text("Aesthetic Forecast Report", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GlowGreen.copy(0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("90-Day Active", fontSize = 11.sp, color = GlowGreen, fontWeight = FontWeight.Bold)
                        }
                    }

                    Divider(color = BorderDark, thickness = 1.dp)

                    // Text of the model's action plan
                    Text(
                        text = forecastPlan!!,
                        fontSize = 13.sp,
                        lineHeight = 22.sp,
                        color = TextWhite.copy(0.9f)
                    )

                    // Lock indicator if on simulated/free style mode (can mock lock advanced styling items)
                    if (!premiumUnlocked) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF261D1F))
                                .border(1.dp, GlowRose.copy(0.3f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = GlowRose)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Future Portrait Generation Locked", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                    Text("Upgrade to premium to run raw generative photo models for high-fidelity interactive face previews.", fontSize = 11.sp, color = TextMuted)
                                }
                            }
                        }
                    } else {
                        // Premium unlocked showcase of mockup photo!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, GlowPremiumGold, RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(Color(0xFF2E200C), Color(0xFF0F1E1E)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.CameraFront, contentDescription = null, tint = GlowPremiumGold, modifier = Modifier.size(36.dp))
                                Text("Aura Portrait Portrait Compiled Successfully!", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = GlowPremiumGold)
                                Text("Ultra-High Definition speculative chiseled renders generated", fontSize = 11.sp, color = TextWhite.copy(0.8f))
                            }
                        }
                    }
                }
            }

            // Return button
            Button(
                onClick = { viewModel.futureUserGoal.value = "" ; viewModel.generateFutureForecast() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("clear_forecast_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BorderDark, contentColor = TextWhite)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("REQUEST NEW FORECAST", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}
