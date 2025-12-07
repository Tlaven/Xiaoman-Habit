package com.xiaoman.habit.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoman.habit.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

// -------------------------
// UI State
// -------------------------
data class HomeUiState(
    val habits: List<HabitItemUi> = emptyList(),
    val showAddDialog: Boolean = false,
    val showEditDialog: Boolean = false,
    val editingHabit: Habit? = null,
    val editText: String = ""
)

// UI 层专用数据模型
data class HabitItemUi(
    val id: Long,
    val name: String,
    val checkedToday: Boolean,
    val streak: Int
)

class HomeViewModel(
    private val dao: HabitDao
) : ViewModel() {

    private val today = LocalDate.now()

    // 内部可变 State
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // 自动监听数据库变化
        viewModelScope.launch {
            dao.getAllWithCheckInsFlow()
                .map { list ->
                    list.map { h ->
                        val checkIns = h.checkIns.map { it.date }
                        val checked = checkIns.contains(today)
                        val streak = calculateStreak(
                            sortedDatesDescending = checkIns.sortedDescending(),
                            today = today
                        )

                        HabitItemUi(
                            id = h.habit.id,
                            name = h.habit.name,
                            checkedToday = checked,
                            streak = streak
                        )
                    }
                }
                .collect { habitsUi ->
                    _uiState.update { it.copy(habits = habitsUi) }
                }
        }
    }

    // -------------------------
    // 用户事件（UI → ViewModel）
    // -------------------------

    fun onToggleHabit(id: Long) {
        viewModelScope.launch {
            val habitUi = uiState.value.habits.find { it.id == id } ?: return@launch
            if (habitUi.checkedToday) {
                dao.deleteCheckIn(id, today)
            } else {
                dao.insertCheckIn(CheckIn(habitId = id, date = today))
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
// streak 计算（从 UI 移到 ViewModel）
// -------------------------
fun calculateStreak(sortedDatesDescending: List<LocalDate>, today: LocalDate): Int {
    if (sortedDatesDescending.isEmpty()) return 0

    var streak = 1  // 至少有最近一次打卡
    var expected = sortedDatesDescending.first().minusDays(1)  // 从最近日期往前一天开始检查

    // 从第二个日期开始迭代（因为第一个已计入）
    for (i in 1 until sortedDatesDescending.size) {
        val date = sortedDatesDescending[i]
        if (date == expected) {
            streak++
            expected = expected.minusDays(1)
        } else if (date.isBefore(expected)) {
            break  // 遇到断开，直接停止
        }
        // 如果 date > expected（未来日期，不可能，因为是降序），忽略
    }
    return streak
}
