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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.foxstep.R
import com.example.foxstep.data.local.entity.TaskEntity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.font.FontWeight
import java.util.Calendar
import java.util.Date
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    viewModel: TaskViewModel
) {
    val tasks by viewModel.tasks.collectAsState()
    val tasksOfDay by viewModel.tasksOfDay.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<TaskEntity?>(null) }

    var currentWeekStart by remember { mutableStateOf<Date>(getStartOfWeek(Calendar.getInstance().time)) }
    var selectedDayForTasks by remember { mutableStateOf<Date?>(null) }



    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(start = 16.dp, top = 0.dp, bottom = 4.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Задачи",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    taskToEdit = null
                    showDialog = true
                },
                modifier = Modifier.padding(bottom = 80.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить задачу")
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
                    onPreviousWeek = {
                        currentWeekStart = getStartOfWeek(addDays(currentWeekStart, -7))
                    },
                    onNextWeek = {
                        currentWeekStart = getStartOfWeek(addDays(currentWeekStart, 7))
                    },
                    onDayClick = { date -> viewModel.selectDate(date.time) },
                    daysWithTasks = emptySet()
                )
            }
            // задача дня
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondary
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "☀️ Задача дня",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (tasksOfDay.isEmpty()) {
                            Text(
                                text = "Нажмите на солнышко у задачи, чтобы добавить её сюда (максимум 3)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        } else {
                            tasksOfDay.forEach { task ->
                                TaskItem(
                                    task = task,
                                    onClick = { taskToEdit = task; showDialog = true },
                                    onToggle = { viewModel.toggleTaskCompletion(task) },
                                    onToggleDay = { viewModel.toggleTaskOfDay(task) },
                                    onDelete = { viewModel.deleteTask(task) }
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                        }
                    }
                }
            }

            // обычные задачи
            item {
                val currentSelectedDate = viewModel.selectedDate.collectAsState().value
                val dateText = if (isSameDay(currentSelectedDate, System.currentTimeMillis())) {
                    "Сегодня"
                } else {
                    java.text.SimpleDateFormat("d MMMM", java.util.Locale("ru")).format(java.util.Date(currentSelectedDate))
                }
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp, bottom = 0.dp)
                )
            }

            items(tasks) { task ->
                TaskItem(
                    task = task,
                    onClick = { taskToEdit = task; showDialog = true },
                    onToggle = { viewModel.toggleTaskCompletion(task) },
                    onToggleDay = { viewModel.toggleTaskOfDay(task) },
                    onDelete = { viewModel.deleteTask(task) }
                )
            }
        }
    }

    if (showDialog) {
        AddEditTaskDialog(
            task = taskToEdit,
            onDismiss = { showDialog = false },
            onSave = { title, description, colorHex, selectedDate ->
                if (taskToEdit == null) {
                    viewModel.addTask(title, description, colorHex, selectedDate)
                } else {
                    viewModel.updateTask(taskToEdit!!.copy(title = title, description = description, colorHex = colorHex, dueDate = selectedDate))
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun TaskItem(
    task: TaskEntity,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onToggleDay: () -> Unit,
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
                    .background(task.colorHex.toComposeColor())
            )


            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(start = 16.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggle) {
                    Icon(
                        painter = painterResource(
                            id = if (task.isCompleted) {
                                R.drawable.baseline_check_box_24
                            } else {
                                R.drawable.baseline_check_box_outline_blank_24
                            }
                        ),
                        contentDescription = "Выполнено",
                        modifier = Modifier.size(28.dp),
                        tint = if (task.isCompleted) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Column {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                    )
                    if (task.description.isNotBlank()) {
                        Text(
                            text = task.description,
                            style = MaterialTheme.typography.bodySmall,
                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                        )
                    }
                }
            }


            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(end = 4.dp, top = 8.dp, bottom = 8.dp), // Отступы, чтобы иконки не прилипали к краям
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End
            ) {

                IconButton(
                    onClick = onToggleDay,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.baseline_wb_sunny_24),
                        contentDescription = "В Задачи дня",
                        tint = if (task.isTaskOfDay) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Удалить",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTaskDialog(
    task: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long) -> Unit
) {
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var selectedColorHex by remember { mutableStateOf(task?.colorHex ?: AppColorPalette[0]) }
    var selectedDate by remember { mutableStateOf(task?.dueDate ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "Новая задача" else "Редактировать задачу") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название задачи") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание (необязательно)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val dateText = java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(java.util.Date(selectedDate))
                    Text("Дата: $dateText")
                }

                if (showDatePicker) {
                    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = selectedDate)
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                selectedDate = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                                showDatePicker = false
                            }) { Text("OK") }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }


                Text("Группа (цвет):", style = MaterialTheme.typography.bodyMedium)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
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
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else androidx.compose.ui.graphics.Color.Transparent,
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
                onClick = { onSave(title, description, selectedColorHex, selectedDate) },
                enabled = title.isNotBlank()
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun DayTasksScreen(
    date: Date,
    viewModel: TaskViewModel,
    onBack: () -> Unit
) {
    val tasks by viewModel.getTasksForDate(date.time).collectAsState(initial = emptyList())
    val dateString = java.text.SimpleDateFormat("d MMMM yyyy", java.util.Locale("ru")).format(date)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(dateString) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        if (tasks.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("На этот день задач нет")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tasks) { task ->
                    TaskItem(task, {}, {}, {}, {})
                }
            }
        }
    }
}

fun getStartOfWeek(date: Date): Date {
    val calendar = Calendar.getInstance()
    calendar.time = date
    calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.time
}

fun addDays(date: Date, days: Int): Date {
    val calendar = Calendar.getInstance()
    calendar.time = date
    calendar.add(Calendar.DAY_OF_YEAR, days)
    return calendar.time
}

