package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class MotivationVideoCard(
    val id: Int,
    val title: String,
    val views: String,
    val topicTag: String,
    val initialLikes: Int,
    val profileName: String,
    val bgColors: List<Color>
)

@Composable
fun MotivationScreen() {
    val scrollState = rememberScrollState()

    val videoList = remember {
        listOf(
            MotivationVideoCard(
                id = 0,
                title = "How I fixed a weak slouched jawline: The 3 step posture blueprint (wall stands, mewing technique)",
                views = "1.4M views",
                topicTag = "Jawline & Posture",
                initialLikes = 142000,
                profileName = "Marcus.Aesthetic",
                bgColors = listOf(Color(0xFF2C191D), Color(0xFF140D0E))
            ),
            MotivationVideoCard(
                id = 1,
                title = "No-BS 10 Minute Glass Skincare Routine that actually clears dry cheek blemishes",
                views = "842K views",
                topicTag = "Glass Skincare",
                initialLikes = 94800,
                profileName = "Sofia.SkinGlaze",
                bgColors = listOf(Color(0xFF121F1B), Color(0xFF0A1210))
            ),
            MotivationVideoCard(
                id = 2,
                title = "How to select outfit colors for warm undertones vs slate neutral layers",
                views = "2.1M views",
                topicTag = "Wardrobe Colors",
                initialLikes = 210200,
                profileName = "AlphaStyle.Vibe",
                bgColors = listOf(Color(0xFF1B1221), Color(0xFF0E0912))
            ),
            MotivationVideoCard(
                id = 3,
                title = "Extreme transformation motivation compilations: Day 1 Baseline vs Day 90 Greek God Rating",
                views = "3.8M views",
                topicTag = "90-Day Challenge",
                initialLikes = 482000,
                profileName = "GlowUp.Official",
                bgColors = listOf(Color(0xFF261D13), Color(0xFF14100B))
            )
        )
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
                    text = "AURA VIRAL",
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = GlowPremiumGold,
                    letterSpacing = 2.sp
                )
                Text(
                    text = "Motivation Feed",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextWhite
                )
            }
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(GlowRose.copy(0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("🔥 LIVE", fontSize = 11.sp, color = GlowRose, fontWeight = FontWeight.Bold)
            }
        }

        // List of scrolling items resembling video card widgets
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            videoList.forEach { video ->
                MotivationVideoWidget(video)
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun MotivationVideoWidget(video: MotivationVideoCard) {
    var hasLiked by remember { mutableStateOf(false) }
    var likesCount by remember { mutableStateOf(video.initialLikes) }

    val iconColor by animateColorAsState(
        targetValue = if (hasLiked) GlowRose else TextWhite,
        label = "heart"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderDark, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardDark)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile section and tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Profile Initials Bubble
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(BorderDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(video.profileName.take(1).uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Black, color = GlowPremiumGold)
                    }

                    Text(video.profileName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextWhite)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GlowPremiumGold.copy(0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(video.topicTag, fontSize = 11.sp, color = GlowPremiumGold, fontWeight = FontWeight.Bold)
                }
            }

            // Beautiful media mockup overlay box with play icon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.verticalGradient(video.bgColors))
                    .clickable { hasLiked = !hasLiked; if (hasLiked) likesCount++ else likesCount-- },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Glowing Play trigger icon
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(SpaceBlack.copy(0.4f))
                            .border(1.dp, TextWhite.copy(0.3f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Play video preview trigger", tint = TextWhite, modifier = Modifier.size(28.dp))
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(0.6f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(GlowCyan)
                        )
                        Text("Aesthetic Soundtrack Active", fontSize = 10.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                    }
                }

                // Views overlay badge bottom left
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(0.7f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(video.views, fontSize = 11.sp, color = TextWhite, fontWeight = FontWeight.Bold)
                }
            }

            // Title
            Text(
                text = video.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextWhite,
                lineHeight = 20.sp
            )

            Divider(color = BorderDark, thickness = 1.dp)

            // Interactivity bottom row (like, share icons)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Likes counter
                Row(
                    modifier = Modifier
                        .clickable { hasLiked = !hasLiked; if (hasLiked) likesCount++ else likesCount-- }
                        .testTag("like_button_${video.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (hasLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Like button icon",
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (likesCount >= 1000) "${likesCount / 1000}k" else "$likesCount",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                }

                // Share button with copy notification simulated
                Row(
                    modifier = Modifier.clickable { },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Share guides", tint = TextMuted, modifier = Modifier.size(18.dp))
                    Text("Copy Link", fontSize = 12.sp, color = TextMuted)
                }
            }
        }
    }
}
