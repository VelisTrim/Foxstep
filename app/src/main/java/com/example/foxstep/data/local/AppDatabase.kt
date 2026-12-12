package com.example.foxstep.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.foxstep.data.local.dao.HabitDao
import com.example.foxstep.data.local.dao.TaskDao
import com.example.foxstep.data.local.entity.HabitEntity
import com.example.foxstep.data.local.entity.TaskEntity
import com.example.foxstep.data.local.dao.LogDao
import com.example.foxstep.data.local.entity.LogEntity

@Database(
    entities = [HabitEntity::class, TaskEntity::class, LogEntity::class],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun taskDao(): TaskDao
    abstract fun logDao(): LogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "foxstep_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}