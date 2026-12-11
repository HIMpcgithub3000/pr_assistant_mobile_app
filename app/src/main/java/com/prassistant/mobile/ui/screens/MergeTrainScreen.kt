package com.prassistant.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prassistant.mobile.ui.theme.*

@Composable
fun MergeTrainScreen(viewModel: AppViewModel) {
    val state by viewModel.uiState.collectAsState()
    var inputPr by remember { mutableStateOf("3") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Speculative Merge Train",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = SlateTextPrimary
                    )
                    Text(
                        text = "Simulates Multi-PR States Before Landing on Main",
                        fontSize = 11.sp,
                        color = SlateTextSecondary
                    )
                }
                IconButton(onClick = { viewModel.refreshAll() }) {
                    Icon(Icons.Default.Refresh, "Refresh", tint = BrandBlue)
                }
            }
        }

        // Monitored Repository Selector
        item {
            val monitored = state.repos.filter { it.isConnected }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "TARGET REPOSITORY (ACTIVE: ${state.activeRepo})",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandBlue,
                    letterSpacing = 0.5.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    monitored.take(4).forEach { repo ->
                        FilterChip(
                            selected = state.activeRepo == repo.fullName,
                            onClick = { viewModel.setActiveRepo(repo.fullName) },
                            label = { Text(repo.name, fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Enqueue Candidate Action Box
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SlateBorder, RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "ENQUEUE PR CANDIDATE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = BrandBlue,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = inputPr,
                            onValueChange = { inputPr = it },
                            label = { Text("PR #", fontSize = 11.sp) },
                            modifier = Modifier.width(90.dp),
                            shape = RoundedCornerShape(8.dp)
                        )
                        Button(
                            onClick = {
                                val prNum = inputPr.toIntOrNull() ?: 3
                                viewModel.enqueueCandidate(prNum, "head_sha_${prNum}_" + System.currentTimeMillis().toString().takeLast(6))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("+ Add to Train", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Active Merge Train Candidates
        val candidates = state.mergeTrain?.candidates ?: emptyList()
        item {
            Text(
                text = "Train Queue (${candidates.size} Candidates)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SlateTextPrimary
            )
        }

        if (candidates.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Merge train is idle. Enqueue a PR candidate above or trigger a GitHub merge_group event.",
                        modifier = Modifier.padding(16.dp),
                        fontSize = 12.sp,
                        color = SlateTextSecondary
                    )
                }
            }
        } else {
            items(candidates) { candidate ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SlateBorder, RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadge(
                                    text = "POS #${candidate.queuePosition}",
                                    backgroundColor = BrandBlueLight,
                                    textColor = BrandBlue
                                )
                                Text(
                                    text = "PR #${candidate.prNumber}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateTextPrimary
                                )
                            }
                            StatusBadge(
                                text = candidate.status,
                                backgroundColor = when (candidate.status) {
                                    "VERIFIED" -> EmeraldSuccessLight
                                    "REJECTED" -> RoseDangerLight
                                    else -> AmberWarningLight
                                },
                                textColor = when (candidate.status) {
                                    "VERIFIED" -> EmeraldSuccess
                                    "REJECTED" -> RoseDanger
                                    else -> AmberWarning
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SHA: ${candidate.headSha.take(10)}...",
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            color = SlateTextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.simulateCandidate(candidate.id, false) },
                                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("⚡ Sandbox Test", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { viewModel.simulateCandidate(candidate.id, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoseDangerLight),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                Text("⚠️ Conflict", fontSize = 11.sp, color = RoseDanger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
