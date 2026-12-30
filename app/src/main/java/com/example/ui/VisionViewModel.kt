package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.GoalEntity
import com.example.data.model.GoalsLayoutMode
import com.example.data.model.PaletteId
import com.example.data.model.TaskEntity
import com.example.data.model.UserProfile
import com.example.data.repository.RolloverResult
import com.example.data.repository.VisionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class DashboardTab(val label: String) {
    THIS_WEEK("This Week"),
    GOALS("2027 Goals"),
    FOUR_WEEKS("First 4 Weeks")
}

data class VisionUiState(
    val isLoading: Boolean = true,
    val profile: UserProfile = UserProfile(),
    val goals: List<GoalEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val selectedWeekPlanTab: Int = 1,
    val lastRollover: RolloverResult? = null
) {
    val activeGoals: List<GoalEntity>
        get() = goals.filter { !it.isPostponed }

    val postponedGoals: List<GoalEntity>
        get() = goals.filter { it.isPostponed }

    val plannedGoalWeeklyHours: Float
        get() = activeGoals.sumOf { it.weeklyHours.toDouble() }.toFloat()

    val isGoalCapacityOver: Boolean
        get() = plannedGoalWeeklyHours > profile.weeklyBudgetHours + 0.01f

    val goalCapacityDelta: Float
        get() = plannedGoalWeeklyHours - profile.weeklyBudgetHours

    val recommendedToPostpone: List<GoalEntity>
        get() {
            if (!isGoalCapacityOver) return emptyList()
            var remaining = plannedGoalWeeklyHours
            val suggested = mutableListOf<GoalEntity>()
            val lowestFirst = activeGoals.sortedByDescending { it.priorityRank }
            for (g in lowestFirst) {
                if (remaining <= profile.weeklyBudgetHours + 0.01f) break
                suggested += g
                remaining -= g.weeklyHours
            }
            return suggested
        }

    val thisWeekTasks: List<TaskEntity>
        get() = tasks.filter { it.weekNumber == profile.activeWeek }

    val thisWeekMinutesTotal: Int
        get() = thisWeekTasks.sumOf { it.estimatedMinutes }

    val thisWeekMinutesDone: Int
        get() = thisWeekTasks.filter { it.isCompleted }.sumOf { it.estimatedMinutes }

    val thisWeekCompletedCount: Int
        get() = thisWeekTasks.count { it.isCompleted }

    val thisWeekUnfinishedCount: Int
        get() = thisWeekTasks.count { !it.isCompleted }

    fun tasksForWeek(week: Int): List<TaskEntity> = tasks.filter { it.weekNumber == week }

    fun goalById(goalId: Long?): GoalEntity? = goals.firstOrNull { it.id == goalId }

    val totalQuarterMilestonesDone: Int
        get() = activeGoals.sumOf { it.completedQuarters }

    val totalQuarterMilestonesCount: Int
        get() = activeGoals.size * 4
}

class VisionViewModel(
    private val repository: VisionRepository
) : ViewModel() {

    private val _selectedWeekPlanTab = MutableStateFlow(1)
    private val _lastRollover = MutableStateFlow<RolloverResult?>(null)
    private val _isReady = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
            _isReady.value = true
        }
    }

    val uiState: StateFlow<VisionUiState> = combine(
        _isReady,
        repository.userProfile,
        repository.goals,
        repository.tasks,
        _selectedWeekPlanTab,
        _lastRollover
    ) { values ->
        val ready = values[0] as Boolean
        val profile = values[1] as UserProfile
        @Suppress("UNCHECKED_CAST")
        val goals = values[2] as List<GoalEntity>
        @Suppress("UNCHECKED_CAST")
        val tasks = values[3] as List<TaskEntity>
        val selectedWeek = values[4] as Int
        val lastRollover = values[5] as RolloverResult?

        VisionUiState(
            isLoading = !ready,
            profile = profile,
            goals = goals,
            tasks = tasks,
            selectedWeekPlanTab = selectedWeek,
            lastRollover = lastRollover
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = VisionUiState(isLoading = true)
    )

    fun selectWeekPlanTab(week: Int) {
        _selectedWeekPlanTab.value = week.coerceIn(1, 52)
    }

    fun setActiveWeek(week: Int) {
        viewModelScope.launch {
            val clamped = week.coerceIn(1, 52)
            repository.setActiveWeek(clamped)
            _selectedWeekPlanTab.value = clamped
        }
    }

    fun toggleBusyDayMode() {
        viewModelScope.launch {
            repository.setBusyDayMode(!uiState.value.profile.busyDayMode)
        }
    }

    fun setPalette(paletteId: PaletteId) {
        viewModelScope.launch { repository.setPalette(paletteId) }
    }

    fun setLayoutMode(mode: GoalsLayoutMode) {
        viewModelScope.launch { repository.setLayoutMode(mode) }
    }

    fun updateProfile(
        userName: String,
        weeklyBudgetHours: Float,
        startingContext: String,
        derailmentTrigger: String,
        safeguardTip: String
    ) {
        viewModelScope.launch {
            repository.updateProfile(
                userName = userName,
                weeklyBudgetHours = weeklyBudgetHours,
                startingContext = startingContext,
                derailmentTrigger = derailmentTrigger,
                safeguardTip = safeguardTip
            )
        }
    }

    fun toggleTaskCompleted(task: TaskEntity) {
        viewModelScope.launch {
            repository.setTaskCompleted(task.id, !task.isCompleted)
        }
    }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.saveTask(task)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun moveTaskToWeek(task: TaskEntity, targetWeek: Int) {
        viewModelScope.launch {
            repository.moveTaskToWeek(task, targetWeek)
        }
    }

    fun moveUnfinishedToNextWeek(fromWeek: Int, onResult: (RolloverResult) -> Unit) {
        viewModelScope.launch {
            val result = repository.moveUnfinishedToNextWeek(fromWeek)
            _lastRollover.value = result
            if (result.movedCount > 0) {
                repository.setActiveWeek(result.toWeek)
                _selectedWeekPlanTab.value = result.toWeek
            }
            onResult(result)
        }
    }

    fun undoLastRollover() {
        val last = _lastRollover.value ?: return
        viewModelScope.launch {
            repository.undoRollover(last)
            repository.setActiveWeek(last.fromWeek)
            _selectedWeekPlanTab.value = last.fromWeek
            _lastRollover.value = null
        }
    }

    fun saveGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.saveGoal(goal)
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    fun toggleQuarterMilestone(goal: GoalEntity, quarter: Int) {
        viewModelScope.launch {
            repository.toggleQuarterMilestone(goal, quarter)
        }
    }

    fun toggleGoalPostponed(goal: GoalEntity) {
        viewModelScope.launch {
            repository.toggleGoalPostponed(goal)
        }
    }

    fun applySuggestedPostponements() {
        viewModelScope.launch {
            uiState.value.recommendedToPostpone.forEach { goal ->
                repository.toggleGoalPostponed(goal)
            }
        }
    }

    class Factory(private val repository: VisionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VisionViewModel(repository) as T
        }
    }
}
