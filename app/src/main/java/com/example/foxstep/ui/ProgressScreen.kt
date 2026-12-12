package com.example.foxstep.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.sp
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    viewModel: ProgressViewModel
) {
    val habits by viewModel.habitsToday.collectAsState()
    val tasks by viewModel.tasksToday.collectAsState()
    val last7DaysData by viewModel.last7DaysData.collectAsState()
    val last30DaysProductivity by viewModel.last30DaysProductivity.collectAsState()

    val completedHabits = habits.count { it.isCompleted }
    val totalHabits = habits.size
    val habitProgress = if (totalHabits == 0) 0f else completedHabits.toFloat() / totalHabits

    val completedTasks = tasks.count { it.isCompleted }
    val totalTasks = tasks.size
    val taskProgress = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Прогресс",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // прогресс за день
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            CircularProgressCard(
                title = "Привычки",
                progress = habitProgress,
                subtitle = "$completedHabits / $totalHabits",
                color = MaterialTheme.colorScheme.primary
            )
            CircularProgressCard(
                title = "Задачи",
                progress = taskProgress,
                subtitle = "$completedTasks / $totalTasks",
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // за 7 дней
        // задачи
        Text("Прогресс за 7 дней", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        BarChartWithDates(
            title = "Задачи (Серый - всего, Цветной - выполнено)",
            data = last7DaysData,
            isTaskChart = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(32.dp))
        // привычки
        BarChartWithDates(
            title = "Привычки (Серый - всего, Цветной - выполнено)",
            data = last7DaysData,
            isTaskChart = false,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))

        // за месяц
        Text("Продуктивность за месяц", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(16.dp))
        LineChart(
            taskData = last30DaysProductivity.map { it.first },
            habitData = last30DaysProductivity.map { it.second },
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun CircularProgressCard(
    title: String,
    progress: Float,
    subtitle: String,
    color: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(120.dp)) {
                    val strokeWidth = 16.dp.toPx()
                    // фоновое кольцо
                    drawArc(
                        color = color.copy(alpha = 0.2f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    // прогресс
                    drawArc(
                        color = color,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = title, style = MaterialTheme.typography.bodyMedium)
        }
    }
}


// наложенный график
@Composable
fun BarChartWithDates(
    title: String,
    data: List<DayBarData>,
    isTaskChart: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))

        Canvas(modifier = Modifier.fillMaxWidth().height(180.dp)) {
            if (data.isEmpty()) return@Canvas

            // находим максимум для масштабирования
            val maxVal = data.maxOfOrNull {
                if (isTaskChart) maxOf(it.totalTasks, it.completedTasks)
                else maxOf(it.totalHabits, it.completedHabits)
            }?.toFloat() ?: 1f

            val scale = size.height / maxVal
            val barWidth = (size.width / data.size) * 0.5f
            val gap = (size.width / data.size) * 0.5f

            data.forEachIndexed { index, day ->
                val x = index * (barWidth + gap) + gap / 2

                val total = if (isTaskChart) day.totalTasks else day.totalHabits
                val completed = if (isTaskChart) day.completedTasks else day.completedHabits

                // серый столбик (всего)
                if (total > 0) {
                    val totalHeight = total * scale
                    drawRoundRect(
                        color = Color(0xFFD3D3D3),
                        topLeft = Offset(x, size.height - totalHeight),
                        size = Size(barWidth, totalHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                    )
                }

                // цветной столбик (выполнено)
                if (completed > 0) {
                    val compHeight = completed * scale
                    drawRoundRect(
                        color = Color(0xFFB9B5DF),
                        topLeft = Offset(x, size.height - compHeight),
                        size = Size(barWidth, compHeight),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx())
                    )
                }

                // дата под столбцом
                val dateStr = java.text.SimpleDateFormat("dd.MM", java.util.Locale.getDefault()).format(java.util.Date(day.date))
                drawContext.canvas.nativeCanvas.drawText(
                    dateStr,
                    x + barWidth / 2,
                    size.height + 24.dp.toPx(),
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.GRAY
                        textSize = 12.sp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                    }
                )
            }
        }
    }
}

// график
@Composable
fun LineChart(taskData: List<Float>, habitData: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        if (taskData.size < 2) return@Canvas
        val stepX = size.width / (taskData.size - 1)

        fun drawLineForData(data: List<Float>, color: Color) {
            for (i in 0 until data.size - 1) {
                val val1 = data[i].coerceIn(0f, 1f)
                val val2 = data[i + 1].coerceIn(0f, 1f)

                drawLine(
                    color = color,
                    start = Offset(i * stepX, size.height - (size.height * val1)),
                    end = Offset((i + 1) * stepX, size.height - (size.height * val2)),
                    strokeWidth = 6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        drawLineForData(taskData, Color(0xFF635E70))
        drawLineForData(habitData, Color(0xFFB9B5DF))
    }
}