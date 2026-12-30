package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.GoalEntity
import com.example.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VisionDao {

    @Query("SELECT * FROM goals ORDER BY isPostponed ASC, priorityRank ASC, id ASC")
    fun observeGoals(): Flow<List<GoalEntity>>

    @Query("SELECT * FROM goals ORDER BY isPostponed ASC, priorityRank ASC, id ASC")
    suspend fun getAllGoalsOnce(): List<GoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoals(goals: List<GoalEntity>): List<Long>

    @Update
    suspend fun updateGoal(goal: GoalEntity)

    @Delete
    suspend fun deleteGoal(goal: GoalEntity)

    @Query("SELECT COUNT(*) FROM goals")
    suspend fun countGoals(): Int

    @Query("SELECT * FROM tasks ORDER BY weekNumber ASC, isCompleted ASC, sortOrder ASC, id ASC")
    fun observeAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY weekNumber ASC, isCompleted ASC, sortOrder ASC, id ASC")
    suspend fun getAllTasksOnce(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :taskId")
    suspend fun setTaskCompleted(taskId: Long, completed: Boolean)

    @Query("UPDATE tasks SET weekNumber = :toWeek, isMovedFromPrevWeek = 1 WHERE weekNumber = :fromWeek AND isCompleted = 0")
    suspend fun moveUnfinishedTasksToWeek(fromWeek: Int, toWeek: Int): Int

    @Query("SELECT id FROM tasks WHERE weekNumber = :fromWeek AND isCompleted = 0")
    suspend fun getUnfinishedTaskIdsForWeek(fromWeek: Int): List<Long>

    @Query("UPDATE tasks SET weekNumber = :weekNumber, isMovedFromPrevWeek = 0 WHERE id IN (:taskIds)")
    suspend fun restoreTasksToWeek(taskIds: List<Long>, weekNumber: Int)
}
