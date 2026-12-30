package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.GoalEntity
import com.example.data.model.GoalsLayoutMode
import com.example.data.model.PaletteId
import com.example.data.model.UserProfile
import com.example.ui.VisionUiState
import com.example.ui.theme.LocalVisionPalette
import com.example.ui.theme.paletteSpecFor
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriorityBalanceSheet(
    state: VisionUiState,
    onTogglePostponed: (GoalEntity) -> Unit,
    onApplyRecommended: () -> Unit,
    onUpdateBudget: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val palette = LocalVisionPalette.current
    var budget by remember(state.profile.weeklyBudgetHours) {
        mutableFloatStateOf(state.profile.weeklyBudgetHours)
    }
    val recommendedIds = state.recommendedToPostpone.map { it.id }.toSet()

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
                text = "Balance Your Weekly Capacity",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = String.format(
                    Locale.US,
                    "Active goals need %.1f hrs/week against your %.1f hrs/week budget.",
                    state.plannedGoalWeeklyHours,
                    state.profile.weeklyBudgetHours
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = String.format(Locale.US, "Available weekly hours: %.1f hrs", budget),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Slider(
                        value = budget,
                        onValueChange = { budget = (it * 2).toInt() / 2f },
                        onValueChangeFinished = { onUpdateBudget(budget) },
                        valueRange = 2f..25f,
                        steps = 45
                    )
                }
            }

            if (state.recommendedToPostpone.isNotEmpty()) {
                Surface(
                    color = palette.warningBg,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "Suggested postponement to fit your schedule:",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.warningInk
                        )
                        state.recommendedToPostpone.forEach { g ->
                            Text(
                                text = String.format(Locale.US, "• %s (%.1f h/wk, Priority #%d)", g.title, g.weeklyHours, g.priorityRank),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.warningInk
                            )
                        }
                        Button(
                            onClick = {
                                onApplyRecommended()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("apply_postpone_button")
                        ) {
                            Text("Postpone recommended & protect focus")
                        }
                    }
                }
            }

            Text("Toggle active goals", style = MaterialTheme.typography.titleSmall)
            state.goals.forEach { goal ->
                val isRec = goal.id in recommendedIds
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = if (isRec) BorderStroke(1.dp, palette.warningInk.copy(alpha = 0.5f)) else null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Priority #%d · %.1f hrs/wk%s",
                                    goal.priorityRank,
                                    goal.weeklyHours,
                                    if (isRec) " · Suggest postpone" else ""
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isRec) palette.warningInk else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = !goal.isPostponed,
                            onCheckedChange = { onTogglePostponed(goal) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndExportSheet(
    profile: UserProfile,
    onSelectPalette: (PaletteId) -> Unit,
    onSelectLayout: (GoalsLayoutMode) -> Unit,
    onSaveProfile: (String, Float, String, String, String) -> Unit,
    onDownloadHtml: () -> Unit,
    onShareHtml: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var userName by remember(profile.userName) { mutableStateOf(profile.userName) }
    var budget by remember(profile.weeklyBudgetHours) { mutableFloatStateOf(profile.weeklyBudgetHours) }
    var starting by remember(profile.startingContext) { mutableStateOf(profile.startingContext) }
    var trigger by remember(profile.derailmentTrigger) { mutableStateOf(profile.derailmentTrigger) }
    var tip by remember(profile.safeguardTip) { mutableStateOf(profile.safeguardTip) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp)
                .navigationBarsPadding()
        ) {
            Text("Style & Export", style = MaterialTheme.typography.headlineSmall)

            // Prominent Single-File HTML Export Card
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Standalone HTML Dashboard",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Export one self-contained, mobile-friendly HTML file that saves your checkmarks locally in any browser.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = {
                                onDownloadHtml()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("download_html_button")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Download")
                        }
                        OutlinedButton(
                            onClick = {
                                onShareHtml()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("share_html_button")
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }
                    }
                }
            }

            // Colour Palette Picker
            Text("Colour Palette", style = MaterialTheme.typography.titleSmall)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PaletteId.entries.chunked(2).forEach { rowItems ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowItems.forEach { id ->
                            val spec = paletteSpecFor(id)
                            val selected = profile.paletteId == id
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = spec.swatchBg,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectPalette(id) }
                                    .testTag("palette_${id.name.lowercase(Locale.US)}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Box(Modifier.size(16.dp).clip(CircleShape).background(spec.swatchPrimary))
                                            Box(Modifier.size(16.dp).clip(CircleShape).background(spec.swatchSecondary))
                                        }
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected palette",
                                                tint = spec.swatchPrimary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = id.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = spec.colorScheme.onBackground
                                    )
                                    Text(
                                        text = id.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = spec.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Default Goals Layout
            Text("Goals Layout", style = MaterialTheme.typography.titleSmall)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                GoalsLayoutMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = profile.layoutMode == mode,
                        onClick = { onSelectLayout(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index, GoalsLayoutMode.entries.size),
                        label = { Text(if (mode == GoalsLayoutMode.CARDS) "Visual Cards" else "Planner View") }
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Personal Setup
            Text("Personal Rhythm & Safeguards", style = MaterialTheme.typography.titleSmall)
            OutlinedTextField(
                value = userName,
                onValueChange = { userName = it },
                label = { Text("Dashboard title") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Column {
                Text(
                    text = String.format(Locale.US, "Weekly hours available: %.1f hrs/week", budget),
                    style = MaterialTheme.typography.labelLarge
                )
                Slider(
                    value = budget,
                    onValueChange = { budget = (it * 2).toInt() / 2f },
                    valueRange = 2f..25f,
                    steps = 45
                )
            }
            OutlinedTextField(
                value = starting,
                onValueChange = { starting = it },
                label = { Text("Where I'm starting") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = trigger,
                onValueChange = { trigger = it },
                label = { Text("What usually throws me off") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tip,
                onValueChange = { tip = it },
                label = { Text("10-minute reset rule") },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    onSaveProfile(userName, budget, starting, trigger, tip)
                    onDismiss()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_profile_button")
            ) {
                Text("Save Settings")
            }
        }
    }
}
