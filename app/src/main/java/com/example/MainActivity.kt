package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ListAlt
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.db.MoodDatabase
import com.example.data.repository.MoodRepository
import com.example.ui.components.AnalysisResultDialog
import com.example.ui.components.CameraCaptureDialog
import com.example.ui.screens.BreathingScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MoodViewModel
import com.example.ui.viewmodel.MoodViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                AnimoAiApp()
            }
        }
    }
}

@Composable
fun AnimoAiApp() {
    val context = LocalContext.current
    val database = remember { MoodDatabase.getDatabase(context) }
    val repository = remember { MoodRepository(database.moodDao()) }
    val viewModelFactory = remember { MoodViewModelFactory(repository) }

    val viewModel: MoodViewModel = viewModel(factory = viewModelFactory)

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val allEvaluations by viewModel.allEvaluations.collectAsStateWithLifecycle()
    val latestEvaluation by viewModel.latestEvaluation.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearError()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(modifier = Modifier.testTag("bottom_navigation_bar")) {
                NavigationBarItem(
                    selected = uiState.selectedTab == 0,
                    onClick = { viewModel.setSelectedTab(0) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == 0) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Inicio"
                        )
                    },
                    label = { Text("Inicio") },
                    modifier = Modifier.testTag("nav_item_home")
                )

                NavigationBarItem(
                    selected = uiState.selectedTab == 1,
                    onClick = { viewModel.setSelectedTab(1) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == 1) Icons.Filled.ListAlt else Icons.Outlined.ListAlt,
                            contentDescription = "Historial"
                        )
                    },
                    label = { Text("Historial") },
                    modifier = Modifier.testTag("nav_item_history")
                )

                NavigationBarItem(
                    selected = uiState.selectedTab == 2,
                    onClick = { viewModel.setSelectedTab(2) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.selectedTab == 2) Icons.Filled.SelfImprovement else Icons.Outlined.SelfImprovement,
                            contentDescription = "Respiración"
                        )
                    },
                    label = { Text("Respiración") },
                    modifier = Modifier.testTag("nav_item_breathing")
                )
            }
        }
    ) { innerPadding ->
        when (uiState.selectedTab) {
            0 -> HomeScreen(
                latestEvaluation = latestEvaluation,
                isAnalyzing = uiState.isAnalyzing,
                progressText = uiState.analysisProgressText,
                onStartEvaluation = { viewModel.openCameraPicker(true) },
                onViewDetail = { entity -> viewModel.showResultDetail(entity) },
                onNavigateToHistory = { viewModel.setSelectedTab(1) },
                onNavigateToBreathing = { viewModel.setSelectedTab(2) },
                onSampleFaceSelected = { sampleType -> viewModel.analyzeSampleFace(sampleType) },
                modifier = Modifier.padding(innerPadding)
            )

            1 -> HistoryScreen(
                evaluations = allEvaluations,
                onSelectEvaluation = { entity -> viewModel.showResultDetail(entity) },
                onDeleteEvaluation = { id -> viewModel.deleteEvaluation(id) },
                modifier = Modifier.padding(innerPadding)
            )

            2 -> BreathingScreen(
                modifier = Modifier.padding(innerPadding)
            )
        }

        // Camera Picker Sheet
        if (uiState.isCameraPickerOpen) {
            CameraCaptureDialog(
                onDismiss = { viewModel.openCameraPicker(false) },
                onImageSelected = { bitmap ->
                    viewModel.processCapturedImage(bitmap)
                },
                onSampleSelected = { sampleType ->
                    viewModel.openCameraPicker(false)
                    viewModel.analyzeSampleFace(sampleType)
                }
            )
        }

        // Active Analysis Result Sheet
        uiState.activeResultEntity?.let { resultEntity ->
            AnalysisResultDialog(
                entity = resultEntity,
                onDismiss = { viewModel.dismissResultModal() },
                onDelete = { id -> viewModel.deleteEvaluation(id) }
            )
        }
    }
}
