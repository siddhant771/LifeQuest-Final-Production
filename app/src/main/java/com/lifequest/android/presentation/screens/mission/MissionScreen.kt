
package com.lifequest.android.presentation.screens.mission

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun MissionScreen(
    goalId: Long,
    viewModel: MissionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var selectedMissionId by remember { mutableStateOf<Long?>(null) }
    var proofText by remember { mutableStateOf("") }
    var proofUrl by remember { mutableStateOf("") }

    LaunchedEffect(goalId) {
        viewModel.load(goalId)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                "Your Missions",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                "Total XP: ${state.totalXp}",
                style = MaterialTheme.typography.titleLarge
            )

            HorizontalDivider()
        }

        items(state.missions) { mission ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Day ${mission.dayNumber}: ${mission.title}",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(mission.description)
                    Text("Status: ${mission.status}")
                    Text("Reward: ${mission.xpReward} XP")

                    if (mission.status == "REJECTED") {
                        mission.reviewerNote?.let {
                            Text("Reviewer note: $it")
                        }
                    }

                    if (mission.status == "NOT_STARTED" ||
                        mission.status == "REJECTED") {

                        OutlinedButton(
                            onClick = {
                                selectedMissionId = mission.missionId
                                proofText = ""
                                proofUrl = ""
                            }
                        ) {
                            Text("Submit Proof")
                        }
                    }
                }
            }
        }

        item {
            if (selectedMissionId != null) {
                HorizontalDivider()

                Text(
                    "Submit Mission Proof",
                    style = MaterialTheme.typography.titleLarge
                )

                OutlinedTextField(
                    value = proofText,
                    onValueChange = { proofText = it },
                    label = { Text("Explain what you completed") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                OutlinedTextField(
                    value = proofUrl,
                    onValueChange = { proofUrl = it },
                    label = { Text("Proof link (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        viewModel.submitProof(
                            goalId,
                            selectedMissionId!!,
                            proofText,
                            proofUrl
                        )
                        selectedMissionId = null
                    },
                    enabled = !state.loading && proofText.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit for Review")
                }

                OutlinedButton(
                    onClick = { selectedMissionId = null },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }

            state.message?.let {
                org.w3c.dom.Text(
                    it,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (state.loading) {
                CircularProgressIndicator()
            }
        }
    }
}
