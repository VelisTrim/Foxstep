package com.example.foxstep.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.foxstep.R
import com.example.foxstep.data.local.entity.HabitEntity
import java.util.Calendar
import java.util.Date


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(viewModel: HabitViewModel) {
    val habits by viewModel.habits.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var habitToEdit by remember { mutableStateOf<HabitEntity?>(null) }
    var currentWeekStart by remember { mutableStateOf<Date>(getStartOfWeek(Calendar.getInstance().time)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Привычки",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                ),
                windowInsets = WindowInsets.statusBars,
                expandedHeight = 48.dp
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    habitToEdit = null
                    showDialog = true
                },
                modifier = Modifier.padding(bottom = 80.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить привычку")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 150.dp)
        ) {
            item {
                WeekCalendar(
                    currentWeekStart = currentWeekStart,
                    onPreviousWeek = { currentWeekStart = getStartOfWeek(addDays(currentWeekStart, -7)) },
                    onNextWeek = { currentWeekStart = getStartOfWeek(addDays(currentWeekStart, 7)) },
                    onDayClick = { date -> viewModel.selectDate(date.time) },
                    daysWithTasks = emptySet()
                )
            }

            item {
                val currentSelectedDate = viewModel.selectedDate.collectAsState().value
                val dateText = if (isSameDay(currentSelectedDate, System.currentTimeMillis())) "Сегодня" else java.text.SimpleDateFormat("d MMMM", java.util.Locale.forLanguageTag("ru")).format(Date(currentSelectedDate))
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                )
            }

            items(habits) { item ->
                HabitItem(
                    habit = item.habit,
                    isCompleted = item.isCompleted,
                    onToggle = { viewModel.toggleHabitCompletion(item.habit) },
                    onClick = { habitToEdit = item.habit; showDialog = true },
                    onDelete = { viewModel.deleteHabit(item.habit) }
                )
            }
        }
    }

    if (showDialog) {
        AddEditHabitDialog(
            habit = habitToEdit,
            onDismiss = { showDialog = false },
            onSave = { updatedHabit: HabitEntity ->
                if (habitToEdit == null) {
                    viewModel.addHabit(updatedHabit)
                } else {
                    viewModel.updateHabit(updatedHabit)
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun HabitItem(
    habit: HabitEntity,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(habit.colorHex.toComposeColor())
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(onClick = onToggle) {
                        Icon(
                            painter = painterResource(
                                id = if (isCompleted) {
                                    R.drawable.baseline_radio_button_checked_24
                                } else {
                                    R.drawable.baseline_radio_button_unchecked_24
                                }
                            ),
                            contentDescription = "Выполнено",
                            modifier = Modifier.size(28.dp),
                            tint = if (isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column {
                        Text(
                            text = habit.name,
                            style = MaterialTheme.typography.titleMedium,
                            textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                        val freqText = when(habit.frequencyType) {
                            "daily" -> "Каждый день"
                            "weekly" -> "По дням: ${habit.frequencyDays}"
                            "monthly" -> "По числам: ${habit.frequencyDates}"
                            else -> "Каждый день"
                        }
                        Text(text = freqText, style = MaterialTheme.typography.bodySmall)
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Удалить")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditHabitDialog(
    habit: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (HabitEntity) -> Unit
) {
    var name by remember { mutableStateOf(habit?.name ?: "") }
    var freqType by remember { mutableStateOf(habit?.frequencyType ?: "daily") }
    var freqDays by remember { mutableStateOf(habit?.frequencyDays ?: "") }
    var freqDates by remember { mutableStateOf(habit?.frequencyDates ?: "") }
    var selectedColorHex by remember { mutableStateOf(habit?.colorHex ?: AppColorPalette[0]) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (habit == null) "Новая привычка" else "Редактировать привычку") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Частота:", style = MaterialTheme.typography.bodyMedium)
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = freqType == "daily",
                        onClick = { freqType = "daily" },
                        label = { Text("Каждый день") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    FilterChip(
                        selected = freqType == "weekly",
                        onClick = { freqType = "weekly" },
                        label = { Text("По дням недели") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    FilterChip(
                        selected = freqType == "monthly",
                        onClick = { freqType = "monthly" },
                        label = { Text("По числам месяца") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (freqType == "weekly") {
                    OutlinedTextField(
                        value = freqDays,
                        onValueChange = { freqDays = it },
                        label = { Text("Дни (1=Пн...7=Вс)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (freqType == "monthly") {
                    OutlinedTextField(
                        value = freqDates,
                        onValueChange = { freqDates = it },
                        label = { Text("Числа месяца") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text("Группа (цвет):", style = MaterialTheme.typography.bodyMedium)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppColorPalette.chunked(6).forEach { rowColors ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowColors.forEach { colorHex ->
                                val isSelected = colorHex == selectedColorHex
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(colorHex.toComposeColor(), shape = CircleShape)
                                        .border(
                                            width = if (isSelected) 3.dp else 0.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedColorHex = colorHex }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        HabitEntity(
                            id = habit?.id ?: 0,
                            name = name,
                            colorHex = selectedColorHex,
                            frequencyType = freqType,
                            frequencyDays = freqDays,
                            frequencyDates = freqDates,
                            isCompleted = habit?.isCompleted ?: false
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}