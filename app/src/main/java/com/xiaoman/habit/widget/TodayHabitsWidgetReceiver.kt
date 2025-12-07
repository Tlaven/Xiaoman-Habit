package com.xiaoman.habit.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TodayHabitsWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: TodayHabitsWidget = TodayHabitsWidget()

    // 系统周期更新时，刷新数据
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        super.onUpdate(context, appWidgetManager, appWidgetIds)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        scope.launch {
            TodayHabitsWidget.updateData(context)
        }
    }
}