package com.example.foxstep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.example.foxstep.ui.theme.FoxstepTheme
import com.example.foxstep.data.local.AppDatabase
import com.example.foxstep.ui.HabitViewModel
import com.example.foxstep.ui.HabitViewModelFactory
import com.example.foxstep.ui.TaskViewModel
import com.example.foxstep.ui.TaskViewModelFactory
import com.example.foxstep.ui.HabitScreen
import com.example.foxstep.ui.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Info

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(applicationContext)
        val logDao = db.logDao()
        val habitFactory = HabitViewModelFactory(db.habitDao(), logDao)
        val taskFactory = TaskViewModelFactory(db.taskDao(), logDao)
        val progressFactory = ProgressViewModelFactory(db.habitDao(), db.taskDao(), logDao)

        val habitViewModel: HabitViewModel by viewModels { habitFactory }
        val taskViewModel: TaskViewModel by viewModels { taskFactory }
        val progressViewModel: ProgressViewModel by viewModels { progressFactory }

        setContent {
            FoxstepTheme {
                var selectedTab by remember { mutableIntStateOf(1) }

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {

                        if (selectedTab == 0) {
                            HabitScreen(viewModel = habitViewModel)
                        } else if (selectedTab == 1) {
                            TaskScreen(viewModel = taskViewModel)
                        } else {
                            ProgressScreen(viewModel = progressViewModel)
                        }
                        // панель навигации
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                                .fillMaxWidth(),
                            shape = RoundedCornerShape(32.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 8.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 0.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                NavigationBarItem(
                                    selected = selectedTab == 1,
                                    onClick = { selectedTab = 1 },
                                    icon = { Icon(Icons.Default.List, contentDescription = "Задачи",
                                        modifier = Modifier.size(22.dp)) },
                                    label = { Text("Задачи") },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )

                                NavigationBarItem(
                                    selected = selectedTab == 0,
                                    onClick = { selectedTab = 0 },
                                    icon = { Icon(Icons.Default.Star, contentDescription = "Привычки",
                                        modifier = Modifier.size(22.dp)) },
                                    label = { Text("Привычки") },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )

                                NavigationBarItem(
                                    selected = selectedTab == 2,
                                    onClick = { selectedTab = 2 },
                                    icon = { Icon(Icons.Default.Info, contentDescription = "Прогресс") },
                                    label = { Text("Прогресс", style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    FoxstepTheme {
        Greeting("Android")
    }
}