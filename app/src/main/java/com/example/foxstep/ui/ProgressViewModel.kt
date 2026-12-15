package com.example.foxstep.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foxstep.data.local.dao.HabitDao
import com.example.foxstep.data.local.dao.LogDao
import com.example.foxstep.data.local.dao.TaskDao
import com.example.foxstep.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.*
import java.util.Calendar

data class DayBarData(
    val date: Long,
    val totalTasks: Int,
    val completedTasks: Int,
    val totalHabits: Int,
    val completedHabits: Int
)

class ProgressViewModel(
    habitDao: HabitDao,
    taskDao: TaskDao,
    logDao: LogDao
) : ViewModel() {

    private val allHabits = habitDao.getAllHabits()

    // прогресс за сегодня
    val habitsToday: StateFlow<List<HabitWithStatus>> = combine(
        allHabits,
        logDao.getLogsForPeriod(getDayBounds(System.currentTimeMillis()).first, getDayBounds(System.currentTimeMillis()).second)
    ) { habits, todayLogs ->
        val todayStart = getDayBounds(System.currentTimeMillis()).first
        val dayOfWeek = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val dayOfMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)

        habits
            .filter { habit ->
                when (habit.frequencyType) {
                    "daily" -> true
                    "weekly" -> habit.frequencyDays.split(",").map { it.trim() }.contains(dayOfWeek.toString())
                    "monthly" -> habit.frequencyDates.split(",").map { it.trim() }.contains(dayOfMonth.toString())
                    else -> true
                }
            }
            .map { habit ->
                val log = todayLogs.find { it.habitId == habit.id && it.isHabit }
                HabitWithStatus(
                    habit = habit,
                    isCompleted = log?.isCompleted ?: false
                )
            }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasksToday: StateFlow<List<TaskEntity>> = run {
        val (start, end) = getDayBounds(System.currentTimeMillis())
        taskDao.getAllTasksByDate(start, end)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    // статистика за 7 дней
    val last7DaysData: StateFlow<List<DayBarData>> = run {
        val (startDate, endDate) = getPeriodBounds(7)

        combine(
            logDao.getLogsForPeriod(startDate, endDate),
            taskDao.getAllTasksForPeriod(startDate, endDate),
            allHabits
        ) { logs, tasks, habits ->

            val result = mutableListOf<DayBarData>()
            val existingTaskIds = tasks.map { it.id }.toSet()
            val validLogs = logs.filter { log ->
                if (log.isHabit) {
                    true
                } else {
                    log.taskId != null && existingTaskIds.contains(log.taskId)
                }
            }

            val logDays = validLogs.map {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = it.dateMillis
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                Triple(cal.timeInMillis, it.isHabit, it.isCompleted)
            }
            for (i in 0..6) {
                val dayCal = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -6 + i)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                val dayStart = dayCal.timeInMillis
                // все задачи
                val dayTasks = tasks.filter {
                    it.dueDate != null && isSameDay(it.dueDate, dayStart)
                }
                val totalTasksCount = dayTasks.size
                // выполненные задачи на этот день
                val completedTasksCount = logDays.count { (day, isHabit, isCompleted) ->
                    !isHabit && isCompleted && day == dayStart
                }
                val completedHabitsCount = logDays.count { (day, isHabit, isCompleted) ->
                    isHabit && isCompleted && day == dayStart
                }

                val habitsForDay = habits.filter { habit ->
                    when (habit.frequencyType) {
                        "daily" -> true
                        "weekly" -> habit.frequencyDays.split(",").map { it.trim() }.contains(dayCal.get(Calendar.DAY_OF_WEEK).toString())
                        "monthly" -> habit.frequencyDates.split(",").map { it.trim() }.contains(dayCal.get(Calendar.DAY_OF_MONTH).toString())
                        else -> true
                    }
                }.size

                result.add(
                    DayBarData(
                        date = dayStart,
                        totalTasks = totalTasksCount,
                        completedTasks = completedTasksCount,
                        totalHabits = habitsForDay,
                        completedHabits = completedHabitsCount
                    )
                )
            }
            result
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }
    // для графика за месяц
    val last30DaysProductivity: StateFlow<List<Pair<Float, Float>>> = run {
        val (startDate, endDate) = getPeriodBounds(30)

        combine(
            logDao.getLogsForPeriod(startDate, endDate),
            taskDao.getAllTasksForPeriod(startDate, endDate),
            allHabits
        ) { logs, tasks, habits ->
            val result = mutableListOf<Pair<Float, Float>>()


            val existingTaskIds = tasks.map { it.id }.toSet()
            val existingHabitIds = habits.map { it.id }.toSet()
            val validLogs = logs.filter { log ->
                if (log.isHabit) {
                    log.habitId != null && existingHabitIds.contains(log.habitId)
                } else {
                    log.taskId != null && existingTaskIds.contains(log.taskId)
                }
            }

            for (i in 0..29) {
                val dayCal = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, -29 + i)
                    set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                }
                val dayStart = dayCal.timeInMillis
                val dayOfWeek = dayCal.get(Calendar.DAY_OF_WEEK)
                val dayOfMonth = dayCal.get(Calendar.DAY_OF_MONTH)

                val dayTasks = tasks.filter { isSameDay(it.dueDate ?: 0, dayStart) }
                val totalTasks = dayTasks.size
                val completedTasks = validLogs.count {
                    !it.isHabit && it.isCompleted && isSameDay(it.dateMillis, dayStart)
                }

                val dayHabits = habits.filter { habit ->
                    when (habit.frequencyType) {
                        "daily" -> true
                        "weekly" -> habit.frequencyDays.split(",").map { it.trim() }
                            .contains(dayOfWeek.toString())
                        "monthly" -> habit.frequencyDates.split(",").map { it.trim() }
                            .contains(dayOfMonth.toString())
                        else -> true
                    }
                }
                val totalHabits = dayHabits.size
                val completedHabits = validLogs.count {
                    it.isHabit && it.isCompleted && isSameDay(it.dateMillis, dayStart)
                }

                val taskProductivity = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks
                val habitProductivity = if (totalHabits == 0) 0f else completedHabits.toFloat() / totalHabits

                result.add(Pair(taskProductivity, habitProductivity))
            }
            result
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    }

    private fun getDayBounds(dateInMillis: Long): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = dateInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 0); calendar.set(Calendar.MINUTE, 0); calendar.set(Calendar.SECOND, 0); calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis
        calendar.set(Calendar.HOUR_OF_DAY, 23); calendar.set(Calendar.MINUTE, 59); calendar.set(Calendar.SECOND, 59)
        return Pair(start, calendar.timeInMillis)
    }

    private fun getPeriodBounds(days: Int): Pair<Long, Long> {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -(days - 1))
        calendar.set(Calendar.HOUR_OF_DAY, 0); calendar.set(Calendar.MINUTE, 0); calendar.set(Calendar.SECOND, 0); calendar.set(Calendar.MILLISECOND, 0)
        val start = calendar.timeInMillis
        return Pair(start, System.currentTimeMillis())
    }

    private fun isSameDay(time1: Long, time2: Long): Boolean {
        val cal1 = Calendar.getInstance().apply { timeInMillis = time1 }
        val cal2 = Calendar.getInstance().apply { timeInMillis = time2 }
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}