package com.xiaoman.habit.widget

import android.content.Context
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.*
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.layout.*
import androidx.glance.material3.ColorProviders
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.xiaoman.habit.MainActivity
import com.xiaoman.habit.data.DatabaseProvider
import com.xiaoman.habit.ui.theme.DarkColorScheme
import com.xiaoman.habit.ui.theme.LightColorScheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import androidx.glance.ExperimentalGlanceApi
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.datastore.preferences.core.Preferences

@OptIn(ExperimentalGlanceApi::class)
class TodayHabitsWidget : GlanceAppWidget() {

    companion object {
        private val completedKey = intPreferencesKey("completed")
        private val totalKey = intPreferencesKey("total")

        // 更新 Widget 数据：从数据库计算今日打卡情况，并存储到 Preferences
        suspend fun updateData(context: Context) {
            val dao = DatabaseProvider.getDatabase(context).habitDao()
            val today = LocalDate.now()

            // 同步查询（在 IO 线程）
            val list = withContext(Dispatchers.IO) {
                dao.getAllWithCheckIns()
            }

            val total = list.size
            val completed = list.count { habitWith ->
                habitWith.checkIns.any { it.date == today }
            }

            // 获取所有 Widget 实例的 glanceIds
            val manager = GlanceAppWidgetManager(context)
            val glanceIds = manager.getGlanceIds(TodayHabitsWidget::class.java)

            // 更新每个 Widget 实例的 Preferences
            for (glanceId in glanceIds) {
                updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
                    prefs.toMutablePreferences().apply {
                        this[completedKey] = completed
                        this[totalKey] = total
                    }
                }
            }

            // 触发所有 Widget 更新
            TodayHabitsWidget().updateAll(context)
        }
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val prefs = currentState<Preferences>()
            val completed = prefs[completedKey] ?: 0
            val total = prefs[totalKey] ?: 0

            GlanceTheme(
                colors = ColorProviders(
                    light = LightColorScheme,
                    dark = DarkColorScheme
                )
            ) {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .clickable(actionStartActivity<MainActivity>()),
                    horizontalAlignment = Alignment.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val displayText = if (total == 0) {
                        "暂无习惯"
                    } else {
                        "今日打卡 ($completed / $total)" + if (completed == total) " 全部完成！" else ""
                    }

                    Text(
                        text = displayText,
                        style = TextStyle(color = GlanceTheme.colors.onSurface)
                    )
                }
            }
        }
    }
}