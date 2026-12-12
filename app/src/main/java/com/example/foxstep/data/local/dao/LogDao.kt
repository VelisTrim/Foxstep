package com.example.foxstep.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.foxstep.data.local.entity.LogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LogDao {
    @Insert
    suspend fun insertLog(log: LogEntity)

    @Query("UPDATE completion_logs SET isCompleted = :isCompleted WHERE id = :logId")
    suspend fun updateLogStatus(logId: Long, isCompleted: Boolean)

    // поиск лога для задачи за нужный день
    @Query("SELECT * FROM completion_logs WHERE taskId = :taskId AND dateMillis = :date")
    suspend fun getTaskLogForDay(taskId: Long, date: Long): LogEntity?

    @Query("SELECT * FROM completion_logs WHERE habitId = :habitId AND dateMillis = :date")
    suspend fun getHabitLogForDay(habitId: Long, date: Long): LogEntity?

    @Query("SELECT * FROM completion_logs WHERE dateMillis BETWEEN :startDate AND :endDate")
    fun getLogsForPeriod(startDate: Long, endDate: Long): Flow<List<LogEntity>>

    @Query("DELETE FROM completion_logs WHERE taskId = :taskId")
    suspend fun deleteLogsForTask(taskId: Long)

    @Query("DELETE FROM completion_logs WHERE habitId = :habitId")
    suspend fun deleteLogsForHabit(habitId: Long)

    @Query("SELECT * FROM completion_logs WHERE habitId = :habitId")
    fun getLogsForHabit(habitId: Long): Flow<List<LogEntity>>

    @Query("SELECT * FROM completion_logs WHERE taskId = :taskId")
    fun getLogsForTask(taskId: Long): Flow<List<LogEntity>>
}