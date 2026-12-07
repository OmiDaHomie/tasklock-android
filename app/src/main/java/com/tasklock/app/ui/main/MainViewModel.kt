package com.tasklock.app.ui.main

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tasklock.app.TaskLockApplication
import com.tasklock.app.data.local.entity.TaskEntity
import com.tasklock.app.data.repository.StrictActionResult
import com.tasklock.app.system.PermissionHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val incompleteCount: Int = 0,
    val blockedAppCount: Int = 0,
    val strictModeEnabled: Boolean = false,
    val permissionStatus: PermissionHelper.PermissionStatus = PermissionHelper.PermissionStatus(
        usageAccessGranted = false,
        overlayGranted = false,
        accessibilityGranted = false
    )
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as TaskLockApplication).repository

    private val _permissionStatus = MutableStateFlow(
        PermissionHelper.getPermissionStatus(application)
    )

    private val _events = MutableSharedFlow<String>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<MainUiState> = combine(
        repository.observeTodayTasks(),
        repository.observeTodayIncompleteCount(),
        repository.observeBlockedPackageNames(),
        repository.strictModeEnabled,
        _permissionStatus
    ) { tasks, incompleteCount, blockedPackages, strictMode, permissions ->
        MainUiState(
            tasks = tasks,
            incompleteCount = incompleteCount,
            blockedAppCount = blockedPackages.size,
            strictModeEnabled = strictMode,
            permissionStatus = permissions
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MainUiState(permissionStatus = _permissionStatus.value)
    )

    fun refreshPermissionsAndDate() {
        repository.refreshCurrentDate()
        _permissionStatus.value = PermissionHelper.getPermissionStatus(getApplication())
    }

    fun addTask(title: String, description: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.addTask(title, description)
        }
    }

    fun updateTask(task: TaskEntity, newTitle: String, newDescription: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch {
            repository.updateTask(task, newTitle, newDescription)
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            when (val result = repository.deleteTask(task)) {
                is StrictActionResult.Success -> Unit
                is StrictActionResult.BlockedByStrictMode -> {
                    _events.emit(result.reason)
                }
            }
        }
    }

    fun setStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            when (val result = repository.setStrictMode(enabled)) {
                is StrictActionResult.Success -> Unit
                is StrictActionResult.BlockedByStrictMode -> {
                    _events.emit(result.reason)
                }
            }
        }
    }
}
