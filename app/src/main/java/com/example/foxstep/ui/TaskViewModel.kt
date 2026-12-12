package com.example.foxstep.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foxstep.data.local.dao.TaskDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.foxstep.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.util.Calendar
import com.example.foxstep.data.local.entity.LogEntity
import com.example.foxstep.data.local.dao.LogDao


class TaskViewModel(
    private val taskDao: TaskDao,
    private val logDao: LogDao // <-- Добавили
) : ViewModel() {
    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val tasks: StateFlow<List<TaskEntity>> = _selectedDate
        .flatMapLatest { date ->
            val (start, end) = getDayBounds(date)
            taskDao.getTasksByDate(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val tasksOfDay: StateFlow<List<TaskEntity>> = _selectedDate
        .flatMapLatest { date ->
            val (start, end) = getDayBounds(date)
            taskDao.getTasksOfDayByDate(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectDate(dateInMillis: Long) {
        _selectedDate.value = dateInMillis
    }

    private fun getDayBounds(dateInMillis: Long): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = dateInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        return Pair(startOfDay, endOfDay)
    }

    // задача дня
    fun toggleTaskOfDay(task: TaskEntity) {
        viewModelScope.launch {
            if (!task.isTaskOfDay) {
                if (tasksOfDay.value.size < 3) {
                    taskDao.updateTask(task.copy(isTaskOfDay = true))
                } else {
                }
            } else {
                taskDao.updateTask(task.copy(isTaskOfDay = false))
            }
        }
    }

    fun getTasksForDate(date: Long): Flow<List<TaskEntity>> {
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = date
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.set(java.util.Calendar.HOUR_OF_DAY, 23)
        calendar.set(java.util.Calendar.MINUTE, 59)
        calendar.set(java.util.Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        return taskDao.getTasksByDate(startOfDay, endOfDay)
    }

    fun addTask(title: String, description: String, colorHex: String, dueDate: Long) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskDao.insertTask(
                TaskEntity(
                    title = title,
                    description = description,
                    colorHex = colorHex,
                    dueDate = dueDate
                )
            )
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            logDao.deleteLogsForTask(task.id)
            taskDao.deleteTask(task)
        }
    }
    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            taskDao.updateTask(task)
        }
    }
    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            val newStatus = !task.isCompleted
            taskDao.updateTask(task.copy(isCompleted = newStatus))

            val taskDate = task.dueDate ?: System.currentTimeMillis()
            val calendar = Calendar.getInstance().apply {
                timeInMillis = taskDate
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val taskDayStart = calendar.timeInMillis
            val existingLog = logDao.getTaskLogForDay(task.id, taskDayStart)
            if (existingLog == null) {
                logDao.insertLog(
                    LogEntity(
                        dateMillis = taskDayStart,
                        isHabit = false,
                        isCompleted = newStatus,
                        taskId = task.id
                    )
                )
            } else {
                logDao.updateLogStatus(existingLog.id, newStatus)
            }
        }
    }
}
