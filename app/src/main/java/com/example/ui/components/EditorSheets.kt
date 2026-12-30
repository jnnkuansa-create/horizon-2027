package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.GoalCategory
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity
import java.util.Locale

private val dayOptions = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
private val durationOptions = listOf(15, 30, 45, 60, 90)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    initialTask: TaskEntity?,
    defaultWeek: Int,
    goals: List<GoalEntity>,
    onSave: (TaskEntity) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(initialTask) { mutableStateOf(initialTask?.title ?: "") }
    var weekNumber by remember(initialTask) { mutableStateOf((initialTask?.weekNumber ?: defaultWeek).toString()) }
    var suggestedDay by remember(initialTask) { mutableStateOf(initialTask?.suggestedDay ?: "Mon") }
    var estimatedMinutes by remember(initialTask) { mutableIntStateOf(initialTask?.estimatedMinutes ?: 30) }
    var tenMinFallback by remember(initialTask) { mutableStateOf(initialTask?.tenMinFallback ?: "") }
    var selectedGoalId by remember(initialTask) {
        mutableStateOf(initialTask?.goalId ?: goals.firstOrNull()?.id)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = if (initialTask == null) "New Task" else "Edit Task",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task title") },
                placeholder = { Text("e.g., Outline Q1 project milestone") },
                singleLine = false,
                maxLines = 2,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            OutlinedTextField(
                value = tenMinFallback,
                onValueChange = { tenMinFallback = it },
                label = { Text("10-minute fallback (busy days)") },
                placeholder = { Text("e.g., Write 3 quick bullet points") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_fallback_input")
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = weekNumber,
                    onValueChange = { value -> weekNumber = value.filter { it.isDigit() }.take(2) },
                    label = { Text("Week #") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = estimatedMinutes.toString(),
                    onValueChange = { value ->
                        val parsed = value.filter { it.isDigit() }.toIntOrNull()
                        if (parsed != null) estimatedMinutes = parsed.coerceIn(5, 240)
                    },
                    label = { Text("Minutes") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Quick estimate", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    durationOptions.forEach { mins ->
                        FilterChip(
                            selected = estimatedMinutes == mins,
                            onClick = { estimatedMinutes = mins },
                            label = { Text("${mins}m") }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Suggested day", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayOptions.forEach { day ->
                        FilterChip(
                            selected = suggestedDay == day,
                            onClick = { suggestedDay = day },
                            label = { Text(day) }
                        )
                    }
                }
            }

            if (goals.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Linked goal", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        goals.forEach { goal ->
                            FilterChip(
                                selected = selectedGoalId == goal.id,
                                onClick = { selectedGoalId = goal.id },
                                label = { Text(goal.category) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (initialTask != null) {
                    OutlinedButton(
                        onClick = {
                            onDelete(initialTask.id)
                            onDismiss()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("delete_task_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete task",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isNotEmpty()) {
                            val parsedWeek = (weekNumber.toIntOrNull() ?: defaultWeek).coerceIn(1, 52)
                            onSave(
                                (initialTask ?: TaskEntity(title = trimmed)).copy(
                                    title = trimmed,
                                    goalId = selectedGoalId,
                                    weekNumber = parsedWeek,
                                    suggestedDay = suggestedDay,
                                    estimatedMinutes = estimatedMinutes.coerceIn(5, 240),
                                    tenMinFallback = tenMinFallback.trim()
                                )
                            )
                            onDismiss()
                        }
                    },
                    enabled = title.trim().isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("save_task_button")
                ) {
                    Text(if (initialTask == null) "Add Task" else "Save Changes")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalEditorSheet(
    initialGoal: GoalEntity?,
    onSave: (GoalEntity) -> Unit,
    onDelete: (GoalEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(initialGoal) { mutableStateOf(initialGoal?.title ?: "") }
    var category by remember(initialGoal) { mutableStateOf(initialGoal?.category ?: GoalCategory.CAREER.name) }
    var measurableTarget by remember(initialGoal) { mutableStateOf(initialGoal?.measurableTarget ?: "") }
    var startingPoint by remember(initialGoal) { mutableStateOf(initialGoal?.startingPoint ?: "") }
    var deadline by remember(initialGoal) { mutableStateOf(initialGoal?.deadline ?: "Dec 2027") }
    var weeklyHours by remember(initialGoal) { mutableFloatStateOf(initialGoal?.weeklyHours ?: 2.0f) }
    var q1 by remember(initialGoal) { mutableStateOf(initialGoal?.q1Milestone ?: "") }
    var q2 by remember(initialGoal) { mutableStateOf(initialGoal?.q2Milestone ?: "") }
    var q3 by remember(initialGoal) { mutableStateOf(initialGoal?.q3Milestone ?: "") }
    var q4 by remember(initialGoal) { mutableStateOf(initialGoal?.q4Milestone ?: "") }
    var fallback by remember(initialGoal) { mutableStateOf(initialGoal?.fallbackTenMin ?: "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = if (initialGoal == null) "New 2027 Goal" else "Edit Goal",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Goal title") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GoalCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat.name,
                        onClick = { category = cat.name },
                        label = { Text(cat.label) }
                    )
                }
            }

            OutlinedTextField(
                value = measurableTarget,
                onValueChange = { measurableTarget = it },
                label = { Text("Measurable target") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = startingPoint,
                    onValueChange = { startingPoint = it },
                    label = { Text("Starting point") },
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = deadline,
                    onValueChange = { deadline = it },
                    label = { Text("Deadline") },
                    singleLine = true,
                    modifier = Modifier.weight(0.75f)
                )
            }

            Column {
                Text(
                    text = String.format(Locale.US, "Weekly commitment: %.1f hrs/week", weeklyHours),
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = weeklyHours,
                    onValueChange = { weeklyHours = (it * 2).toInt() / 2f },
                    valueRange = 0.5f..10f,
                    steps = 18
                )
            }

            OutlinedTextField(value = q1, onValueChange = { q1 = it }, label = { Text("Q1 milestone") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = q2, onValueChange = { q2 = it }, label = { Text("Q2 milestone") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = q3, onValueChange = { q3 = it }, label = { Text("Q3 milestone") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = q4, onValueChange = { q4 = it }, label = { Text("Q4 milestone") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = fallback, onValueChange = { fallback = it }, label = { Text("10-min fallback idea") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (initialGoal != null) {
                    OutlinedButton(
                        onClick = {
                            onDelete(initialGoal)
                            onDismiss()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Delete")
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                Button(
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isNotEmpty()) {
                            val artKey = when (category) {
                                GoalCategory.HEALTH.name -> "vitality"
                                GoalCategory.FINANCE.name -> "wealth"
                                else -> "growth"
                            }
                            onSave(
                                (initialGoal ?: GoalEntity(
                                    title = trimmed,
                                    category = category,
                                    measurableTarget = measurableTarget.ifBlank { "Define clear outcome" },
                                    startingPoint = startingPoint.ifBlank { "Day 1" },
                                    deadline = deadline.ifBlank { "Dec 2027" },
                                    weeklyHours = weeklyHours,
                                    priorityRank = 5,
                                    q1Milestone = q1.ifBlank { "Set up routine" },
                                    q2Milestone = q2.ifBlank { "Reach 50% mark" },
                                    q3Milestone = q3.ifBlank { "Deliver major milestone" },
                                    q4Milestone = q4.ifBlank { "Complete & reflect" },
                                    fallbackTenMin = fallback.ifBlank { "10 minutes of focused progress" },
                                    artKey = artKey
                                )).copy(
                                    title = trimmed,
                                    category = category,
                                    measurableTarget = measurableTarget.ifBlank { "Define clear outcome" },
                                    startingPoint = startingPoint.ifBlank { "Day 1" },
                                    deadline = deadline.ifBlank { "Dec 2027" },
                                    weeklyHours = weeklyHours,
                                    q1Milestone = q1.ifBlank { "Set up routine" },
                                    q2Milestone = q2.ifBlank { "Reach 50% mark" },
                                    q3Milestone = q3.ifBlank { "Deliver major milestone" },
                                    q4Milestone = q4.ifBlank { "Complete & reflect" },
                                    fallbackTenMin = fallback.ifBlank { "10 minutes of focused progress" },
                                    artKey = artKey
                                )
                            )
                            onDismiss()
                        }
                    },
                    enabled = title.trim().isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("save_goal_button")
                ) {
                    Text(if (initialGoal == null) "Add Goal" else "Save Goal")
                }
            }
        }
    }
}
