package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.GoalCategory
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity
import com.example.ui.theme.LocalVisionPalette
import java.util.Locale

fun categoryColor(category: String, fallback: Color): Color = fallback

@Composable
fun rememberCategoryColor(category: String): Color {
    val p = LocalVisionPalette.current
    return when (category.uppercase(Locale.US)) {
        GoalCategory.CAREER.name -> p.categoryCareer
        GoalCategory.HEALTH.name -> p.categoryHealth
        GoalCategory.FINANCE.name -> p.categoryFinance
        GoalCategory.CREATIVE.name -> p.categoryCreative
        else -> MaterialTheme.colorScheme.primary
    }
}

@Composable
fun GoalArtwork(
    artKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val resId = when (artKey) {
        "vitality" -> R.drawable.img_goal_vitality_1798650774446
        "wealth" -> R.drawable.img_goal_wealth_1798650774960
        else -> R.drawable.img_goal_growth_1798650773983
    }
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 7f)
    )
}

@Composable
fun HeroHorizonBannerImage(
    modifier: Modifier = Modifier
) {
    val resId = R.drawable.img_hero_horizon_1798650773278
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = "Warm 2027 sunrise horizon illustration",
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun CategoryPill(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        modifier = modifier
    ) {
        Text(
            text = label.uppercase(Locale.US),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CapacityCheckBanner(
    plannedHours: Float,
    budgetHours: Float,
    onReviewPriorities: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVisionPalette.current
    val overBy = plannedHours - budgetHours
    val isOver = overBy > 0.05f
    val ratio = (plannedHours / budgetHours.coerceAtLeast(1f)).coerceIn(0f, 1f)
    val animatedRatio by animateFloatAsState(
        targetValue = ratio,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "capacity_ratio"
    )

    val containerColor = if (isOver) palette.warningBg else palette.successBg
    val inkColor = if (isOver) palette.warningInk else palette.successInk

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, inkColor.copy(alpha = 0.18f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isOver) Icons.Rounded.WarningAmber else Icons.Rounded.Check,
                    contentDescription = null,
                    tint = inkColor,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isOver) {
                            String.format(Locale.US, "Over budget by %.1f hrs/week", overBy)
                        } else {
                            String.format(Locale.US, "Fits your schedule (%.1f hrs spare)", -overBy)
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = inkColor
                    )
                    Text(
                        text = String.format(
                            Locale.US,
                            "%.1f of %.1f available hrs/week allocated",
                            plannedHours,
                            budgetHours
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = inkColor.copy(alpha = 0.85f)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { animatedRatio },
                color = inkColor,
                trackColor = inkColor.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            if (isOver) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onReviewPriorities,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = inkColor,
                        contentColor = containerColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("review_priorities_button")
                ) {
                    Text("Prioritise or postpone", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TaskCard(
    task: TaskEntity,
    goal: GoalEntity?,
    busyDayMode: Boolean,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalVisionPalette.current
    val accent = rememberCategoryColor(goal?.category ?: "CAREER")
    val checkBg by animateColorAsState(
        targetValue = if (task.isCompleted) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "check_bg"
    )
    val checkBorder by animateColorAsState(
        targetValue = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        label = "check_border"
    )
    val checkScale by animateFloatAsState(
        targetValue = if (task.isCompleted) 1.0f else 0.96f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "check_scale"
    )
    val cardAlpha by animateFloatAsState(
        targetValue = if (task.isCompleted) 0.72f else 1f,
        label = "task_alpha"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (task.isCompleted) {
                MaterialTheme.colorScheme.outlineVariant
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
            }
        ),
        modifier = modifier
            .fillMaxWidth()
            .alpha(cardAlpha)
            .clickable(onClick = onEdit)
            .testTag("task_card_${task.id}")
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 4.dp, top = 8.dp, bottom = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onToggleDone)
                    .semantics {
                        contentDescription = if (task.isCompleted) {
                            "Mark ${task.title} as not done"
                        } else {
                            "Mark ${task.title} as done"
                        }
                    }
                    .testTag("task_check_${task.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .scale(checkScale)
                        .size(24.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(checkBg)
                        .border(2.dp, checkBorder, RoundedCornerShape(8.dp))
                ) {
                    if (task.isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 10.dp, end = 4.dp)
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = if (task.isCompleted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )

                AnimatedVisibility(visible = busyDayMode && task.tenMinFallback.isNotBlank()) {
                    Surface(
                        color = palette.warningBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = palette.warningInk,
                                modifier = Modifier
                                    .size(15.dp)
                                    .padding(top = 1.dp)
                            )
                            Text(
                                text = "10-min fallback: ${task.tenMinFallback}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.warningInk
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (goal != null) {
                        CategoryPill(
                            label = goal.category,
                            accent = accent
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${task.suggestedDay} · ${if (busyDayMode) 10 else task.estimatedMinutes}m",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (task.isMovedFromPrevWeek) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = "MOVED",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("task_edit_${task.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "Edit task ${task.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
