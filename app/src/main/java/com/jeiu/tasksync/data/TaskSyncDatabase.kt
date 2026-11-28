package com.jeiu.tasksync.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Subject::class, Assignment::class],
    version = 1,
    exportSchema = false
)
abstract class TaskSyncDatabase : RoomDatabase() {

    abstract fun subjectDao(): SubjectDao
    abstract fun assignmentDao(): AssignmentDao

    companion object {
        @Volatile
        private var INSTANCE: TaskSyncDatabase? = null

        fun getInstance(context: Context): TaskSyncDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TaskSyncDatabase::class.java,
                    "task_sync_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}