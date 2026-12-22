package com.lifequest.android.presentation.screens.goal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifequest.android.presentation.screens.mission.MissionScreen

private val Background = Color(0xFF071426)
private val CardColor = Color(0xFF10233D)
private val Accent = Color(0xFF72B5FF)
private val Muted = Color(0xFF9AADC6)

@Composable
fun GoalScreen(onLogout: () -> Unit, viewModel: GoalViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsState()
    var details by remember { mutableStateOf(false) }
    var missions by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("JAVA") }
    var categoryMenu by remember { mutableStateOf(false) }
    var level by remember { mutableStateOf("BEGINNER") }
    var minutes by remember { mutableIntStateOf(60) }

    BackHandler(enabled = missions || details) {
        if (missions) missions = false else details = false
    }
    LaunchedEffect(state.selectedGoal?.id, state.assessment) {
        level = state.assessment?.currentLevel ?: "BEGINNER"
        minutes = state.assessment?.dailyMinutes ?: 60
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFF398BFF), secondary = Accent, background = Background,
        surface = CardColor, onBackground = Color.White, onSurface = Color.White
    )) {
        Surface(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing), color = Background) {
            if (missions && state.selectedGoal != null) {
                Column(Modifier.fillMaxSize()) {
                    TextButton(onClick = { missions = false }) { Text("Back to roadmap") }
                    MissionScreen(goalId = state.selectedGoal!!.id)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp),
                    contentPadding = PaddingValues(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(if (details) "Goal details" else "Your goals", style = MaterialTheme.typography.headlineMedium)
                                TextButton(onClick = onLogout) { Text("Logout") }
                            }
                            if (details) TextButton(onClick = { details = false }) { Text("Back to goals") }
                        }
                    }
                    if (state.loading || state.message != null) {
                        item {
                            if (state.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                            state.message?.let { Text(it, color = Accent) }
                        }
                    }
                    if (!details) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Create a goal", style = MaterialTheme.typography.titleLarge)
                                OutlinedTextField(
                                    value = title, onValueChange = { title = it.take(150) },
                                    label = { Text("Goal title") }, singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Box {
                                    OutlinedButton(onClick = { categoryMenu = true }) {
                                        Text("Category: " + category)
                                    }
                                    DropdownMenu(expanded = categoryMenu, onDismissRequest = { categoryMenu = false }) {
                                        listOf("JAVA", "DSA", "ANDROID").forEach { option ->
                                            DropdownMenuItem(
                                                text = { Text(option) },
                                                onClick = { category = option; categoryMenu = false }
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = description, onValueChange = { description = it.take(500) },
                                    label = { Text("What do you want to achieve?") },
                                    modifier = Modifier.fillMaxWidth(), minLines = 2
                                )
                                Button(
                                    onClick = {
                                        viewModel.createGoal(title.trim(), category, description.trim()) {
                                            title = ""
                                            description = ""
                                            details = true
                                        }
                                    },
                                    enabled = title.isNotBlank() && !state.loading,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Create goal") }
                            }
                        }
                        item {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("My goals", style = MaterialTheme.typography.titleLarge)
                                TextButton(onClick = viewModel::loadGoals, enabled = !state.loading) { Text("Refresh") }
                            }
                        }
                        if (state.goals.isEmpty() && !state.loading) {
                            item { Text("Create your first goal above.", color = Muted) }
                        }
                        items(state.goals, key = { it.id }) { goal ->
                            Card(
                                onClick = { viewModel.selectGoal(goal); details = true },
                                enabled = !state.loading,
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CardColor)
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleMedium)
                                    Text(goal.category, color = Accent)
                                    Text("Open goal", color = Muted)
                                }
                            }
                        }
                    } else {
                        state.selectedGoal?.let { goal ->
                            item {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Text(goal.title, style = MaterialTheme.typography.titleLarge)
                                    Text(goal.category, color = Accent)
                                    Text("Assessment", style = MaterialTheme.typography.titleLarge)
                                    Row(
                                        Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf("BEGINNER", "INTERMEDIATE", "ADVANCED").forEach { option ->
                                            FilterChip(selected = level == option, onClick = { level = option }, label = { Text(option) })
                                        }
                                    }
                                    Text("Daily available time: " + minutes + " minutes")
                                    Slider(
                                        value = minutes.toFloat(), onValueChange = { minutes = it.toInt() },
                                        valueRange = 15f..600f, steps = 38
                                    )
                                    Button(
                                        onClick = { viewModel.submitAssessment(level, minutes) },
                                        enabled = !state.loading, modifier = Modifier.fillMaxWidth()
                                    ) { Text("Save assessment") }
                                    OutlinedButton(
                                        onClick = viewModel::generateRoadmap,
                                        enabled = !state.loading && state.assessment != null,
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("Generate or open roadmap") }
                                    Button(
                                        onClick = { missions = true },
                                        enabled = !state.loading && state.roadmap != null,
                                        modifier = Modifier.fillMaxWidth()
                                    ) { Text("View missions") }
                                }
                            }
                            state.roadmap?.let { roadmap ->
                                item { Text(roadmap.title, style = MaterialTheme.typography.titleLarge) }
                                items(roadmap.items, key = { it.id }) { step ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = CardColor)
                                    ) {
                                        Column(Modifier.padding(16.dp)) {
                                            Text("Day " + step.dayNumber, color = Accent)
                                            Text(step.title, style = MaterialTheme.typography.titleMedium)
                                            Text(step.description, color = Muted)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
