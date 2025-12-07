package com.xiaoman.habit.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBackIos
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.xiaoman.habit.data.DatabaseProvider
import com.xiaoman.habit.ui.viewmodel.CalendarViewModel
import com.xiaoman.habit.ui.viewmodel.CalendarViewModelFactory
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun CalendarScreen(
    navController: NavController? = null
) {
    // 注入 Dao → ViewModel
    val context = LocalContext.current
    val dao = remember { DatabaseProvider.getDatabase(context).habitDao() }
    val viewModel: CalendarViewModel = viewModel(
        factory = CalendarViewModelFactory(dao)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val ym = uiState.yearMonth
    val dateCompletions = uiState.dateCompletions

    val firstDay = ym.atDay(1)
    val days = ym.lengthOfMonth()
    val startOffset = firstDay.dayOfWeek.value % 7
    val today = LocalDate.now()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        CalendarHeader(
            ym = ym,
            onPrev = { viewModel.changeMonth(-1) },
            onNext = { viewModel.changeMonth(1) }
        )

        Spacer(Modifier.height(8.dp))

        CalendarWeekRow()

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(top = 8.dp),
        ) {

            // 空白偏移
            items(startOffset) {
                Spacer(Modifier.size(40.dp))
            }

            // 日期格子
            items(days) { index ->
                val date = ym.atDay(index + 1)
                val completionRate = dateCompletions[date] ?: 0f
                DayCell(
                    date = date,
                    isToday = date == today,
                    completionRate = completionRate,
                    onClick = {
                        // 新：点击跳转到 HomeScreen，并传递日期，使用popUpTo + launchSingleTop避免stack问题
                        navController?.navigate("home?date=${date.toString()}") {
                            popUpTo(navController.graph.startDestinationId)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}

// ... (其他函数如 CalendarHeader、CalendarWeekRow、DayCell 等不变)

@Composable
private fun CalendarHeader(
    ym: YearMonth,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        IconButton(onClick = onPrev) {
            Icon(Icons.Default.ArrowBackIos, contentDescription = null)
        }

        Text(
            text = "${ym.year}年 ${ym.month.getDisplayName(TextStyle.FULL, Locale.CHINA)}",
            style = MaterialTheme.typography.titleLarge,
        )

        IconButton(onClick = onNext) {
            Icon(Icons.Default.ArrowForwardIos, contentDescription = null)
        }
    }
}

@Composable
private fun CalendarWeekRow() {
    val labels = listOf("日", "一", "二", "三", "四", "五", "六")

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        labels.forEach {
            Text(
                text = it,
                color = Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    isToday: Boolean,
    completionRate: Float,  // 新：完成率 0.0-1.0
    onClick: () -> Unit
) {
    // 根据完成率计算背景渐变
    val bgAlpha = when {
        completionRate > 0.8f -> 0.9f
        completionRate > 0.5f -> 0.6f
        completionRate > 0f -> 0.3f
        else -> 0f
    }
    val bg = MaterialTheme.colorScheme.primary.copy(alpha = bgAlpha)
    val textColor = if (isToday || completionRate > 0f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface

    Box(
        modifier = Modifier
            .size(40.dp)
            .padding(4.dp)
            .background(if (bgAlpha > 0f) bg else Color.Transparent, shape = MaterialTheme.shapes.small)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            fontSize = 16.sp,
            color = textColor,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
        )
    }
}
