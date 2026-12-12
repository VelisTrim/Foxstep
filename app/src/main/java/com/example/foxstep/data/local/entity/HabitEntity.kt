package com.example.foxstep.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")

data class HabitEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String = "",
    val isCompleted: Boolean = false,
    val colorHex: String = "#808080",
    // "daily" - каждый день, "weekly" - по дням недели, "monthly" - по числам месяца
    val frequencyType: String = "daily",
    // Для "weekly": строка с номерами дней, например "1,3,5" (Пн, Ср, Пт). 1 = Пн, 7 = Вс.
    val frequencyDays: String = "",
    // Для "monthly": строка с числами, например "1,15,30"
    val frequencyDates: String = ""
)