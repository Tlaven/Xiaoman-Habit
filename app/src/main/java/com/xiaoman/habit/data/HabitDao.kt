// data/HabitDao.kt
package com.xiaoman.habit.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow  // 新增导入
import java.time.LocalDate

@Dao
interface HabitDao {
    @Transaction
    @Query("SELECT * FROM habits ORDER BY id DESC")
    fun getAllWithCheckInsFlow(): Flow<List<HabitWithCheckIns>>  // 新增：返回Flow

    // 原方法改为非suspend（同步查询，如果需要备用）
    @Transaction
    @Query("SELECT * FROM habits ORDER BY id DESC")
    fun getAllWithCheckIns(): List<HabitWithCheckIns>

    @Insert
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCheckIn(checkIn: CheckIn)

    @Query("DELETE FROM checkins WHERE habitId = :habitId AND date = :date")
    suspend fun deleteCheckIn(habitId: Long, date: LocalDate)

    @Query("SELECT COUNT(*) > 0 FROM checkins WHERE habitId = :habitId AND date = :date")
    suspend fun isCheckedToday(habitId: Long, date: LocalDate): Boolean
}