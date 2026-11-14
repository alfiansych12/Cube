package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.components.DockNavItem
import com.example.ui.components.FloatingBottomDock
import com.example.ui.screens.AlgorithmDetailScreen
import com.example.ui.screens.CameraScannerScreen
import com.example.ui.screens.FreePlayScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RoadmapDetailScreen
import com.example.ui.screens.ThreeByThreeScreen
import com.example.ui.screens.TimerScreen
import com.example.ui.screens.TwoByTwoScreen
import com.example.ui.theme.OledBlack
import com.example.ui.theme.RubikMasterTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )
        setContent {
            RubikMasterTheme {
                MainAppContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainAppContent(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val solves2x2 by viewModel.solves2x2.collectAsState()
    val solves3x3 by viewModel.solves3x3.collectAsState()

    // Handle back button on sub-screens
    BackHandler(enabled = currentScreen !is Screen.Home) {
        viewModel.navigateBack()
    }

    // Determine which screens hide the floating bottom dock
    val isSubScreen = currentScreen is Screen.AlgorithmDetail ||
            currentScreen is Screen.RoadmapDetail ||
            currentScreen is Screen.ThreeByThree ||
            currentScreen is Screen.TwoByTwo ||
            currentScreen is Screen.CameraScanner

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(OledBlack)
    ) {
        when (val screen = currentScreen) {
            is Screen.Home -> {
                HomeScreen(viewModel = viewModel)
            }
            is Screen.TwoByTwo -> {
                TwoByTwoScreen(viewModel = viewModel)
            }
            is Screen.ThreeByThree -> {
                ThreeByThreeScreen(viewModel = viewModel)
            }
            is Screen.AlgorithmDetail -> {
                AlgorithmDetailScreen(viewModel = viewModel)
            }
            is Screen.Timer -> {
                TimerScreen(viewModel = viewModel)
            }
            is Screen.FreePlay3D -> {
                FreePlayScreen(viewModel = viewModel)
            }
            is Screen.Progress -> {
                ProgressScreen(viewModel = viewModel)
            }
            is Screen.RoadmapDetail -> {
                RoadmapDetailScreen(cube = screen.cube, viewModel = viewModel)
            }
            is Screen.CameraScanner -> {
                CameraScannerScreen(viewModel = viewModel)
            }
        }

        if (!isSubScreen) {
            val hasSolves = (solves2x2.size + solves3x3.size) > 0
            FloatingBottomDock(
                modifier = Modifier.align(Alignment.BottomCenter),
                items = listOf(
                    DockNavItem(
                        id = "home",
                        label = "Beranda",
                        icon = Icons.Default.Home,
                        selected = currentScreen is Screen.Home,
                        onClick = { viewModel.navigateTo(Screen.Home) }
                    ),
                    DockNavItem(
                        id = "timer",
                        label = "Timer",
                        icon = Icons.Default.Timer,
                        selected = currentScreen is Screen.Timer,
                        showBadgeDot = !hasSolves && currentScreen !is Screen.Timer,
                        onClick = { viewModel.navigateTo(Screen.Timer) }
                    ),
                    DockNavItem(
                        id = "lab3d",
                        label = "Lab 3D",
                        icon = Icons.Default.ViewInAr,
                        selected = currentScreen is Screen.FreePlay3D,
                        onClick = { viewModel.navigateTo(Screen.FreePlay3D) }
                    ),
                    DockNavItem(
                        id = "progress",
                        label = "Progres",
                        icon = Icons.Default.BarChart,
                        selected = currentScreen is Screen.Progress,
                        onClick = { viewModel.navigateTo(Screen.Progress) }
                    )
                )
            )
        }
    }
}
