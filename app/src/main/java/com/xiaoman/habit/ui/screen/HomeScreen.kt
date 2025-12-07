package com.xiaoman.habit.ui.screen

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.xiaoman.habit.data.Habit
import com.xiaoman.habit.data.DatabaseProvider
import com.xiaoman.habit.ui.viewmodel.HomeViewModel
import com.xiaoman.habit.ui.viewmodel.HomeViewModelFactory
import com.xiaoman.habit.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {

    // -----------------------------
    // 注入 Dao → ViewModel
    // -----------------------------
    val context = LocalContext.current
    val dao = remember { DatabaseProvider.getDatabase(context).habitDao() }

    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(dao)
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.openAddDialog() }) {
                Text("+", fontSize = 28.sp)
            }
        }
    ) { paddingValues ->

        Column(Modifier.padding(paddingValues)) {

            if (uiState.habits.isEmpty()) {
                EmptyHint()
            } else {
                HabitList(
                    uiState = uiState,
                    onToggle = viewModel::onToggleHabit,
                    onLongPress = { habit ->
                        viewModel.openEditDialog(habit)
                    }
                )
            }
        }

        // -----------------------------
        // Dialog 区域
        // -----------------------------
        if (uiState.showAddDialog) {
            AddHabitDialog(
                onConfirm = { name -> viewModel.onAddHabit(name) },
                onCancel = { viewModel.closeDialogs() }
            )
        }

        val editingHabit = uiState.editingHabit
        if (uiState.showEditDialog && editingHabit != null) {
            EditHabitDialog(
                habit = editingHabit,
                text = uiState.editText,
                onTextChange = { viewModel.updateEditText(it) },
                onSave = { viewModel.onSaveHabitName() },
                onDelete = { viewModel.onDeleteHabit() },
                onCancel = { viewModel.closeDialogs() }
            )
        }
    }
}

@Composable
private fun EmptyHint() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("点击右下角 + 添加第一个习惯吧~", fontSize = 18.sp)
    }
}

@Composable
private fun HabitList(
    uiState: HomeUiState,
    onToggle: (Long) -> Unit,
    onLongPress: (Habit) -> Unit
) {
    LazyColumn {
        items(
            uiState.habits,
            key = { it.id } // 稳定 key
        ) { item ->

            HabitItem(
                name = item.name,
                checked = item.checkedToday,
                streak = item.streak,
                onToggle = { onToggle(item.id) },
                onLongPress = {
                    // 为 edit dialog 需要 Habit 原始模型
                    onLongPress(Habit(id = item.id, name = item.name))
                }
            )
        }
    }
}

@Composable
private fun HabitItem(
    name: String,
    checked: Boolean,
    streak: Int,
    onToggle: () -> Unit,
    onLongPress: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onToggle() },
                    onLongPress = { onLongPress() }
                )
            },
        colors = CardDefaults.cardColors(
            containerColor =
            if (checked) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column {
                Text(name, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Text(
                    "连续 $streak 天",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Icon(
                imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.Circle,
                contentDescription = null,
                tint = if (checked)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AddHabitDialog(
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("新增习惯") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                singleLine = true,
                label = { Text("输入习惯名称") }
            )
        },
        confirmButton = {
            TextButton(onClick = {
                if (text.isNotBlank()) onConfirm(text.trim())
            }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("取消") }
        }
    )
}

@Composable
private fun EditHabitDialog(
    habit: Habit,
    text: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text("编辑习惯") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                singleLine = true,
                label = { Text("习惯名称") }
            )
        },
        confirmButton = {
            TextButton(onClick = onSave) { Text("保存") }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onDelete) { Text("删除") }
                TextButton(onClick = onCancel) { Text("取消") }
            }
        }
    )
}
