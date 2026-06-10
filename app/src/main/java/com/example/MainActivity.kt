package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.util.TranslationHelper.t
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.ScholarshipViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ScholarshipViewModel = viewModel()
                val profile by viewModel.studentProfile.collectAsState()
                val amharicEnabled = profile.amharicEnabled

                Scaffold(
                    bottomBar = {
                        ScholarBottomNavigation(
                            currentScreen = viewModel.currentScreen,
                            onTabSelected = { screen -> viewModel.navigateTo(screen) },
                            amharicEnabled = amharicEnabled
                        )
                    },
                    modifier = Modifier.fillMaxSize().testTag("main_scaffold_root")
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Smooth transition between screens (Motion Rule - under 300ms)
                        Crossfade(
                            targetState = viewModel.currentScreen,
                            animationSpec = tween(250),
                            label = "screen_transitions"
                        ) { screen ->
                            when (screen) {
                                AppScreen.DASHBOARD -> DashboardScreen(
                                    viewModel = viewModel,
                                    amharicEnabled = amharicEnabled
                                )
                                AppScreen.MATCHING -> MatchingScreen(
                                    viewModel = viewModel,
                                    amharicEnabled = amharicEnabled
                                )
                                AppScreen.TRACKER -> TrackerScreen(
                                    viewModel = viewModel,
                                    amharicEnabled = amharicEnabled
                                )
                                AppScreen.AI_ASSISTANT -> AssistantScreen(
                                    viewModel = viewModel,
                                    amharicEnabled = amharicEnabled
                                )
                                AppScreen.PROFILE -> ProfileScreen(
                                    viewModel = viewModel,
                                    amharicEnabled = amharicEnabled
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScholarBottomNavigation(
    currentScreen: AppScreen,
    onTabSelected: (AppScreen) -> Unit,
    amharicEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    // Bottom Navigation Custom premium bar layout (respects WindowInsets navigationBarsPadding)
    NavigationBar(
        tonalElevation = 8.dp,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .navigationBarsPadding() // Mandated Safe Areas Padding
            .height(68.dp)
            .testTag("app_bottom_navigation_bar")
    ) {
        val items = listOf(
            NavigationItem(AppScreen.DASHBOARD, Icons.Default.Home, t("Explore", "አስስ", amharicEnabled), "tab_explore"),
            NavigationItem(AppScreen.MATCHING, Icons.Default.ThumbUp, t("AI Match", "ማዛመጃ", amharicEnabled), "tab_aimatch"),
            NavigationItem(AppScreen.TRACKER, Icons.Default.CheckCircle, t("Tracker", "መከታተያ", amharicEnabled), "tab_tracker"),
            NavigationItem(AppScreen.AI_ASSISTANT, Icons.Default.Star, t("Counselor", "ረዳት", amharicEnabled), "tab_assistant"),
            NavigationItem(AppScreen.PROFILE, Icons.Default.Settings, t("Profile", "ማህደር", amharicEnabled), "tab_settings")
        )

        items.forEach { item ->
            val isSelected = currentScreen == item.screen
            val tintColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)

            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.screen) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = tintColor,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold,
                        color = tintColor
                    )
                },
                alwaysShowLabel = true,
                modifier = Modifier.testTag(item.testTag)
            )
        }
    }
}

data class NavigationItem(
    val screen: AppScreen,
    val icon: ImageVector,
    val label: String,
    val testTag: String
)
