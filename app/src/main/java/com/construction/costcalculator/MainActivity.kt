package com.construction.costcalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import com.construction.costcalculator.ui.screens.BlueprintCodeScreen
import com.construction.costcalculator.ui.screens.PricesScreen
import com.construction.costcalculator.ui.screens.ProjectInputScreen
import com.construction.costcalculator.ui.screens.ResultsScreen
import com.construction.costcalculator.ui.screens.ToolsAndProjectsScreen
import com.construction.costcalculator.ui.theme.ConstructionCostTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ConstructionCostTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    ConstructionCostAppRoot()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConstructionCostAppRoot(
    viewModel: MainViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "حاسبة البناء الشاملة",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (state.marketPriceIsLive) {
                                "تقدير هندسي • أسعار السوق الليبي محدثة تلقائياً"
                            } else {
                                "تقدير هندسي • السوق الليبي (${state.input.libyaRegion.arabicName})"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                AppTab.entries.forEach { tab ->
                    val icon = when (tab) {
                        AppTab.INPUT -> Icons.Default.HomeWork
                        AppTab.BLUEPRINT -> Icons.Default.Code
                        AppTab.RESULTS -> Icons.Default.PieChart
                        AppTab.PRICES -> Icons.Default.AttachMoney
                        AppTab.TOOLS -> Icons.Default.Build
                    }
                    NavigationBarItem(
                        selected = state.activeTab == tab,
                        onClick = { viewModel.selectTab(tab) },
                        icon = { Icon(icon, contentDescription = tab.title) },
                        label = {
                            Text(
                                text = tab.title,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state.activeTab) {
            AppTab.INPUT -> ProjectInputScreen(
                input = state.input,
                result = state.result,
                onUpdateInput = viewModel::updateInput,
                onCurrencyChange = viewModel::changeCurrency,
                onRegionChange = viewModel::changeLibyaRegion,
                onViewResults = { viewModel.selectTab(AppTab.RESULTS) },
                modifier = contentModifier
            )
            AppTab.BLUEPRINT -> BlueprintCodeScreen(
                codeText = state.codeInputText,
                activeBlueprint = state.activeBlueprint,
                activeHtmlDocument = state.activeHtmlDocument,
                input = state.input,
                result = state.result,
                onCodeTextChange = viewModel::updateCodeText,
                onApplyCode = viewModel::applyBuildingCode,
                onViewFullResults = { viewModel.selectTab(AppTab.RESULTS) },
                modifier = contentModifier
            )
            AppTab.RESULTS -> ResultsScreen(
                input = state.input,
                result = state.result,
                onSaveProject = viewModel::saveCurrentProject,
                modifier = contentModifier
            )
            AppTab.PRICES -> PricesScreen(
                input = state.input,
                isSyncing = state.isSyncingPrices,
                lastUpdated = state.marketPriceLastUpdated,
                isLiveSynced = state.marketPriceIsLive,
                onUpdateInput = viewModel::updateInput,
                onRegionChange = viewModel::changeLibyaRegion,
                onToggleAutoSync = viewModel::toggleAutoSyncLibyaPrices,
                onSyncNow = { viewModel.syncLibyaPricesNow(showSuccessBanner = true) },
                onResetDefaults = viewModel::resetPricesToDefaults,
                modifier = contentModifier
            )
            AppTab.TOOLS -> ToolsAndProjectsScreen(
                savedProjects = state.savedProjects,
                onNewProject = viewModel::createNewProject,
                onLoadProject = viewModel::loadProject,
                onDeleteProject = viewModel::deleteProject,
                modifier = contentModifier
            )
        }
    }
}
