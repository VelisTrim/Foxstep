package com.example.foxstep.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foxstep.data.local.dao.HabitDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.foxstep.data.local.entity.HabitEntity
import java.util.Calendar
import com.example.foxstep.data.local.entity.LogEntity
import com.example.foxstep.data.local.dao.LogDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine


class HabitViewModel(private val habitDao: HabitDao, private val logDao: LogDao) : ViewModel() {

    private val _selectedDate = MutableStateFlow(System.currentTimeMillis())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()
    data class HabitWithStatus(
        val habit: HabitEntity,
        val isCompleted: Boolean
    )

    val habits: StateFlow<List<HabitWithStatus>> = combine(
        habitDao.getAllHabits(),
        _selectedDate,
        logDao.getLogsForPeriod(0, Long.MAX_VALUE)
    ) { allHabits, date, allLogs ->
        val calendar = Calendar.getInstance().apply {
            timeInMillis = date
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        val dayStart = calendar.timeInMillis
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

        allHabits
            .filter { habit ->
                when (habit.frequencyType) {
                    "daily" -> true
                    "weekly" -> habit.frequencyDays.split(",").map { it.trim() }.contains(dayOfWeek.toString())
                    "monthly" -> habit.frequencyDates.split(",").map { it.trim() }.contains(dayOfMonth.toString())
                    else -> true
                }
            }
            .map { habit ->
                val log = allLogs.find {
                    it.habitId == habit.id && isSameDay(it.dateMillis, dayStart)
                }
                HabitWithStatus(habit = habit, isCompleted = log?.isCompleted ?: false)
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectDate(dateInMillis: Long) {
        _selectedDate.value = dateInMillis
    }
    fun addHabit(habit: HabitEntity) {
        viewModelScope.launch { habitDao.insertHabit(habit) }
    }
    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch { habitDao.updateHabit(habit) }
    }
    fun toggleHabitCompletion(habit: HabitEntity) {
        viewModelScope.launch {
            val selectedDateMillis = _selectedDate.value
            val calendar = Calendar.getInstance().apply {
                timeInMillis = selectedDateMillis
                set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }
            val dayStart = calendar.timeInMillis

            val existingLog = logDao.getHabitLogForDay(habit.id, dayStart)
            val newStatus = existingLog?.let { !it.isCompleted } ?: true

            if (existingLog == null) {
                logDao.insertLog(
                    LogEntity(
                        dateMillis = dayStart,
                        isHabit = true,
                        isCompleted = newStatus,
                        habitId = habit.id
                    )
                )
            } else {
                logDao.updateLogStatus(existingLog.id, newStatus)
            }
        }
    }
    fun deleteHabit(habit: HabitEntity) {
        viewModelScope.launch {
            logDao.deleteLogsForHabit(habit.id)
            habitDao.deleteHabit(habit)
        }
    }
}
data class HabitWithStatus(
    val habit: HabitEntity,
    val isCompleted: Boolean
)

fun isSameDay(time1: Long, time2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}