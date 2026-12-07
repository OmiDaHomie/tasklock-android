package com.tasklock.app.ui.overlay

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tasklock.app.TaskLockApplication
import com.tasklock.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class BlockedOverlayViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as TaskLockApplication).repository

    val incompleteTasks: StateFlow<List<TaskEntity>> = repository
        .observeTodayIncompleteTasks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )
}
