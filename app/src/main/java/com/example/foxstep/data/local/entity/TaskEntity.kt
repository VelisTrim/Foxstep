package com.example.foxstep.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")

data class TaskEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String = "",
    val description: String = "",
    val dueDate: Long? = null, // срок выполнения
    val isCompleted: Boolean = false,
    val colorHex: String = "#808080",
    val isTaskOfDay: Boolean = false
)