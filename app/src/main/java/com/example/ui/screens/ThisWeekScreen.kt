package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.TaskEntity
import com.example.ui.VisionUiState
import com.example.ui.components.CapacityCheckBanner
import com.example.ui.components.HeroHorizonBannerImage
import com.example.ui.components.TaskCard
import com.example.ui.theme.LocalVisionPalette
import java.util.Locale

@Composable
fun ThisWeekScreen(
    state: VisionUiState,
    onToggleBusyDay: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onEditTask: (TaskEntity) -> Unit,
    onMoveUnfinishedNextWeek: () -> Unit,
    onChangeActiveWeek: (Int) -> Unit,
    onReviewPriorities: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVisionPalette.current
    val tasks = state.thisWeekTasks
    val totalCount = tasks.size
    val doneCount = state.thisWeekCompletedCount
    val unfinishedCount = state.thisWeekUnfinishedCount
    val progress = if (totalCount == 0) 0f else doneCount.toFloat() / totalCount.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "week_progress"
    )
    val effectiveMinutes = if (state.profile.busyDayMode) {
        tasks.size * 10
    } else {
        state.thisWeekMinutesTotal
    }

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            item {
                HeroOverviewCard(
                    userName = state.profile.userName,
                    activeWeek = state.profile.activeWeek,
                    doneCount = doneCount,
                    totalCount = totalCount,
                    progress = animatedProgress,
                    scheduledHours = effectiveMinutes / 60f,
                    budgetHours = state.profile.weeklyBudgetHours,
                    busyDayMode = state.profile.busyDayMode,
                    onPrevWeek = {
                        if (state.profile.activeWeek > 1) {
                            onChangeActiveWeek(state.profile.activeWeek - 1)
                        }
                    },
                    onNextWeek = {
                        if (state.profile.activeWeek < 52) {
                            onChangeActiveWeek(state.profile.activeWeek + 1)
                        }
                    }
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (state.profile.busyDayMode) palette.warningBg else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        if (state.profile.busyDayMode) palette.warningInk.copy(alpha = 0.35f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.profile.busyDayMode) palette.warningInk.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.primaryContainer
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = if (state.profile.busyDayMode) palette.warningInk
                                else MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "10-Minute Fallback Mode",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (state.profile.busyDayMode) palette.warningInk
                                else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (state.profile.busyDayMode) {
                                    "Showing quick 10-min wins for every task."
                                } else {
                                    state.profile.safeguardTip
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (state.profile.busyDayMode) palette.warningInk.copy(alpha = 0.85f)
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = state.profile.busyDayMode,
                            onCheckedChange = { onToggleBusyDay() },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = palette.warningInk,
                                checkedThumbColor = palette.warningBg
                            ),
                            modifier = Modifier.testTag("busy_day_switch")
                        )
                    }
                }
            }

            if (state.isGoalCapacityOver) {
                item {
                    CapacityCheckBanner(
                        plannedHours = state.plannedGoalWeeklyHours,
                        budgetHours = state.profile.weeklyBudgetHours,
                        onReviewPriorities = onReviewPriorities
                    )
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Column {
                        Text(
                            text = "This Week",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "$unfinishedCount remaining · $doneCount completed",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilledTonalButton(
                        onClick = onMoveUnfinishedNextWeek,
                        enabled = unfinishedCount > 0,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                        modifier = Modifier.testTag("move_unfinished_button")
                    ) {
                        Text("Move left", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Move unfinished tasks to next week",
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (tasks.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Week ${state.profile.activeWeek} is clear",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap + Add Task below to schedule your next focused step.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        goal = state.goalById(task.goalId),
                        busyDayMode = state.profile.busyDayMode,
                        onToggleDone = { onToggleTask(task) },
                        onEdit = { onEditTask(task) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroOverviewCard(
    userName: String,
    activeWeek: Int,
    doneCount: Int,
    totalCount: Int,
    progress: Float,
    scheduledHours: Float,
    budgetHours: Float,
    busyDayMode: Boolean,
    onPrevWeek: () -> Unit,
    onNextWeek: () -> Unit
) {
    val palette = LocalVisionPalette.current
    val ivory = Color(0xFFFFFBF6)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
    ) {
        HeroHorizonBannerImage(
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(palette.heroScrimStart, palette.heroScrimEnd)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = ivory.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        IconButton(
                            onClick = onPrevWeek,
                            enabled = activeWeek > 1,
                            modifier = Modifier.testTag("prev_week_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronLeft,
                                contentDescription = "Previous week",
                                tint = ivory.copy(alpha = if (activeWeek > 1) 1f else 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "WEEK $activeWeek",
                            style = MaterialTheme.typography.labelMedium,
                            color = ivory,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = onNextWeek,
                            enabled = activeWeek < 52,
                            modifier = Modifier.testTag("next_week_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Next week",
                                tint = ivory.copy(alpha = if (activeWeek < 52) 1f else 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(58.dp)) {
                    CircularProgressIndicator(
                        progress = { progress },
                        color = Color(0xFFF7D58B),
                        trackColor = ivory.copy(alpha = 0.25f),
                        strokeWidth = 5.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = ivory,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = userName,
                style = MaterialTheme.typography.displaySmall,
                color = ivory
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (busyDayMode) {
                    String.format(Locale.US, "Light mode: %.1fh total across %d quick wins", scheduledHours, totalCount)
                } else {
                    String.format(Locale.US, "%.1f / %.1f hrs budget · %d of %d done", scheduledHours, budgetHours, doneCount, totalCount)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = ivory.copy(alpha = 0.9f)
            )
        }
    }
}
