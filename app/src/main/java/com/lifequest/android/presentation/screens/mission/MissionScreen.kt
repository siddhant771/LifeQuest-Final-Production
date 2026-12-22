
package com.lifequest.android.presentation.screens.mission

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

private val MissionBackground = Color(0xFF071426)
private val MissionCard = Color(0xFF10233D)
private val MissionBlue = Color(0xFF398BFF)
private val MissionLightBlue = Color(0xFF72B5FF)
private val MissionWhite = Color(0xFFF4F7FF)
private val MissionMuted = Color(0xFF9AADC6)

@Composable
fun MissionScreen(
    goalId: Long,
    viewModel: MissionViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    var selectedMissionId by remember {
        mutableStateOf<Long?>(null)
    }
    var proofText by remember { mutableStateOf("") }
    var proofUrl by remember { mutableStateOf("") }
    var confirmSubmission by remember { mutableStateOf(false) }

    LaunchedEffect(goalId) {
        viewModel.load(goalId)
    }

    LaunchedEffect(state.message) {
        if (state.message == "Proof submitted for review") {
            selectedMissionId = null
            proofText = ""
            proofUrl = ""
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MissionBackground
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "LIFEQUEST",
                            color = MissionLightBlue,
                            style = MaterialTheme.typography.labelLarge
                        )
                        Text(
                            "Your Missions",
                            color = MissionWhite,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            "Complete tasks and earn experience.",
                            color = MissionMuted
                        )
                    }

                    TextButton(
                        onClick = { viewModel.load(goalId) },
                        enabled = !state.loading
                    ) {
                        Text("Refresh")
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MissionCard
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text(
                            "TOTAL EXPERIENCE",
                            color = MissionLightBlue,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            "${state.totalXp} XP",
                            color = MissionWhite,
                            style = MaterialTheme.typography.headlineLarge
                        )
                        Text(
                            "XP is awarded after mission approval.",
                            color = MissionMuted
                        )
                        val completed = state.missions.count { it.status == "APPROVED" }
                        Text("$completed of ${state.missions.size} missions approved", color = MissionMuted)
                        if (state.missions.isNotEmpty()) {
                            LinearProgressIndicator(
                                progress = { completed.toFloat() / state.missions.size },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (state.missions.isEmpty() && !state.loading) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MissionCard
                        )
                    ) {
                        Text(
                            "No missions found. Generate a roadmap for this goal first.",
                            color = MissionMuted,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }

            items(state.missions) { mission ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MissionCard
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Text(
                            "DAY ${mission.dayNumber}",
                            color = MissionLightBlue,
                            style = MaterialTheme.typography.labelMedium
                        )

                        Text(
                            mission.title,
                            color = MissionWhite,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Text(
                            mission.description,
                            color = MissionMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Reward",
                                color = MissionMuted
                            )
                            Text(
                                "${mission.xpReward} XP",
                                color = MissionLightBlue
                            )
                        }

                        MissionStatus(mission.status)

                        if (mission.status == "REJECTED" || mission.status == "APPROVED") {
                            mission.reviewerNote?.let { note ->
                                Text(
                                    "Reviewer feedback: $note",
                                    color = Color(0xFFFFA0A0)
                                )
                            }
                        }

                        if (mission.status == "PENDING_REVIEW") {
                            Text(
                                "Your proof is waiting for approval.",
                                color = MissionLightBlue
                            )
                        }

                        if (mission.status == "APPROVED") {
                            Text(
                                "Mission completed! XP awarded.",
                                color = Color(0xFF65D6A0)
                            )
                        }

                        if (
                            mission.status == "NOT_STARTED" ||
                            mission.status == "REJECTED"
                        ) {
                            OutlinedButton(
                                onClick = {
                                    selectedMissionId = mission.missionId
                                    proofText = ""
                                    proofUrl = ""
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (mission.status == "REJECTED")
                                        "Resubmit Proof"
                                    else
                                        "Submit Proof"
                                )
                            }
                        }
                    }
                }
            }

            item {
                if (selectedMissionId != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MissionCard
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Submit Mission Proof",
                                color = MissionWhite,
                                style = MaterialTheme.typography.titleLarge
                            )

                            Text(
                                "Explain what you completed.",
                                color = MissionMuted
                            )

                            OutlinedTextField(
                                value = proofText,
                                onValueChange = { proofText = it.take(1000) },
                                label = {
                                    Text("Your work / explanation")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )

                            OutlinedTextField(
                                value = proofUrl,
                                onValueChange = { proofUrl = it.take(500) },
                                label = {
                                    Text("Proof link (optional)")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Button(
                                onClick = { confirmSubmission = true },
                                enabled = !state.loading &&
                                        proofText.isNotBlank(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Submit for Review")
                            }

                            OutlinedButton(
                                onClick = {
                                    selectedMissionId = null
                                    proofText = ""
                                    proofUrl = ""
                                },
                                enabled = !state.loading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }

            item {
                state.message?.let {
                    Text(
                        it,
                        color = MissionLightBlue
                    )
                }

                if (state.loading) {
                    CircularProgressIndicator(
                        color = MissionBlue
                    )
                }
            }
        }
    }
    if (confirmSubmission) {
        AlertDialog(
            onDismissRequest = { confirmSubmission = false },
            title = { Text("Submit proof?") },
            text = { Text("Your proof will be sent for review.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmSubmission = false
                    selectedMissionId?.let { viewModel.submitProof(goalId, it, proofText.trim(), proofUrl.trim()) }
                }) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { confirmSubmission = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun MissionStatus(status: String) {
    val (label, color) = when (status) {
        "APPROVED" -> "APPROVED" to Color(0xFF65D6A0)
        "PENDING_REVIEW" -> "PENDING REVIEW" to Color(0xFFFFC66D)
        "REJECTED" -> "REJECTED" to Color(0xFFFF8585)
        else -> "NOT STARTED" to MissionMuted
    }

    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            label,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 7.dp
            )
        )
    }
}
