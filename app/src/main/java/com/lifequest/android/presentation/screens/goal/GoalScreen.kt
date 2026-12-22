
package com.lifequest.android.presentation.screens.goal

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifequest.android.presentation.screens.mission.MissionScreen

private val NavyBackground = Color(0xFF071426)
private val NavyCard = Color(0xFF10233D)
private val BluePrimary = Color(0xFF398BFF)
private val BlueLight = Color(0xFF72B5FF)
private val TextWhite = Color(0xFFF4F7FF)
private val TextMuted = Color(0xFF9AADC6)

@Composable
fun GoalScreen(
    onLogout: () -> Unit,
    viewModel: GoalViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var showMissions by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("JAVA") }
    var description by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("BEGINNER") }
    var minutes by remember { mutableIntStateOf(60) }

    BackHandler(enabled = showMissions) { showMissions = false }
    LaunchedEffect(state.selectedGoal?.id, state.assessment) {
        level = state.assessment?.currentLevel ?: "BEGINNER"
        minutes = state.assessment?.dailyMinutes ?: 60
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = BluePrimary,
            secondary = BlueLight,
            background = NavyBackground,
            surface = NavyCard,
            onBackground = TextWhite,
            onSurface = TextWhite,
            onPrimary = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
            color = NavyBackground
        ) {
            if (showMissions) {
                val goalId = state.selectedGoal?.id

                Column(Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(
                            onClick = { showMissions = false }
                        ) {
                            Text("← Back to Goals")
                        }

                        TextButton(onClick = onLogout) {
                            Text("Logout", color = Color(0xFFFF7777))
                        }
                    }

                    if (goalId != null) {
                        MissionScreen(goalId = goalId)
                    } else {
                        Text(
                            "Select a goal first.",
                            color = TextWhite,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    contentPadding = PaddingValues(vertical = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "LIFEQUEST",
                                    color = BlueLight,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Text(
                                    "Your Journey",
                                    color = TextWhite,
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Text(
                                    "Build better habits, one mission at a time.",
                                    color = TextMuted
                                )
                            }

                            TextButton(onClick = onLogout) {
                                Text("Logout", color = Color(0xFFFF7777))
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = NavyCard
                            ),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(Modifier.padding(18.dp)) {
                                Text(
                                    "YOUR NEXT STEP",
                                    color = BlueLight,
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    "Small progress is still progress.",
                                    color = TextWhite,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    "Choose a goal and create your personal roadmap.",
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    item {
                        SectionTitle("Create Your Goal")

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it.take(150) },
                            label = { Text("Goal title") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text("Choose category", color = TextMuted)

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("JAVA", "DSA", "ANDROID").forEach { option ->
                                FilterChip(
                                    selected = category == option,
                                    onClick = { category = option },
                                    label = { Text(option) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it.take(500) },
                            label = { Text("What do you want to achieve?") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2
                        )

                        Button(
                            onClick = {
                                viewModel.createGoal(
                                    title.trim(),
                                    category,
                                    description.trim()
                                )
                            },
                            enabled = title.isNotBlank() && !state.loading,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Create Goal")
                        }
                    }

                    item {
                        SectionTitle("My Goals")
                    }

                    if (state.goals.isEmpty()) {
                        item {
                            Text(
                                "No goals yet. Create your first goal above.",
                                color = TextMuted
                            )
                        }
                    }

                    items(state.goals) { goal ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { viewModel.selectGoal(goal) },
                            colors = CardDefaults.cardColors(
                                containerColor = if (
                                    state.selectedGoal?.id == goal.id
                                ) Color(0xFF193B65) else NavyCard
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(
                                    goal.title,
                                    color = TextWhite,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    goal.category,
                                    color = BlueLight
                                )
                                Text(
                                    if (state.selectedGoal?.id == goal.id)
                                        "Selected"
                                    else "Tap to select",
                                    color = TextMuted
                                )
                            }
                        }
                    }

                    item {
                        state.selectedGoal?.let { goal ->
                            HorizontalDivider(color = Color(0xFF29415F))

                            SectionTitle("Assess Your Level")

                            Text(
                                "Goal: ${goal.title}",
                                color = BlueLight
                            )

                            Text("Current level", color = TextMuted)

                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                listOf(
                                    "BEGINNER",
                                    "INTERMEDIATE",
                                    "ADVANCED"
                                ).forEach { option ->
                                    FilterChip(
                                        selected = level == option,
                                        onClick = { level = option },
                                        label = {
                                            Text(
                                                when (option) {
                                                    "INTERMEDIATE" -> "INTERMEDIATE"
                                                    else -> option
                                                }
                                            )
                                        }
                                    )
                                }
                            }

                            Text(
                                "Daily available time: $minutes minutes",
                                color = TextWhite
                            )

                            Slider(
                                value = minutes.toFloat(),
                                onValueChange = {
                                    minutes = it.toInt()
                                },
                                valueRange = 15f..600f,
                                steps = 38
                            )

                            Button(
                                onClick = {
                                    viewModel.submitAssessment(level, minutes)
                                },
                                enabled = !state.loading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Assessment")
                            }

                            Button(
                                onClick = viewModel::generateRoadmap,
                                enabled = !state.loading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Generate Roadmap")
                            }

                            OutlinedButton(
                                onClick = viewModel::openRoadmap,
                                enabled = !state.loading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("View Existing Roadmap")
                            }

                            Button(
                                onClick = { showMissions = true },
                                enabled = !state.loading && state.roadmap != null,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("View Missions →")
                            }
                        }
                    }

                    item {
                        state.roadmap?.let { roadmap ->
                            HorizontalDivider(color = Color(0xFF29415F))

                            SectionTitle(roadmap.title)

                            roadmap.items.forEach { mission ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = NavyCard
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(
                                            "DAY ${mission.dayNumber}",
                                            color = BlueLight,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        Text(
                                            mission.title,
                                            color = TextWhite,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            mission.description,
                                            color = TextMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        state.message?.let {
                            Text(
                                it,
                                color = BlueLight
                            )
                        }

                        if (state.loading) {
                            CircularProgressIndicator(
                                color = BluePrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        title,
        color = TextWhite,
        style = MaterialTheme.typography.titleLarge
    )
}
