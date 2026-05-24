package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.GlowUpViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainContentHolder()
            }
        }
    }
}

@Composable
fun MainContentHolder() {
    val viewModel: GlowUpViewModel = viewModel()
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            LuxuryBottomBar(
                activeTab = activeTab,
                onTabSelected = { viewModel.setTab(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(SpaceBlack)
        ) {
            when (activeTab) {
                "dashboard" -> DashboardScreen(viewModel = viewModel)
                "scanner" -> ScannerScreen(viewModel = viewModel)
                "timeline" -> TimelineScreen(viewModel = viewModel)
                "feed" -> RateMyGlowUpScreen(viewModel = viewModel)
                "preview" -> FuturePredictScreen(viewModel = viewModel)
                "motivation" -> MotivationScreen()
            }
        }
    }
}

@Composable
fun LuxuryBottomBar(
    activeTab: String,
    onTabSelected: (String) -> Unit
) {
    // Elegant floating translucent dark dock or standard persistent bar with direct M3 stylings
    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .border(1.dp, BorderDark, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
        containerColor = CardDark,
        tonalElevation = 8.dp
    ) {
        listOf(
            Triple("dashboard", "Aura", Icons.Default.Dashboard),
            Triple("scanner", "AI Scan", Icons.Default.CameraAlt),
            Triple("timeline", "Timeline", Icons.Default.History),
            Triple("feed", "Rate", Icons.Default.RateReview),
            Triple("preview", "Future", Icons.Default.Insights),
            Triple("motivation", "vibe", Icons.Default.QueuePlayNext)
        ).forEach { (tabId, label, icon) ->
            val isSelected = activeTab == tabId

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tabId) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = "$label tab button",
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = SpaceBlack,
                    selectedTextColor = GlowPremiumGold,
                    indicatorColor = GlowPremiumGold,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted
                ),
                modifier = Modifier.testTag("nav_item_$tabId")
            )
        }
    }
}
