package com.prassistant.mobile

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prassistant.mobile.ui.screens.*
import com.prassistant.mobile.ui.theme.*

class MainActivity : ComponentActivity() {
    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PRAssistantTheme {
                MainAppScaffold(viewModel)
            }
        }
    }
}

data class NavItem(val screen: Screen, val icon: ImageVector)

@Composable
fun MainAppScaffold(viewModel: AppViewModel) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Projects) }
    val uiState by viewModel.uiState.collectAsState()

    val navItems = listOf(
        NavItem(Screen.Projects, Icons.Default.Folder),
        NavItem(Screen.PRReviews, Icons.Default.FactCheck),
        NavItem(Screen.MergeTrain, Icons.Default.AltRoute),
        NavItem(Screen.Simulator, Icons.Default.PlayCircle)
    )

    Scaffold(
        topBar = {
            Surface(
                color = PureWhite,
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(BrandBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("PR", color = PureWhite, fontWeight = FontWeight.Black, fontSize = 12.sp)
                        }
                        Column {
                            Text(
                                text = "AI PR Assistant",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = SlateTextPrimary
                            )
                            Text(
                                text = "AWS EC2 • 16.178.136.239 • ${uiState.repos.count { it.isConnected }} Monitored",
                                fontSize = 10.sp,
                                color = SlateTextSecondary
                            )
                        }
                    }

                    // Live Status Indicator Pill
                    val isOnline = uiState.health != null
                    Surface(
                        color = if (isOnline) EmeraldSuccessLight else AmberWarningLight,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (isOnline) EmeraldSuccess else AmberWarning)
                            )
                            Text(
                                text = if (isOnline) "ONLINE" else "CONNECTING",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isOnline) EmeraldSuccess else AmberWarning
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = PureWhite,
                tonalElevation = 4.dp
            ) {
                navItems.forEach { item ->
                    val selected = currentScreen == item.screen
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentScreen = item.screen },
                        icon = { Icon(item.icon, contentDescription = item.screen.title) },
                        label = {
                            Text(
                                text = item.screen.title,
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BrandBlue,
                            selectedTextColor = BrandBlue,
                            indicatorColor = BrandBlueLight,
                            unselectedIconColor = SlateTextSecondary,
                            unselectedTextColor = SlateTextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.Projects -> ProjectsScreen(viewModel)
                Screen.PRReviews -> PRReviewsScreen(viewModel)
                Screen.MergeTrain -> MergeTrainScreen(viewModel)
                Screen.Simulator -> SimulatorScreen(viewModel)
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = BrandBlue
                )
            }
        }
    }
}
