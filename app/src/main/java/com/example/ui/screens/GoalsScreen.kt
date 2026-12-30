package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarViewMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.GoalEntity
import com.example.data.model.GoalsLayoutMode
import com.example.ui.VisionUiState
import com.example.ui.components.CapacityCheckBanner
import com.example.ui.components.CategoryPill
import com.example.ui.components.GoalArtwork
import com.example.ui.components.rememberCategoryColor
import java.util.Locale

@Composable
fun GoalsScreen(
    state: VisionUiState,
    onChangeLayout: (GoalsLayoutMode) -> Unit,
    onToggleQuarter: (GoalEntity, Int) -> Unit,
    onTogglePostponed: (GoalEntity) -> Unit,
    onEditGoal: (GoalEntity) -> Unit,
    onAddGoal: () -> Unit,
    onReviewPriorities: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGoals = state.activeGoals
    val postponedGoals = state.postponedGoals

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "My 2027 Goals",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${state.totalQuarterMilestonesDone}/${state.totalQuarterMilestonesCount} quarterly milestones hit",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onAddGoal,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("add_goal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Goal")
                        }
                    }

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("goals_layout_toggle")
                    ) {
                        GoalsLayoutMode.entries.forEachIndexed { index, mode ->
                            SegmentedButton(
                                selected = state.profile.layoutMode == mode,
                                onClick = { onChangeLayout(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = GoalsLayoutMode.entries.size
                                ),
                                icon = {
                                    Icon(
                                        imageVector = if (mode == GoalsLayoutMode.CARDS) {
                                            Icons.Rounded.GridView
                                        } else {
                                            Icons.Rounded.CalendarViewMonth
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = if (mode == GoalsLayoutMode.CARDS) "Visual Cards" else "Planner View",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                modifier = Modifier.testTag("layout_mode_${mode.name.lowercase(Locale.US)}")
                            )
                        }
                    }
                }
            }

            item {
                CapacityCheckBanner(
                    plannedHours = state.plannedGoalWeeklyHours,
                    budgetHours = state.profile.weeklyBudgetHours,
                    onReviewPriorities = onReviewPriorities
                )
            }

            if (state.profile.layoutMode == GoalsLayoutMode.CARDS) {
                items(activeGoals, key = { it.id }) { goal ->
                    VisualGoalCard(
                        goal = goal,
                        onToggleQuarter = { q -> onToggleQuarter(goal, q) },
                        onTogglePostponed = { onTogglePostponed(goal) },
                        onEdit = { onEditGoal(goal) }
                    )
                }

                if (postponedGoals.isNotEmpty()) {
                    item {
                        Text(
                            text = "Postponed to Protect Focus",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    items(postponedGoals, key = { "postponed_${it.id}" }) { goal ->
                        VisualGoalCard(
                            goal = goal,
                            onToggleQuarter = { q -> onToggleQuarter(goal, q) },
                            onTogglePostponed = { onTogglePostponed(goal) },
                            onEdit = { onEditGoal(goal) }
                        )
                    }
                }
            } else {
                items(listOf(1, 2, 3, 4), key = { "quarter_$it" }) { quarter ->
                    QuarterPlannerBlock(
                        quarter = quarter,
                        goals = activeGoals,
                        onToggleQuarter = onToggleQuarter,
                        onEditGoal = onEditGoal
                    )
                }
                if (postponedGoals.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = "Parked / Postponed (${postponedGoals.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                postponedGoals.forEach { goal ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "${goal.title} · ${goal.weeklyHours}h/wk",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedButton(onClick = { onTogglePostponed(goal) }) {
                                            Text("Activate")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VisualGoalCard(
    goal: GoalEntity,
    onToggleQuarter: (Int) -> Unit,
    onTogglePostponed: () -> Unit,
    onEdit: () -> Unit
) {
    val accent = rememberCategoryColor(goal.category)
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (goal.isPostponed) 0.72f else 1f)
            .animateContentSize()
            .testTag("goal_card_${goal.id}")
    ) {
        Column {
            Box(modifier = Modifier.fillMaxWidth()) {
                GoalArtwork(
                    artKey = goal.artKey,
                    contentDescription = "${goal.title} visual card banner"
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Surface(
                        color = Color(0xD91E1510),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (goal.isPostponed) {
                                "POSTPONED"
                            } else {
                                String.format(Locale.US, "P%d · %.1f h/wk", goal.priorityRank, goal.weeklyHours)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFF8F0),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        color = Color(0xD91E1510),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = "Due ${goal.deadline}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFF8F0),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        CategoryPill(label = goal.category, accent = accent)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Row {
                        IconButton(
                            onClick = onTogglePostponed,
                            modifier = Modifier.testTag("goal_postpone_${goal.id}")
                        ) {
                            Icon(
                                imageVector = if (goal.isPostponed) Icons.Rounded.PlayCircleOutline else Icons.Rounded.PauseCircleOutline,
                                contentDescription = if (goal.isPostponed) "Activate goal" else "Postpone goal",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier.testTag("goal_edit_${goal.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit goal ${goal.title}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Flag,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier
                            .size(15.dp)
                            .padding(top = 2.dp)
                    )
                    Text(
                        text = goal.measurableTarget,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Start: ${goal.startingPoint}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "QUARTERLY MILESTONES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${goal.completedQuarters}/4",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { goal.progressFraction },
                    color = accent,
                    trackColor = accent.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MilestoneRow(1, goal.q1Milestone, goal.q1Done, accent) { onToggleQuarter(1) }
                    MilestoneRow(2, goal.q2Milestone, goal.q2Done, accent) { onToggleQuarter(2) }
                    MilestoneRow(3, goal.q3Milestone, goal.q3Done, accent) { onToggleQuarter(3) }
                    MilestoneRow(4, goal.q4Milestone, goal.q4Done, accent) { onToggleQuarter(4) }
                }
            }
        }
    }
}

@Composable
private fun MilestoneRow(
    quarter: Int,
    text: String,
    done: Boolean,
    accent: Color,
    onToggle: () -> Unit
) {
    Surface(
        color = if (done) accent.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onToggle)
            .semantics {
                contentDescription = "Q$quarter milestone $text, ${if (done) "completed" else "incomplete"}"
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(if (done) accent else MaterialTheme.colorScheme.surface)
            ) {
                if (done) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                } else {
                    Text(
                        text = "Q$quarter",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuarterPlannerBlock(
    quarter: Int,
    goals: List<GoalEntity>,
    onToggleQuarter: (GoalEntity, Int) -> Unit,
    onEditGoal: (GoalEntity) -> Unit
) {
    val label = when (quarter) {
        1 -> "Q1 · Jan – Mar"
        2 -> "Q2 · Apr – Jun"
        3 -> "Q3 · Jul – Sep"
        else -> "Q4 · Oct – Dec"
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                val qDone = goals.count {
                    when (quarter) {
                        1 -> it.q1Done
                        2 -> it.q2Done
                        3 -> it.q3Done
                        else -> it.q4Done
                    }
                }
                Text(
                    text = "$qDone / ${goals.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            goals.forEach { goal ->
                val accent = rememberCategoryColor(goal.category)
                val text = when (quarter) {
                    1 -> goal.q1Milestone
                    2 -> goal.q2Milestone
                    3 -> goal.q3Milestone
                    else -> goal.q4Milestone
                }
                val done = when (quarter) {
                    1 -> goal.q1Done
                    2 -> goal.q2Done
                    3 -> goal.q3Done
                    else -> goal.q4Done
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .clickable { onToggleQuarter(goal, quarter) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (done) accent else accent.copy(alpha = 0.35f))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = goal.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                            ),
                            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = { onEditGoal(goal) }) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit ${goal.title}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
