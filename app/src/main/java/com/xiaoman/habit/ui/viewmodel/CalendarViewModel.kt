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
data class CalendarUiState(
    val yearMonth: YearMonth = YearMonth.now(),
    val dateCompletions: Map<LocalDate, Float> = emptyMap()  // 日期 → 完成率 (0.0-1.0)
)

class CalendarViewModel(
    private val dao: HabitDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    // 内部Flow：监听所有习惯的CheckIns
    private val allDataFlow: Flow<List<HabitWithCheckIns>> = dao.getAllWithCheckInsFlow()

    init {
        // 自动计算当前月的完成率Map
        viewModelScope.launch {
            combine(
                _uiState.map { it.yearMonth },  // 当月变化时触发
                allDataFlow
            ) { ym, habitsWithCheckIns ->
                val totalHabits = habitsWithCheckIns.size.toFloat()
                val checkIns = habitsWithCheckIns.flatMap { it.checkIns }
                computeMonthCompletions(ym, checkIns, totalHabits)
            }.collect { dateMap ->
                _uiState.update { it.copy(dateCompletions = dateMap) }
            }
        }
    }

    // 用户事件：切换月
    fun changeMonth(delta: Long) {
        _uiState.update { it.copy(yearMonth = it.yearMonth.plusMonths(delta)) }
    }

    // 计算函数：当前月的日期 → 完成率
    private fun computeMonthCompletions(
        ym: YearMonth,
        checkIns: List<CheckIn>,
        totalHabits: Float
    ): Map<LocalDate, Float> {
        if (totalHabits == 0f) return emptyMap()

        val start = ym.atDay(1)
        val end = ym.atEndOfMonth()
        val monthCheckIns = checkIns.filter { it.date in start..end }

        return monthCheckIns.groupBy { it.date }
            .mapValues { entry ->
                val uniqueHabits = entry.value.map { it.habitId }.distinct().size.toFloat()
                uniqueHabits / totalHabits
            }
    }
}