package com.xiaoman.habit.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoman.habit.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

// -------------------------
// UI State
// -------------------------
data class HomeUiState(
    val habits: List<HabitItemUi> = emptyList(),
    val currentDate: LocalDate = LocalDate.now(),
    val displayDate: String = "今天",  // 新：预计算显示文本
    val isToday: Boolean = true,      // 新：是否今天（控制 toggle 启用）
    val showAddDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val editingHabit: Habit? = null,
    val editText: String = ""
)

// UI 层专用数据模型
data class HabitItemUi(
    val id: Long,
    val name: String,
    val checked: Boolean,  // 新：泛化为基于 currentDate
    val streak: Int
)

class HomeViewModel(
    private val dao: HabitDao
) : ViewModel() {

    private val today = LocalDate.now()
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    // 内部可变 State
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // 监听数据库 + currentDate 变化
    init {
        viewModelScope.launch {
            combine(
                _uiState.map { it.currentDate },  // currentDate 变化触发
                dao.getAllWithCheckInsFlow()
            ) { currentDate, list ->
                val isToday = (currentDate == today)
                val displayDate = when {
                    currentDate == today -> "今天"
                    currentDate == today.minusDays(1) -> "昨天"
                    else -> currentDate.format(dateFormatter)
                }

                val habitsUi = list.map { h ->
                    val checkIns = h.checkIns.map { it.date }.sortedDescending()
                    val checked = checkIns.contains(currentDate)
                    val streak = calculateStreak(
                        sortedDatesDescending = checkIns,
                        referenceDate = currentDate
                    )

                    HabitItemUi(
                        id = h.habit.id,
                        name = h.habit.name,
                        checked = checked,
                        streak = streak
                    )
                }

                // 返回新 UiState（保留其他字段）
                _uiState.value.copy(
                    habits = habitsUi,
                    currentDate = currentDate,
                    displayDate = displayDate,
                    isToday = isToday
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    // -------------------------
    // 用户事件（UI → ViewModel）
    // -------------------------

    fun onToggleHabit(id: Long) {
        viewModelScope.launch {
            val currentDate = uiState.value.currentDate  // 关键：用当前显示的日期，而不是 today
            val habitUi = uiState.value.habits.find { it.id == id } ?: return@launch

            if (habitUi.checked) {
                // 取消打卡（删除对应日期的记录）
                dao.deleteCheckIn(id, currentDate)
            } else {
                // 添加打卡（插入对应日期的记录）
                dao.insertCheckIn(CheckIn(habitId = id, date = currentDate))
            }
        }
    }

    fun onAddHabit(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            dao.insertHabit(Habit(name = name.trim()))
        }
        closeDialogs()
    }

    fun onDeleteHabit() {
        val target = uiState.value.editingHabit ?: return
        viewModelScope.launch {
            dao.deleteHabit(target)
        }
        closeDialogs()
    }

    fun onSaveHabitName() {
        val target = uiState.value.editingHabit ?: return
        val text = uiState.value.editText.trim()
        if (text.isBlank()) return

        viewModelScope.launch {
            dao.updateHabit(target.copy(name = text))
        }
        closeDialogs()
    }

    // 新：日期切换
    fun prevDay() {
        _uiState.update { it.copy(currentDate = it.currentDate.minusDays(1)) }
    }

    fun nextDay() {
        _uiState.update { it.copy(currentDate = it.currentDate.plusDays(1)) }
    }

    // 新添加：外部设置日期（用于导航参数）
    fun setDate(date: LocalDate) {
        _uiState.update { it.copy(currentDate = date) }
    }

    // -------------------------
    // 对话框控制
    // -------------------------

    fun openAddDialog() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun openEditDialog(habit: Habit) {
        _uiState.update {
            it.copy(
                showEditDialog = true,
                editingHabit = habit,
                editText = habit.name
            )
        }
    }

    fun updateEditText(text: String) {
        _uiState.update { it.copy(editText = text) }
    }

    fun closeDialogs() {
        _uiState.update {
            it.copy(
                showAddDialog = false,
                showEditDialog = false,
                editingHabit = null,
                editText = ""
            )
        }
    }
}

// -------------------------
// streak 计算（泛化为基于参考日期）
// -------------------------
fun calculateStreak(sortedDatesDescending: List<LocalDate>, referenceDate: LocalDate): Int {
    if (sortedDatesDescending.isEmpty() || !sortedDatesDescending.contains(referenceDate)) return 0

    var streak = 0
    var expected = referenceDate

    for (date in sortedDatesDescending) {
        if (date == expected) {
            streak++
            expected = expected.minusDays(1)
        } else if (date.isAfter(expected)) {
            // 跳过未来日期（理论上不会，但防御）
        } else {
            break
        }
    }
    return streak
}