package com.example.data.repository

import com.example.data.local.SeedData
import com.example.data.local.VisionDao
import com.example.data.model.GoalEntity
import com.example.data.model.GoalsLayoutMode
import com.example.data.model.PaletteId
import com.example.data.model.TaskEntity
import com.example.data.model.UserProfile
import com.example.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow

data class RolloverResult(
    val movedCount: Int,
    val fromWeek: Int,
    val toWeek: Int,
    val movedTaskIds: List<Long>
)

class VisionRepository(
    private val dao: VisionDao,
    private val prefs: UserPreferencesRepository
) {
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()
    val tasks: Flow<List<TaskEntity>> = dao.observeAllTasks()
    val userProfile: Flow<UserProfile> = prefs.userProfileFlow

    suspend fun seedIfEmpty() {
        if (dao.countGoals() == 0) {
            val insertedGoalIds = dao.insertGoals(SeedData.defaultGoals())
            dao.insertTasks(SeedData.defaultTasks(insertedGoalIds))
        }
    }

    suspend fun saveGoal(goal: GoalEntity) {
        if (goal.id == 0L) {
            dao.insertGoal(goal)
        } else {
            dao.updateGoal(goal)
        }
    }

    suspend fun deleteGoal(goal: GoalEntity) {
        dao.deleteGoal(goal)
    }

    suspend fun toggleQuarterMilestone(goal: GoalEntity, quarter: Int) {
        val updated = when (quarter) {
            1 -> goal.copy(q1Done = !goal.q1Done)
            2 -> goal.copy(q2Done = !goal.q2Done)
            3 -> goal.copy(q3Done = !goal.q3Done)
            4 -> goal.copy(q4Done = !goal.q4Done)
            else -> goal
        }
        dao.updateGoal(updated)
    }

    suspend fun toggleGoalPostponed(goal: GoalEntity) {
        dao.updateGoal(goal.copy(isPostponed = !goal.isPostponed))
    }

    suspend fun saveTask(task: TaskEntity) {
        if (task.id == 0L) {
            dao.insertTask(task)
        } else {
            dao.updateTask(task)
        }
    }

    suspend fun deleteTask(taskId: Long) {
        dao.deleteTaskById(taskId)
    }

    suspend fun setTaskCompleted(taskId: Long, completed: Boolean) {
        dao.setTaskCompleted(taskId, completed)
    }

    suspend fun moveTaskToWeek(task: TaskEntity, targetWeek: Int) {
        dao.updateTask(
            task.copy(
                weekNumber = targetWeek.coerceAtLeast(1),
                isMovedFromPrevWeek = targetWeek != task.weekNumber
            )
        )
    }

    suspend fun moveUnfinishedToNextWeek(fromWeek: Int): RolloverResult {
        val ids = dao.getUnfinishedTaskIdsForWeek(fromWeek)
        val toWeek = (fromWeek + 1).coerceAtMost(52)
        if (ids.isNotEmpty() && toWeek > fromWeek) {
            dao.moveUnfinishedTasksToWeek(fromWeek, toWeek)
        }
        return RolloverResult(
            movedCount = ids.size,
            fromWeek = fromWeek,
            toWeek = toWeek,
            movedTaskIds = ids
        )
    }

    suspend fun undoRollover(result: RolloverResult) {
        if (result.movedTaskIds.isNotEmpty()) {
            dao.restoreTasksToWeek(result.movedTaskIds, result.fromWeek)
        }
    }

    suspend fun setPalette(paletteId: PaletteId) = prefs.setPalette(paletteId)
    suspend fun setLayoutMode(layoutMode: GoalsLayoutMode) = prefs.setLayoutMode(layoutMode)
    suspend fun setBusyDayMode(enabled: Boolean) = prefs.setBusyDayMode(enabled)
    suspend fun setActiveWeek(week: Int) = prefs.setActiveWeek(week)

    suspend fun updateProfile(
        userName: String,
        weeklyBudgetHours: Float,
        startingContext: String,
        derailmentTrigger: String,
        safeguardTip: String
    ) = prefs.updateProfile(userName, weeklyBudgetHours, startingContext, derailmentTrigger, safeguardTip)
}
