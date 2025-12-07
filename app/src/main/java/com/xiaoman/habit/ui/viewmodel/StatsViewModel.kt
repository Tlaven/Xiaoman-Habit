package com.xiaoman.habit.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoman.habit.data.CheckIn
import com.xiaoman.habit.data.HabitDao
import com.xiaoman.habit.data.HabitWithCheckIns
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

// UI State
data class StatsUiState(
    val dailyCompletions: List<Float> = emptyList()  // 本月每日完成率 (0.0-1.0)，索引0=1日
)

class StatsViewModel(
    private val dao: HabitDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatsUiState())
    val uiState: StateFlow<StatsUiState> = _uiState.asStateFlow()

    // 监听所有习惯的CheckIns
    private val allDataFlow: Flow<List<HabitWithCheckIns>> = dao.getAllWithCheckInsFlow()

    init {
        viewModelScope.launch {
            allDataFlow
                .map { habitsWithCheckIns ->
                    val ym = YearMonth.now()
                    val totalHabits = habitsWithCheckIns.size.toFloat()
                    val checkIns = habitsWithCheckIns.flatMap { it.checkIns }
                    computeMonthCompletions(ym, checkIns, totalHabits)
                }
                .collect { dailyRates ->
                    _uiState.update { it.copy(dailyCompletions = dailyRates) }
                }
        }
    }

    // 计算函数：本月每日完成率列表（空天补0f）
    private fun computeMonthCompletions(
        ym: YearMonth,
        checkIns: List<CheckIn>,
        totalHabits: Float
    ): List<Float> {
        if (totalHabits == 0f) return emptyList()

        val days = ym.lengthOfMonth()
        val start = ym.atDay(1)
        val end = ym.atEndOfMonth()
        val monthCheckIns = checkIns.filter { it.date in start..end }

        val dateMap = monthCheckIns.groupBy { it.date }
            .mapValues { entry ->
                val uniqueHabits = entry.value.map { it.habitId }.distinct().size.toFloat()
                uniqueHabits / totalHabits
            }

        return List(days) { index ->
            val date = ym.atDay(index + 1)
            dateMap[date] ?: 0f
        }
    }
}