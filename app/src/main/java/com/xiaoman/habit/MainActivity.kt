package com.xiaoman.habit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xiaoman.habit.ui.navigation.BottomNavScreen
import com.xiaoman.habit.ui.screen.CalendarScreen
import com.xiaoman.habit.ui.screen.HomeScreen
import com.xiaoman.habit.ui.screen.StatsScreen
import com.xiaoman.habit.ui.theme.XiaomanTheme

/**
 * App 的真正入口：
 * - 设置主题
 * - 创建 Navigation
 * - 创建 Bottom Navigation
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            XiaomanTheme {
                XiaomanApp()
            }
        }
    }
}

/**
 * 整个应用的 UI 核心：
 * Scaffold + Navigation Host + Bottom Navigation
 */
@Composable
fun XiaomanApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                BottomNavScreen.items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = null) },
                        label = { Text(screen.title) },
                        selected = currentRoute(navController) == screen.route,
                        onClick = {
                            // 使用 launchSingleTop 避免重复实例
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = BottomNavScreen.Home.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(BottomNavScreen.Home.route) { HomeScreen() }
            composable(BottomNavScreen.Calendar.route) { CalendarScreen() }
            composable(BottomNavScreen.Stats.route) { StatsScreen() }
        }
    }
}

/**
 * 获取当前导航 Route，用来匹配 Bottom Navigation 的选中状态
 */
@Composable
private fun currentRoute(navController: NavController): String? {
    return navController.currentBackStackEntry?.destination?.route
}