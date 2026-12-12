package com.example.foxstep.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.foxstep.data.local.dao.HabitDao
import com.example.foxstep.data.local.dao.TaskDao
import com.example.foxstep.data.local.dao.LogDao

class ProgressViewModelFactory(
    private val habitDao: HabitDao,
    private val taskDao: TaskDao,
    private val logDao: LogDao
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProgressViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProgressViewModel(habitDao, taskDao, logDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}