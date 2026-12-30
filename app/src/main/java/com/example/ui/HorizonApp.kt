package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity
import com.example.export.HtmlExporter
import com.example.ui.components.GoalEditorSheet
import com.example.ui.components.PriorityBalanceSheet
import com.example.ui.components.SettingsAndExportSheet
import com.example.ui.components.TaskEditorSheet
import com.example.ui.screens.FourWeeksScreen
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.ThisWeekScreen
import com.example.ui.theme.Horizon2027Theme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HorizonApp(viewModel: VisionViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(DashboardTab.THIS_WEEK) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var showTaskSheet by remember { mutableStateOf(false) }
    var taskSheetDefaultWeek by remember { mutableStateOf(1) }

    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var showGoalSheet by remember { mutableStateOf(false) }

    var showPrioritySheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    val saveHtmlLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val html = HtmlExporter.generateStandaloneHtml(
                        profile = state.profile,
                        goals = state.goals,
                        tasks = state.tasks
                    )
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(html.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    snackbarHostState.showSnackbar("Saved standalone HTML dashboard!")
                }.onFailure {
                    snackbarHostState.showSnackbar("Could not save HTML file.")
                }
            }
        }
    }

    val triggerDownloadHtml = {
        saveHtmlLauncher.launch("horizon-2027-dashboard.html")
    }

    val triggerShareHtml = {
        val html = HtmlExporter.generateStandaloneHtml(
            profile = state.profile,
            goals = state.goals,
            tasks = state.tasks
        )
        HtmlExporter.shareHtmlFile(context, html)
    }

    val triggerRollover: (Int) -> Unit = { fromWeek ->
        viewModel.moveUnfinishedToNextWeek(fromWeek) { result ->
            scope.launch {
                if (result.movedCount > 0) {
                    val action = snackbarHostState.showSnackbar(
                        message = "Moved ${result.movedCount} unfinished task(s) to Week ${result.toWeek}",
                        actionLabel = "Undo",
                        duration = SnackbarDuration.Long
                    )
                    if (action == SnackbarResult.ActionPerformed) {
                        viewModel.undoLastRollover()
                    }
                } else {
                    snackbarHostState.showSnackbar("Everything in Week $fromWeek is already complete!")
                }
            }
        }
    }

    Horizon2027Theme(paletteId = state.profile.paletteId) {
        if (state.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavRail = maxWidth >= 600.dp

                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = "Horizon 2027",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = triggerDownloadHtml,
                                    modifier = Modifier.testTag("topbar_download_html_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Download,
                                        contentDescription = "Download standalone HTML dashboard",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { showSettingsSheet = true },
                                    modifier = Modifier.testTag("topbar_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = "Palette, layout, and export settings",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    },
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            onClick = {
                                if (activeTab == DashboardTab.GOALS) {
                                    editingGoal = null
                                    showGoalSheet = true
                                } else {
                                    editingTask = null
                                    taskSheetDefaultWeek = if (activeTab == DashboardTab.FOUR_WEEKS) {
                                        state.selectedWeekPlanTab
                                    } else {
                                        state.profile.activeWeek
                                    }
                                    showTaskSheet = true
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                            text = {
                                Text(if (activeTab == DashboardTab.GOALS) "Add Goal" else "Add Task")
                            },
                            modifier = Modifier.testTag("main_fab")
                        )
                    },
                    bottomBar = {
                        if (!useNavRail) {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                DashboardTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useNavRail) {
                            NavigationRail(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                DashboardTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { activeTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = tabIcon(tab, selected),
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }

                        Crossfade(
                            targetState = activeTab,
                            label = "dashboard_tab",
                            modifier = Modifier.weight(1f)
                        ) { tab ->
                            when (tab) {
                                DashboardTab.THIS_WEEK -> ThisWeekScreen(
                                    state = state,
                                    onToggleBusyDay = viewModel::toggleBusyDayMode,
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    onEditTask = { task ->
                                        editingTask = task
                                        taskSheetDefaultWeek = task.weekNumber
                                        showTaskSheet = true
                                    },
                                    onMoveUnfinishedNextWeek = {
                                        triggerRollover(state.profile.activeWeek)
                                    },
                                    onChangeActiveWeek = viewModel::setActiveWeek,
                                    onReviewPriorities = { showPrioritySheet = true }
                                )

                                DashboardTab.GOALS -> GoalsScreen(
                                    state = state,
                                    onChangeLayout = viewModel::setLayoutMode,
                                    onToggleQuarter = viewModel::toggleQuarterMilestone,
                                    onTogglePostponed = viewModel::toggleGoalPostponed,
                                    onEditGoal = { goal ->
                                        editingGoal = goal
                                        showGoalSheet = true
                                    },
                                    onAddGoal = {
                                        editingGoal = null
                                        showGoalSheet = true
                                    },
                                    onReviewPriorities = { showPrioritySheet = true }
                                )

                                DashboardTab.FOUR_WEEKS -> FourWeeksScreen(
                                    state = state,
                                    onSelectWeekTab = viewModel::selectWeekPlanTab,
                                    onSetActiveWeek = { week ->
                                        viewModel.setActiveWeek(week)
                                        activeTab = DashboardTab.THIS_WEEK
                                    },
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    onEditTask = { task ->
                                        editingTask = task
                                        taskSheetDefaultWeek = task.weekNumber
                                        showTaskSheet = true
                                    },
                                    onMoveUnfinishedFromWeek = triggerRollover,
                                    onReviewPriorities = { showPrioritySheet = true }
                                )
                            }
                        }
                    }
                }

                if (showTaskSheet) {
                    TaskEditorSheet(
                        initialTask = editingTask,
                        defaultWeek = taskSheetDefaultWeek,
                        goals = state.goals,
                        onSave = viewModel::saveTask,
                        onDelete = viewModel::deleteTask,
                        onDismiss = { showTaskSheet = false }
                    )
                }

                if (showGoalSheet) {
                    GoalEditorSheet(
                        initialGoal = editingGoal,
                        onSave = viewModel::saveGoal,
                        onDelete = viewModel::deleteGoal,
                        onDismiss = { showGoalSheet = false }
                    )
                }

                if (showPrioritySheet) {
                    PriorityBalanceSheet(
                        state = state,
                        onTogglePostponed = viewModel::toggleGoalPostponed,
                        onApplyRecommended = viewModel::applySuggestedPostponements,
                        onUpdateBudget = { newBudget ->
                            val p = state.profile
                            viewModel.updateProfile(
                                p.userName,
                                newBudget,
                                p.startingContext,
                                p.derailmentTrigger,
                                p.safeguardTip
                            )
                        },
                        onDismiss = { showPrioritySheet = false }
                    )
                }

                if (showSettingsSheet) {
                    SettingsAndExportSheet(
                        profile = state.profile,
                        onSelectPalette = viewModel::setPalette,
                        onSelectLayout = viewModel::setLayoutMode,
                        onSaveProfile = viewModel::updateProfile,
                        onDownloadHtml = triggerDownloadHtml,
                        onShareHtml = triggerShareHtml,
                        onDismiss = { showSettingsSheet = false }
                    )
                }
            }
        }
    }
}

private fun tabIcon(tab: DashboardTab, selected: Boolean) = when (tab) {
    DashboardTab.THIS_WEEK -> if (selected) Icons.Rounded.Today else Icons.Outlined.Today
    DashboardTab.GOALS -> if (selected) Icons.Rounded.Flag else Icons.Outlined.Flag
    DashboardTab.FOUR_WEEKS -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
}
