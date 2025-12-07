// app/src/main/java/com/xiaoman/habit/ui/navigation/BottomNavScreen.kt
package com.xiaoman.habit.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle

sealed class BottomNavScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Home : BottomNavScreen(
        route = "home",
        title = "打卡",
        icon = Icons.Default.CheckCircle
    )

    data object Calendar : BottomNavScreen(
        route = "calendar",
        title = "日历",
        icon = Icons.Default.CalendarMonth
    )

    data object Stats : BottomNavScreen(
        route = "stats",
        title = "统计",
        icon = Icons.Default.BarChart
    )

    companion object {
        val items = listOf(Home, Calendar, Stats)
    }
}