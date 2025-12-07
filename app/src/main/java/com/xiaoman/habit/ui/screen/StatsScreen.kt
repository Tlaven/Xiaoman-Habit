package com.xiaoman.habit.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.patrykandpatryk.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatryk.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatryk.vico.compose.chart.Chart
import com.patrykandpatryk.vico.compose.chart.line.lineChart
import com.patrykandpatryk.vico.compose.component.textComponent
import com.patrykandpatryk.vico.core.axis.AxisItemPlacer
import com.patrykandpatryk.vico.core.axis.AxisPosition
import com.patrykandpatryk.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatryk.vico.core.chart.line.LineChart
import com.patrykandpatryk.vico.core.entry.ChartEntryModelProducer
import com.patrykandpatryk.vico.core.entry.entryOf
import com.xiaoman.habit.data.DatabaseProvider
import com.xiaoman.habit.ui.viewmodel.StatsViewModel
import com.xiaoman.habit.ui.viewmodel.StatsViewModelFactory
import java.time.YearMonth

@Composable
fun StatsScreen() {
    val context = LocalContext.current
    val dao = remember { DatabaseProvider.getDatabase(context).habitDao() }
    val viewModel: StatsViewModel = viewModel(factory = StatsViewModelFactory(dao))

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val dailyCompletions = uiState.dailyCompletions

    val ym = YearMonth.now()
    val daysInMonth = ym.lengthOfMonth()

    val modelProducer = remember(dailyCompletions) {
        ChartEntryModelProducer(
            dailyCompletions.mapIndexed { index, rate ->
                entryOf(index.toFloat(), rate * 100f)
            }
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "本月习惯完成趋势（%）",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (dailyCompletions.isEmpty()) {
            Text("暂无数据，请先添加习惯并打卡。")
        } else {
            val yAxis = rememberStartAxis(
                valueFormatter = AxisValueFormatter<AxisPosition.Vertical.Start> { value, _ ->
                    "${value.toInt()}%"
                },
                label = textComponent(color = MaterialTheme.colorScheme.onSurface),
                itemPlacer = AxisItemPlacer.Vertical.default(6) // 0~100 六段
            )

            val xAxis = rememberBottomAxis(
                valueFormatter = AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
                    val day = value.toInt() + 1
                    if (day % 5 == 0) "$day 日" else ""
                },
                label = textComponent(color = MaterialTheme.colorScheme.onSurface),
                itemPlacer = AxisItemPlacer.Horizontal.default(5)
            )

            Chart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                chart = lineChart(
                    lines = listOf(
                        LineChart.LineSpec(
                            lineColor = MaterialTheme.colorScheme.primary.toArgb(),
                            lineThicknessDp = 2f
                        )
                    )
                ),
                chartModelProducer = modelProducer,
                startAxis = yAxis,
                bottomAxis = xAxis
            )
        }
    }
}
