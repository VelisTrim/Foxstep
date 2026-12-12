package com.example.foxstep.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completion_logs")
data class LogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dateMillis: Long,
    val isHabit: Boolean, // true = привычка, false = задача
    val isCompleted: Boolean,
    val habitId: Long? = null,
    val taskId: Long? = null
)