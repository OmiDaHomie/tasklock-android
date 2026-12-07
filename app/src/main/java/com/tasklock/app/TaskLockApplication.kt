package com.tasklock.app

import android.app.Application
import com.tasklock.app.data.local.AppDatabase
import com.tasklock.app.data.preferences.UserPreferencesRepository
import com.tasklock.app.data.repository.TaskLockRepository
import com.tasklock.app.worker.MidnightTaskResetWorker

class TaskLockApplication : Application() {

    lateinit var repository: TaskLockRepository
        private set

    override fun onCreate() {
        super.onCreate()

        val database = AppDatabase.getInstance(this)
        val preferences = UserPreferencesRepository(this)
        repository = TaskLockRepository(
            taskDao = database.taskDao(),
            blockedAppDao = database.blockedAppDao(),
            preferencesRepository = preferences
        )

        MidnightTaskResetWorker.scheduleMidnightReset(this)
    }
}
