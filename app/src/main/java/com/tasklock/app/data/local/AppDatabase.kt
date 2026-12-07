package com.tasklock.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tasklock.app.data.local.dao.BlockedAppDao
import com.tasklock.app.data.local.dao.TaskDao
import com.tasklock.app.data.local.entity.BlockedAppEntity
import com.tasklock.app.data.local.entity.TaskEntity

@Database(
    entities = [
        TaskEntity::class,
        BlockedAppEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao
    abstract fun blockedAppDao(): BlockedAppDao

    companion object {
        private const val DATABASE_NAME = "tasklock.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                ).build().also { INSTANCE = it }
            }
        }
    }
}
