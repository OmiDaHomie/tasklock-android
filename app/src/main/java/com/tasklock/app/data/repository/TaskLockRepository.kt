package com.tasklock.app.data.repository

import com.tasklock.app.data.local.dao.BlockedAppDao
import com.tasklock.app.data.local.dao.TaskDao
import com.tasklock.app.data.local.entity.BlockedAppEntity
import com.tasklock.app.data.local.entity.TaskEntity
import com.tasklock.app.data.preferences.UserPreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.LocalDate

/**
 * Result of an action that may be restricted by Strict Mode.
 */
sealed interface StrictActionResult {
    data object Success : StrictActionResult
    data class BlockedByStrictMode(val reason: String) : StrictActionResult
}

/**
 * Single source of truth for daily tasks, blocked apps, and Strict Mode rules.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class TaskLockRepository(
    private val taskDao: TaskDao,
    private val blockedAppDao: BlockedAppDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    private val _currentDate = MutableStateFlow(todayString())

    val strictModeEnabled: StateFlow<Boolean> = preferencesRepository.strictModeEnabled

    fun refreshCurrentDate() {
        val today = todayString()
        if (_currentDate.value != today) {
            _currentDate.value = today
        }
    }

    fun observeTodayTasks(): Flow<List<TaskEntity>> =
        _currentDate.flatMapLatest { date ->
            taskDao.observeTodayTasks(date)
        }

    fun observeTodayIncompleteTasks(): Flow<List<TaskEntity>> =
        _currentDate.flatMapLatest { date ->
            taskDao.observeTodayIncompleteTasks(date)
        }

    fun observeTodayIncompleteCount(): Flow<Int> =
        _currentDate.flatMapLatest { date ->
            taskDao.observeTodayIncompleteCount(date)
        }

    fun observeBlockedApps(): Flow<List<BlockedAppEntity>> =
        blockedAppDao.observeBlockedApps()

    fun observeBlockedPackageNames(): Flow<Set<String>> =
        blockedAppDao.observeBlockedPackageNames().map { it.toSet() }

    suspend fun getTodayIncompleteCount(): Int =
        taskDao.getTodayIncompleteCount(todayString())

    suspend fun getBlockedPackageNames(): Set<String> =
        blockedAppDao.getBlockedPackageNames().toSet()

    suspend fun addTask(title: String, description: String = ""): Long {
        refreshCurrentDate()
        val task = TaskEntity(
            title = title.trim(),
            description = description.trim(),
            scheduledDate = _currentDate.value
        )
        return taskDao.insertTask(task)
    }

    suspend fun updateTask(task: TaskEntity, newTitle: String, newDescription: String) {
        taskDao.updateTask(
            task.copy(
                title = newTitle.trim(),
                description = newDescription.trim()
            )
        )
    }

    suspend fun toggleTaskCompletion(task: TaskEntity) {
        val nowCompleted = !task.isCompleted
        taskDao.updateTask(
            task.copy(
                isCompleted = nowCompleted,
                completedAt = if (nowCompleted) System.currentTimeMillis() else null
            )
        )
    }

    suspend fun deleteTask(task: TaskEntity): StrictActionResult {
        val isStrict = strictModeEnabled.value
        if (isStrict && !task.isCompleted) {
            return StrictActionResult.BlockedByStrictMode(
                "Strict Mode is active: complete this task before deleting it."
            )
        }
        taskDao.deleteTaskById(task.id)
        return StrictActionResult.Success
    }

    suspend fun setStrictMode(enabled: Boolean): StrictActionResult {
        if (!enabled && getTodayIncompleteCount() > 0) {
            return StrictActionResult.BlockedByStrictMode(
                "Strict Mode cannot be turned off while tasks remain incomplete."
            )
        }
        preferencesRepository.setStrictModeEnabled(enabled)
        return StrictActionResult.Success
    }

    suspend fun setAppBlocked(
        packageName: String,
        appName: String,
        shouldBlock: Boolean
    ): StrictActionResult {
        if (!shouldBlock && strictModeEnabled.value && getTodayIncompleteCount() > 0) {
            return StrictActionResult.BlockedByStrictMode(
                "Strict Mode is active: finish today's tasks before unblocking apps."
            )
        }

        if (shouldBlock) {
            blockedAppDao.insertBlockedApp(
                BlockedAppEntity(
                    packageName = packageName,
                    appName = appName
                )
            )
        } else {
            blockedAppDao.deleteBlockedApp(packageName)
        }
        return StrictActionResult.Success
    }

    /**
     * Archives completed tasks and stale previous-day tasks at midnight.
     */
    suspend fun performMidnightMaintenance() {
        val today = todayString()
        taskDao.archiveCompletedTasks(today)
        taskDao.archivePreviousDaysTasks(today)
        _currentDate.value = today
    }

    companion object {
        fun todayString(): String = LocalDate.now().toString()
    }
}
