package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PaletteId(val displayName: String, val subtitle: String) {
    TERRACOTTA("Terracotta Horizon", "Warm parchment & clay"),
    NORDIC_SAGE("Nordic Sage", "Alabaster & forest"),
    MIDNIGHT_INK("Midnight Ink", "Obsidian & amber gold"),
    OCEAN_LINEN("Ocean Linen", "Sand & adriatic blue")
}

enum class GoalsLayoutMode(val label: String) {
    CARDS("Cards"),
    PLANNER("Planner")
}

enum class GoalCategory(val label: String) {
    CAREER("Career"),
    HEALTH("Health"),
    FINANCE("Finance"),
    CREATIVE("Creative")
}

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val measurableTarget: String,
    val startingPoint: String,
    val deadline: String,
    val weeklyHours: Float,
    val priorityRank: Int,
    val isPostponed: Boolean = false,
    val q1Milestone: String,
    val q1Done: Boolean = false,
    val q2Milestone: String,
    val q2Done: Boolean = false,
    val q3Milestone: String,
    val q3Done: Boolean = false,
    val q4Milestone: String,
    val q4Done: Boolean = false,
    val fallbackTenMin: String,
    val artKey: String = "growth"
) {
    val completedQuarters: Int
        get() = listOf(q1Done, q2Done, q3Done, q4Done).count { it }

    val progressFraction: Float
        get() = completedQuarters / 4f
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long? = null,
    val title: String,
    val weekNumber: Int = 1,
    val suggestedDay: String = "Mon",
    val estimatedMinutes: Int = 30,
    val tenMinFallback: String = "",
    val isCompleted: Boolean = false,
    val isMovedFromPrevWeek: Boolean = false,
    val notes: String = "",
    val sortOrder: Int = 0
)

data class UserProfile(
    val userName: String = "My 2027 Vision",
    val weeklyBudgetHours: Float = 8.0f,
    val activeWeek: Int = 1,
    val paletteId: PaletteId = PaletteId.TERRACOTTA,
    val layoutMode: GoalsLayoutMode = GoalsLayoutMode.CARDS,
    val busyDayMode: Boolean = false,
    val startingContext: String = "Full-time work, rebuilding steady weekly routines before Q1 begins.",
    val derailmentTrigger: String = "Overcommitting on Monday, then skipping the whole week after one busy day.",
    val safeguardTip: String = "Never miss twice — on packed days, switch to the 10-minute fallback and keep the streak alive."
)
