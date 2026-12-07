package com.tasklock.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Represents an installed application selected by the user to be blocked
 * while today's uncompleted task count is greater than zero.
 */
@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val addedAt: Long = System.currentTimeMillis()
)
