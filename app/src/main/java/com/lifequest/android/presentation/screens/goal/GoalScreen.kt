
package com.lifequest.android.presentation.screens.goal

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lifequest.android.presentation.screens.mission.MissionScreen

@Composable
fun GoalScreen(
    viewModel: GoalViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var showMissions by remember { mutableStateOf(false) }

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("JAVA") }
    var description by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("BEGINNER") }
    var minutes by remember { mutableIntStateOf(60) }

    // Show MissionScreen or GoalScreen
    if (showMissions) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            Button(
                onClick = {
                    showMissions = false
                }
            ) {
                Text("Back to Goals")
            }

            state.selectedGoal?.let { goal ->
                MissionScreen(goalId = goal.id)
            }
        }

    } else {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // SECTION 1: Create Goal
            item {
                Text(
                    "Create Your Goal",
                    style = MaterialTheme.typography.headlineMedium
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Goal title") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Category")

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
                    onValueChange = { description = it },
                    label = { Text("What do you want to achieve?") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.createGoal(title, category, description)
                    },
                    enabled = title.isNotBlank() && !state.loading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Create Goal")
                }

                HorizontalDivider()

                Text(
                    "My Goals",
                    style = MaterialTheme.typography.titleLarge
                )
            }

            // SECTION 2: Display all goals
            items(state.goals) { goal ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        viewModel.selectGoal(goal)
                    }
                ) {
                    Column(
                        Modifier.padding(16.dp)
                    ) {
                        Text(
                            goal.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(goal.category)
                        Text("Tap to select")
                    }
                }
            }

            // SECTION 3: Assessment
            item {
                state.selectedGoal?.let { goal ->

                    HorizontalDivider()

                    Text(
                        "Assessment: ${goal.title}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text("Your current level")

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "BEGINNER",
                            "INTERMEDIATE",
                            "ADVANCED"
                        ).forEach { option ->

                            FilterChip(
                                selected = level == option,
                                onClick = { level = option },
                                label = { Text(option) }
                            )
                        }
                    }

                    Text("Daily available time: $minutes minutes")

                    Slider(
                        value = minutes.toFloat(),
                        onValueChange = {
                            minutes = it.toInt()
                        },
                        valueRange = 15f..240f,
                        steps = 14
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
                        onClick = {
                            viewModel.generateRoadmap()
                        },
                        enabled = !state.loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Generate Roadmap")
                    }

                    OutlinedButton(
                        onClick = {
                            viewModel.openRoadmap()
                        },
                        enabled = !state.loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Existing Roadmap")
                    }

                    // Open Missions
                    Button(
                        onClick = {
                            showMissions = true
                        },
                        enabled = !state.loading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Missions")
                    }
                }
            }

            // SECTION 4: Display Roadmap
            item {
                state.roadmap?.let { roadmap ->

                    HorizontalDivider()

                    Text(
                        roadmap.title,
                        style = MaterialTheme.typography.headlineSmall
                    )

                    roadmap.items.forEach { mission ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Column(
                                Modifier.padding(14.dp)
                            ) {
                                Text(
                                    "Day ${mission.dayNumber}: ${mission.title}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(mission.description)
                            }
                        }
                    }
                }

                state.message?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (state.loading) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
