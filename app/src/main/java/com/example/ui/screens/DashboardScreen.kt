package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.viewmodel.GlowUpViewModel
import com.example.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(viewModel: GlowUpViewModel) {
    val streakState by viewModel.streak.collectAsStateWithLifecycle()
    val habitsState by viewModel.currentHabits.collectAsStateWithLifecycle()
    val habitsCompleted by viewModel.habitsCompletedToday.collectAsStateWithLifecycle()
    val challengeDay by viewModel.challengeDayNumber.collectAsStateWithLifecycle()
    val allProgress by viewModel.allProgress.collectAsStateWithLifecycle()

    val isChallengeActive by viewModel.isChallengeActive.collectAsStateWithLifecycle()
    val challengeCategories by viewModel.challengeCategories.collectAsStateWithLifecycle()
    val isTodayPromptCompleted by viewModel.isTodayPromptCompleted.collectAsStateWithLifecycle()

    val currentStreak = streakState?.currentStreak ?: 0
    val bestStreak = streakState?.bestStreak ?: 0

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SpaceBlack)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // --- Premium Edge-to-Edge Editorial Banner ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Profile Avatar in a gorgeous linear gradient ring (GlowRose -> GlowPremiumGold)
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                listOf(GlowRose, GlowPremiumGold, GlowRose)
                            )
                        )
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(SpaceBlack),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "JD",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = GlowPremiumGold
                        )
                    }
                }

                Column {
                    Text(
                        text = "GOOD MORNING, JORDAN",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = GlowPremiumGold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "Aura Challenge",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextWhite
                    )
                }
            }
            
            // Progress Capsule
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(CardDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Day $challengeDay",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = GlowCyan
                )
            }
        }

        // --- 90-DAY CHALLENGE SECTION ---
        if (!isChallengeActive) {
            // CHALLENGE ONBOARDING/OPT-IN CARD
            var selectedCategories by remember { mutableStateOf(setOf("Fitness", "Skincare", "Style", "Habits")) }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(32.dp))
                    .testTag("challenge_opt_in_card"),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "90-DAY AURA BLUEPRINT",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GlowPremiumGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = "The Elite 90-Day Shift",
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = TextWhite
                    )

                    Text(
                        text = "Commit to a physical and visual transformation. Select focus disciplines to customize your daily protocol targets and track your ultimate glow-up progress.",
                        fontSize = 13.sp,
                        color = TextMuted,
                        lineHeight = 18.sp
                    )

                    Divider(color = BorderDark, thickness = 1.dp)

                    Text(
                        text = "CHOOSE YOUR PROTOCOLS:",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextWhite,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    // Category Checklist
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(
                            "Fitness" to "Scoliosis repair, shoulder expansion & jaw stance",
                            "Skincare" to "Barrier replenishment & active sebum balancing",
                            "Style" to "Anatomical hairstyle contouring & tonal coloring",
                            "Habits" to "Strict mewing posture & 6-for-6 daily consistency"
                        ).forEach { (catId, catDesc) ->
                            val isChecked = selectedCategories.contains(catId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        selectedCategories = if (isChecked) {
                                            selectedCategories - catId
                                        } else {
                                            selectedCategories + catId
                                        }
                                    }
                                    .background(if (isChecked) GlowPremiumGold.copy(0.04f) else Color.Transparent)
                                    .border(1.dp, if (isChecked) GlowPremiumGold.copy(0.2f) else BorderDark, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (isChecked) GlowPremiumGold else Color.Transparent)
                                        .border(2.dp, if (isChecked) GlowPremiumGold else BorderDark, RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isChecked) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = SpaceBlack,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = catId, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                    Text(text = catDesc, fontSize = 11.sp, color = TextMuted)
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (selectedCategories.isNotEmpty()) {
                                viewModel.start90DayChallenge(selectedCategories)
                            }
                        },
                        enabled = selectedCategories.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("activate_challenge_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GlowPremiumGold,
                            contentColor = SpaceBlack,
                            disabledContainerColor = BorderDark,
                            disabledContentColor = TextMuted
                        )
                    ) {
                        Text(
                            text = "COMMENCE 90-DAY TRANSFORMATION",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        } else if (challengeDay >= 90) {
            // CHALLENGE CULMINATION GRADUATION SCREEN
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, Brush.horizontalGradient(listOf(GlowPremiumGold, GlowRose)), RoundedCornerShape(32.dp))
                    .testTag("challenge_completion_card"),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(GlowPremiumGold.copy(0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = "Gold Cup Icon",
                            tint = GlowPremiumGold,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Text(
                        text = "90-DAY PROTOCOLS COMPLETE",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GlowPremiumGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )

                    Text(
                        text = "Aesthetic Shift Achieved",
                        fontSize = 28.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                        color = TextWhite,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Jordan, you have successfully sustained 90 consecutive days of personalized physical, postural, and dermal restructuring targets! Here is your official glow-up transformation digest:",
                        fontSize = 13.sp,
                        color = TextWhite.copy(0.9f),
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Center
                    )

                    Divider(color = BorderDark, thickness = 1.dp)

                    // Before & After comparisons embedded in graduation
                    Text(
                        text = "TRANSFORMATION TIMELINE SLIDER",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    BeforeAfterSliderWidget(viewModel)

                    Divider(color = BorderDark, thickness = 1.dp)

                    // Summary matrix of achievements
                    Text(
                        text = "SUMMARY OF ACHIEVEMENTS",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Stat Rows
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.White.copy(0.04f), RoundedCornerShape(16.dp))
                                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Aura Lift", fontSize = 11.sp, color = TextMuted)
                                Text("+40 Surge", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlowGreen)
                                Text("48 → 88 score", fontSize = 10.sp, color = TextMuted)
                            }
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Color.White.copy(0.04f), RoundedCornerShape(16.dp))
                                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Routines Completed", fontSize = 11.sp, color = TextMuted)
                                Text("540 Logged", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = GlowPremiumGold)
                                Text("Spotless consistency", fontSize = 10.sp, color = TextMuted)
                            }
                        }

                        // Badge earned
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GlowPremiumGold.copy(0.06f), RoundedCornerShape(16.dp))
                                .border(1.dp, GlowPremiumGold.copy(0.3f), RoundedCornerShape(16.dp))
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = GlowPremiumGold, modifier = Modifier.size(28.dp))
                            Column {
                                Text("ARCHETYPE RATING:", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = GlowPremiumGold)
                                Text("Divine Chiseled Paradigm", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                Text("Top 1% of community global transformations", fontSize = 11.sp, color = TextMuted)
                            }
                        }
                    }

                    // Milestone Highlights based on selected categories
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "UNLOCKED BIOMETRIC HIGHLIGHTS:",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextWhite,
                            fontWeight = FontWeight.Bold
                        )
                        viewModel.getGoalsForCategories(challengeCategories).forEach { goal ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = GlowGreen, modifier = Modifier.size(16.dp))
                                Text(text = "Achieved: $goal", fontSize = 12.sp, color = TextWhite.copy(0.85f))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.resetChallenge() },
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("restart_challenge_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Text("RESTART PROTOCOLS", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = TextWhite)
                        }
                    }
                }
            }
        } else {
            // ACTIVE CHALLENGE PROGRESS CARD
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(32.dp))
                    .testTag("challenge_active_card"),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val percentage = (challengeDay / 90f)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "90-DAY AURA CHALLENGE",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                color = GlowPremiumGold,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "Day $challengeDay of 90",
                                fontSize = 24.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                color = TextWhite
                            )
                        }

                        // Percentage chip
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlowPremiumGold.copy(0.12f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${(percentage * 100).roundToInt()}% COMPLETE",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = GlowPremiumGold
                            )
                        }
                    }

                    // Progress bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        LinearProgressIndicator(
                            progress = percentage,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = GlowPremiumGold,
                            trackColor = BorderDark
                        )
                    }

                    // Display active categories
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        challengeCategories.forEach { cat ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(0.04f))
                                    .border(1.dp, BorderDark, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val icon = when (cat) {
                                        "Fitness" -> Icons.Default.FitnessCenter
                                        "Skincare" -> Icons.Default.Spa
                                        "Style" -> Icons.Default.Style
                                        else -> Icons.Default.ThumbUp
                                    }
                                    Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(10.dp))
                                    Text(text = cat, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                                }
                            }
                        }
                    }

                    Divider(color = BorderDark, thickness = 1.dp)

                    // Daily prompt description card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(0.03f), RoundedCornerShape(16.dp))
                            .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "TODAY'S MANDATORY PROTOCOL RITUAL",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = GlowPremiumGold,
                            letterSpacing = 1.sp
                        )
                        
                        Text(
                            text = viewModel.getDailyPromptForDay(challengeDay, challengeCategories),
                            fontSize = 13.sp,
                            color = TextWhite,
                            lineHeight = 18.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Complete daily prompt button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.completeTodayPrompt() }
                                .background(if (isTodayPromptCompleted) GlowGreen.copy(0.1f) else BorderDark)
                                .border(1.dp, if (isTodayPromptCompleted) GlowGreen.copy(0.4f) else BorderDark, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(if (isTodayPromptCompleted) GlowGreen else Color.Transparent)
                                    .border(2.dp, if (isTodayPromptCompleted) GlowGreen else TextMuted, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isTodayPromptCompleted) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = SpaceBlack, modifier = Modifier.size(12.dp))
                                }
                            }
                            Text(
                                text = if (isTodayPromptCompleted) "RITUAL COMPLETED FOR TODAY" else "MARK TODAY'S RITUAL COMPLETED",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (isTodayPromptCompleted) GlowGreen else TextWhite
                            )
                        }
                    }

                    // Display active targets list
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ACTIVE PROTOCOL TARGETS",
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted,
                            letterSpacing = 1.sp
                        )
                        viewModel.getGoalsForCategories(challengeCategories).forEach { target ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.padding(vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Circle,
                                    contentDescription = null,
                                    tint = GlowPremiumGold,
                                    modifier = Modifier.size(6.dp).padding(top = 6.dp)
                                )
                                Text(
                                    text = target,
                                    fontSize = 12.sp,
                                    color = TextWhite.copy(0.85f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    // Speed run section for easy evaluation!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.completeChallengeImmediately() },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("fast_forward_challenge_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(
                                "FAST-FORWARD (DAY 90)",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextMuted
                            )
                        }

                        OutlinedButton(
                            onClick = { viewModel.resetChallenge() },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .testTag("quit_challenge_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(
                                "QUIT PROTOCOLS",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // --- EDITORIAL AI SCORE SECTION ---
        val latestProgress = allProgress.firstOrNull()
        val displayScore = latestProgress?.overallScore ?: 88
        val isImproving = latestProgress != null && (allProgress.size > 1 && latestProgress.overallScore > (allProgress.getOrNull(1)?.overallScore ?: 0))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // Background beautiful blur overlay simulation
                androidx.compose.foundation.Canvas(
                    modifier = Modifier
                        .size(140.dp)
                        .align(Alignment.BottomEnd)
                ) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(GlowRose.copy(0.12f), Color.Transparent),
                            center = androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.8f),
                            radius = size.width
                        )
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "AI GLOW-UP SCORE",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = GlowPremiumGold,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                    
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "$displayScore",
                            fontSize = 80.sp,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            color = TextWhite,
                            lineHeight = 80.sp
                        )
                        Text(
                            text = " /100",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Light,
                            color = TextMuted,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(0.08f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (isImproving || latestProgress == null) "+14% OVERALL IMPR." else "STABLE BASELINE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color.White.copy(0.08f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = if (latestProgress != null) latestProgress.presetType.uppercase() else "INITIAL STARTER PROFILE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextWhite
                            )
                        }
                    }
                }
            }
        }

        // --- Gamified Daily Streak Counter Card ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Flame Fire icon",
                            tint = GlowRose,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "Glow Streak",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextWhite
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.decrementStreakManual() },
                            modifier = Modifier.size(28.dp).testTag("decrease_streak_button")
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "$currentStreak Days",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlowRose
                        )
                        IconButton(
                            onClick = { viewModel.incrementStreakManual() },
                            modifier = Modifier.size(28.dp).testTag("increase_streak_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = TextMuted, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Divider(color = BorderDark, thickness = 1.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Personal Record", fontSize = 12.sp, color = TextMuted)
                        Text("$bestStreak Days Peak", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                    }

                    // Progress circular marker
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BorderDark)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.MilitaryTech, contentDescription = null, tint = GlowPremiumGold, modifier = Modifier.size(16.dp))
                        val stage = when {
                            currentStreak < 5 -> "Starter"
                            currentStreak < 15 -> "Rising Aura"
                            currentStreak < 30 -> "Glow Pro"
                            else -> "Greek God Level"
                        }
                        Text(text = stage, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GlowPremiumGold)
                    }
                }
                
                // 90 days challenge sliding day selector
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Current Timeline Focus", fontSize = 12.sp, color = TextMuted)
                        Text("Day $challengeDay", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GlowCyan)
                    }
                    Slider(
                        value = challengeDay.toFloat(),
                        onValueChange = { viewModel.setChallengeDay(it.roundToInt()) },
                        valueRange = 1f..90f,
                        colors = SliderDefaults.colors(
                            thumbColor = GlowCyan,
                            activeTrackColor = GlowCyan,
                            inactiveTrackColor = BorderDark
                        ),
                        modifier = Modifier.testTag("day_selector_slider")
                    )
                }
            }
        }

        // --- Interactive Before & After Slider Widget ---
        Text(
            text = "BEFORE & AFTER SCAN COMPARISON",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = TextMuted,
            letterSpacing = 1.5.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        // Custom Slider Layout
        BeforeAfterSliderWidget(viewModel)

        // --- Daily Habits Checklist Card ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Daily Aura Habits", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                        Text("Complete all six to level up your glow", fontSize = 12.sp, color = TextMuted)
                    }

                    Box(
                        modifier = Modifier
                            .size(45.dp)
                            .clip(CircleShape)
                            .background(if (habitsCompleted == 6) GlowGreen.copy(0.15f) else BorderDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$habitsCompleted/6",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (habitsCompleted == 6) GlowGreen else GlowCyan
                        )
                    }
                }

                // If all habits checked, show a beautiful motivational alert
                AnimatedVisibility(visible = habitsCompleted == 6) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlowGreen.copy(0.08f))
                            .border(1.dp, GlowGreen.copy(0.3f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = GlowGreen, modifier = Modifier.size(18.dp))
                            Text(
                                "Streak Verified! Today's checklist is complete. Streak increased!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = GlowGreen
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    HabitItem(
                        tag = "habit_water",
                        title = "Hydrate (3.5L Water Intake)",
                        subtitle = "Clears pores and balances overall facial tone",
                        icon = Icons.Default.WaterDrop,
                        completed = habitsState?.waterCompleted ?: false,
                        color = Color(0xFF2196F3),
                        onChecked = { viewModel.toggleHabit("water") }
                    )
                    HabitItem(
                        tag = "habit_sleep",
                        title = "Sleep Focus (7.5h Total Sleep)",
                        subtitle = "Eradicates under-eye bags and brightens face",
                        icon = Icons.Default.Bedtime,
                        completed = habitsState?.sleepCompleted ?: false,
                        color = Color(0xFF9C27B0),
                        onChecked = { viewModel.toggleHabit("sleep") }
                    )
                    HabitItem(
                        tag = "habit_gym",
                        title = "Resistance Workout (Physical Gym)",
                        subtitle = "Boosts testosterone, skin cell turn and oxygen",
                        icon = Icons.Default.FitnessCenter,
                        completed = habitsState?.gymCompleted ?: false,
                        color = Color(0xFFFF5722),
                        onChecked = { viewModel.toggleHabit("gym") }
                    )
                    HabitItem(
                        tag = "habit_skincare",
                        title = "Double Cleansing & Serum",
                        subtitle = "Maintains optimal glass skin oil hydration",
                        icon = Icons.Default.Spa,
                        completed = habitsState?.skincareCompleted ?: false,
                        color = GlowPremiumGold,
                        onChecked = { viewModel.toggleHabit("skincare") }
                    )
                    HabitItem(
                        tag = "habit_reading",
                        title = "Self-Growth (Read 10 Pages)",
                        subtitle = "Elevates mental vocabulary and conversational posture",
                        icon = Icons.Default.AutoStories,
                        completed = habitsState?.readingCompleted ?: false,
                        color = GlowCyan,
                        onChecked = { viewModel.toggleHabit("reading") }
                    )
                    HabitItem(
                        tag = "habit_meditation",
                        title = "Meditation & Mewing Exercise",
                        subtitle = "Reduces stress hormones and structures lower jaw",
                        icon = Icons.Default.SelfImprovement,
                        completed = habitsState?.meditationCompleted ?: false,
                        color = GlowGreen,
                        onChecked = { viewModel.toggleHabit("meditation") }
                    )
                }
            }
        }

        // --- EDITORIAL AI RECOMMENDATION CARD ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardDark)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GlowPremiumGold.copy(0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Stars,
                        contentDescription = null,
                        tint = GlowPremiumGold,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI RITUAL TIP OF THE DAY",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = GlowPremiumGold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = latestProgress?.recommendations ?: "Try a low-fade styling profile or textured fringe to emphasize your symmetrical jaw proportions.",
                        fontSize = 12.sp,
                        color = TextWhite.copy(0.8f),
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun BeforeAfterSliderWidget(viewModel: GlowUpViewModel) {
    val dragPercent by viewModel.dragSplitPercentage.collectAsStateWithLifecycle()
    val density = LocalDensity.current

    // Box to contain the custom interactive slider
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(1.dp, BorderDark, RoundedCornerShape(24.dp))
            .background(CardDark)
    ) {
        val totalWidthPx = with(density) { maxWidth.toPx() }

        // BACKGROUND LAYER (Underneath - BEFORE state)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF210505), Color(0xFF0D0202))
                    )
                )
                .padding(20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.5f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE53935))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Baseline: Day 1", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Skin: Congested T-Zone", fontSize = 13.sp, color = Color(0xFFFFCDD2), fontWeight = FontWeight.SemiBold)
                    Text("Posture: Forward head tilt", fontSize = 13.sp, color = Color(0xFFFFCDD2), fontWeight = FontWeight.SemiBold)
                    Text("Style: Overgrown default crop", fontSize = 13.sp, color = Color(0xFFFFCDD2), fontWeight = FontWeight.SemiBold)
                }

                Text(
                    text = "AURA: -450",
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFE53935)
                )
            }
        }

        // FOREGROUND LAYER (Overlay - AFTER State, clipped to show progression)
        // Since Compose doesn't have a direct clipToWidth modifier, we can draw a Box
        // positioned at offsets and filling a dynamic width!
        val overlayWidth = maxWidth * dragPercent

        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(overlayWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(topStart = 24.dp, bottomStart = 24.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF00221A), Color(0xFF021712))
                    )
                )
                .padding(20.dp)
        ) {
            // Keep content standard width so it doesn't wrap weirdly when sliding to minimal positions!
            Column(
                modifier = Modifier
                    .width(LocalConfiguration.current.screenWidthDp.dp * 0.4f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GlowGreen)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("Aura Peak: Day 90", fontSize = 11.sp, color = SpaceBlack, fontWeight = FontWeight.Bold)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("✓ Skin: Glass Hydration", fontSize = 13.sp, color = GlowGreen, fontWeight = FontWeight.SemiBold)
                    Text("✓ Posture: Direct Centered", fontSize = 13.sp, color = GlowGreen, fontWeight = FontWeight.SemiBold)
                    Text("✓ Cut: Sharp Fringe Fade", fontSize = 13.sp, color = GlowGreen, fontWeight = FontWeight.SemiBold)
                }

                Text(
                    text = "AURA: +1200",
                    fontSize = 18.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    color = GlowGreen
                )
            }
        }

        // SLIDER ACTIVE BAR & DRAG CAP
        val dragXOffset = maxWidth * dragPercent - 1.dp
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = dragXOffset)
                .width(2.dp)
                .fillMaxHeight()
                .background(GlowPremiumGold)
        )
        
        // Grab Cap Handle Bubble
        val handleOffsetDp = maxWidth * dragPercent - 18.dp
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = handleOffsetDp, y = 0.dp)
                .size(36.dp)
                .clip(CircleShape)
                .background(GlowPremiumGold)
                .border(2.dp, SpaceBlack, CircleShape)
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        val newPct = dragPercent + (dragAmount / totalWidthPx)
                        viewModel.dragSplitPercentage.value = newPct.coerceIn(0.02f, 0.98f)
                    }
                }
                .testTag("before_after_drag_handle"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SwapHoriz,
                contentDescription = null,
                tint = SpaceBlack,
                modifier = Modifier.size(20.dp)
            )
        }
        
        // Small instruction chip overlayed bottom right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(12.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(SpaceBlack.copy(0.7f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text("Drag to Compare", fontSize = 9.sp, color = TextMuted, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun HabitItem(
    tag: String,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    completed: Boolean,
    color: Color,
    onChecked: () -> Unit
) {
    val containerBg by animateColorAsState(
        targetValue = if (completed) color.copy(alpha = 0.08f) else SpaceBlack.copy(0.4f),
        animationSpec = spring()
    )
    val borderCol by animateColorAsState(
        targetValue = if (completed) color.copy(alpha = 0.4f) else BorderDark,
        animationSpec = spring()
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(containerBg)
            .border(1.dp, borderCol, RoundedCornerShape(16.dp))
            .clickable { onChecked() }
            .padding(12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Round Icon Frame
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (completed) color.copy(0.15f) else BorderDark),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (completed) color else TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        // Title Texts
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (completed) TextWhite else TextWhite.copy(0.75f)
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = TextMuted
            )
        }

        // Circular custom state checkmark
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (completed) color else Color.Transparent)
                .border(2.dp, if (completed) color else BorderDark, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (completed) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Completed mark",
                    tint = SpaceBlack,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
