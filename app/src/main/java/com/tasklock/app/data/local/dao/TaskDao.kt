package com.tasklock.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tasklock.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query(
        """
        SELECT * FROM tasks 
        WHERE scheduledDate = :today AND isArchived = 0 
        ORDER BY isCompleted ASC, createdAt ASC
        """
    )
    fun observeTodayTasks(today: String): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks 
        WHERE scheduledDate = :today AND isArchived = 0 AND isCompleted = 0 
        ORDER BY createdAt ASC
        """
    )
    fun observeTodayIncompleteTasks(today: String): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT COUNT(*) FROM tasks 
        WHERE scheduledDate = :today AND isArchived = 0 AND isCompleted = 0
        """
    )
    fun observeTodayIncompleteCount(today: String): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) FROM tasks 
        WHERE scheduledDate = :today AND isArchived = 0 AND isCompleted = 0
        """
    )
    suspend fun getTodayIncompleteCount(today: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTaskById(taskId: Long)

    @Query(
        """
        UPDATE tasks 
        SET isArchived = 1 
        WHERE isCompleted = 1 AND isArchived = 0 AND scheduledDate <= :today
        """
    )
    suspend fun archiveCompletedTasks(today: String): Int

    @Query(
        """
        UPDATE tasks 
        SET isArchived = 1 
        WHERE scheduledDate < :today AND isArchived = 0
        """
    )
    suspend fun archivePreviousDaysTasks(today: String): Int
}
