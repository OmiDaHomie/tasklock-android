package com.tasklock.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * Represents a daily scheduled task persisted in Room.
 *
 * @property id Auto-generated primary key.
 * @property title Short, actionable task title.
 * @property description Optional extra notes for the task.
 * @property isCompleted Whether the user has marked this task done.
 * @property scheduledDate ISO-8601 local date string (e.g. "2026-11-20") scoping the task to a day.
 * @property isArchived True once archived by the midnight WorkManager job.
 * @property createdAt Epoch millis when the task was created.
 * @property completedAt Epoch millis when the task was completed, or null if incomplete.
 */
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val scheduledDate: String = LocalDate.now().toString(),
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val completedAt: Long? = null
)
