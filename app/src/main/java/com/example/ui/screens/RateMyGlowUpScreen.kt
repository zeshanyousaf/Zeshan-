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
fun RateMyGlowUpScreen(viewModel: GlowUpViewModel) {
    val candidates by viewModel.candidates.collectAsStateWithLifecycle()
    val activeIndex by viewModel.currentCandidateIndex.collectAsStateWithLifecycle()
    val likedIds by viewModel.likedCandidateIds.collectAsStateWithLifecycle()
    val votedCategories by viewModel.votedCategories.collectAsStateWithLifecycle()

    val currentCandidate = candidates.getOrNull(activeIndex)
    val hasVotedThisCandidate = votedCategories.containsKey(currentCandidate?.id ?: -1)
    val chosenVoteCategory = votedCategories[currentCandidate?.id ?: -1]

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
                    text = "COMMUNITY RADAR",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GlowPremiumGold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Smash or Skip",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
            }
            
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(BorderDark)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${likedIds.size} Glows Voted",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GlowPremiumGold
                )
            }
        }

        if (currentCandidate == null) {
            Box(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("All community candidates evaluated. Check back shortly!", color = TextMuted)
            }
        } else {
            // --- Premium Swiper Profile Deck Card (Editorial Aesthetic) ---
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderDark, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = CardDark)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Category & Age Tag row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GlowPremiumGold.copy(0.1f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(currentCandidate.category, fontSize = 11.sp, color = GlowPremiumGold, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = "${currentCandidate.name}, ${currentCandidate.age}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextWhite
                        )
                    }

                    Text(
                        text = currentCandidate.description,
                        fontSize = 13.sp,
                        color = TextWhite.copy(0.85f),
                        lineHeight = 18.sp
                    )

                    Divider(color = BorderDark, thickness = 1.dp)

                    // Before/After text grids
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Before row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF2D0E0E))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFFEF5350), modifier = Modifier.size(16.dp))
                            Column {
                                Text("Baseline Starts:", fontSize = 11.sp, color = Color(0xFFFFCDD2), fontWeight = FontWeight.Bold)
                                Text(currentCandidate.beforeImageLabel, fontSize = 12.sp, color = Color(0xFFFFCDD2))
                            }
                        }

                        // After row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F261D))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = GlowGreen, modifier = Modifier.size(16.dp))
                            Column {
                                Text("Aura Achievements:", fontSize = 11.sp, color = GlowGreen, fontWeight = FontWeight.Bold)
                                Text(currentCandidate.afterImageLabel, fontSize = 12.sp, color = GlowGreen)
                            }
                        }
                    }

                    // --- Cast Category Vote trigger ---
                    if (!hasVotedThisCandidate) {
                        Text(
                            text = "Vote their strong suit first:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VoteChip(
                                label = "Confidence",
                                tag = "vote_confidence_chip",
                                icon = Icons.Default.Mood,
                                color = GlowRose,
                                onClick = { viewModel.castCommunityVote(currentCandidate.id, "confidence") }
                            )
                            VoteChip(
                                label = "Fashion Fit",
                                tag = "vote_fashion_chip",
                                icon = Icons.Default.Checkroom,
                                color = GlowCyan,
                                onClick = { viewModel.castCommunityVote(currentCandidate.id, "fashion") }
                            )
                            VoteChip(
                                label = "Glow Up",
                                tag = "vote_glowup_chip",
                                icon = Icons.Default.Stars,
                                color = GlowPremiumGold,
                                onClick = { viewModel.castCommunityVote(currentCandidate.id, "glowUp") }
                            )
                        }
                    } else {
                        // Voted State - Show community stats!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(BorderDark)
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Your rating: ${chosenVoteCategory?.uppercase()} recorded!",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = GlowPremiumGold
                                )
                                Text("Live Community Feedback Percentage:", fontSize = 12.sp, color = TextWhite)
                                
                                CommunityMetricBar(label = "Confidence Presence", pct = currentCandidate.confidenceVote, color = GlowRose)
                                CommunityMetricBar(label = "Hairstyle & Fashion Fit", pct = currentCandidate.fashionVote, color = GlowCyan)
                                CommunityMetricBar(label = "Overall Glow-up Multipliers", pct = currentCandidate.glowUpVote, color = GlowPremiumGold)
                            }
                        }
                    }
                }
            }

            // --- Smash or Skip Swiper Buttons Layer ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Skip / Next Button (Left)
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(CardDark)
                        .border(1.dp, BorderDark, CircleShape)
                        .clickable { viewModel.swipeCandidate(liked = false) }
                        .testTag("skip_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Skip profile button",
                        tint = GlowRose,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Middle Quick Info
                Text("Swipe right if they glowed up", fontSize = 12.sp, color = TextMuted)

                // Smash / Liked GLOW Button (Right)
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(CardDark)
                        .border(1.dp, GlowGreen.copy(0.4f), CircleShape)
                        .clickable { viewModel.swipeCandidate(liked = true) }
                        .testTag("smash_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Smash beauty button",
                        tint = GlowGreen,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun VoteChip(label: String, tag: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BorderDark)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextWhite)
    }
}

@Composable
fun CommunityMetricBar(label: String, pct: Int, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 11.sp, color = TextMuted)
            Text("$pct%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
        }

        // Horizontal bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape)
                .background(SpaceBlack)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(pct.toFloat() / 100f)
                    .background(color)
            )
        }
    }
}
