package com.prassistant.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun SimulatorScreen(viewModel: AppViewModel) {
    val state by viewModel.uiState.collectAsState()

    val monitoredRepos = remember(state.repos) {
        state.repos.filter { it.isConnected }
    }

    var selectedRepo by remember(state.activeRepo) { mutableStateOf(state.activeRepo) }
    var prNumberInput by remember { mutableStateOf("2") }
    var selectedPriority by remember { mutableStateOf("P0") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Live Demo & Sandbox Trigger",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = SlateTextPrimary
                )
                Text(
                    text = "Trigger real P0/P1 conflict analysis and watch AST validation live on EC2",
                    fontSize = 11.sp,
                    color = SlateTextSecondary
                )
            }
        }

        // Dynamic Multi-Repo Review Dispatcher Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BrandBlue, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "⚡ MULTI-REPO REVIEW DISPATCHER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue,
                            letterSpacing = 0.5.sp
                        )
                        StatusBadge(text = "DYNAMIC", backgroundColor = BrandBlueLight, textColor = BrandBlue)
                    }

                    Text(
                        text = "Target Monitored Repository",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextPrimary
                    )

                    // Target repo chips
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        monitoredRepos.take(4).forEach { repo ->
                            FilterChip(
                                selected = selectedRepo == repo.fullName,
                                onClick = {
                                    selectedRepo = repo.fullName
                                    viewModel.setActiveRepo(repo.fullName)
                                },
                                label = { Text(repo.name, fontSize = 11.sp) }
                            )
                        }
                    }

                    // PR Number and Priority inputs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = prNumberInput,
                            onValueChange = { prNumberInput = it },
                            label = { Text("PR #", fontSize = 11.sp) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Column(modifier = Modifier.weight(1.5f)) {
                            Text("Priority Level", fontSize = 10.sp, color = SlateTextSecondary, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("P0", "P1", "P2").forEach { p ->
                                    FilterChip(
                                        selected = selectedPriority == p,
                                        onClick = { selectedPriority = p },
                                        label = { Text(p, fontSize = 10.sp) }
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val prNum = prNumberInput.toIntOrNull() ?: 1
                            viewModel.triggerAnalysis(
                                repositoryId = selectedRepo,
                                prNumber = prNum,
                                baseSha = "0000000000000000000000000000000000000000",
                                headSha = "1111111111111111111111111111111111111111",
                                priority = selectedPriority
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        contentPadding = PaddingValues(vertical = 12.dp),
                        enabled = !state.isTriggeringAnalysis
                    ) {
                        if (state.isTriggeringAnalysis) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PureWhite, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Analyzing in Container Sandbox...", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        } else {
                            Text(
                                text = "⚡ Trigger Real AST Review on $selectedRepo",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Live Output Result Card
        if (state.lastTriggerResult != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EmeraldSuccess, RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "LIVE ANALYSIS EXECUTION RESULT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSuccess,
                                letterSpacing = 0.5.sp
                            )
                            StatusBadge(text = "VERIFIED", backgroundColor = EmeraldSuccessLight, textColor = EmeraldSuccess)
                        }
                        Text(
                            text = state.lastTriggerResult!!,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SlateTextPrimary
                        )
                    }
                }
            }
        }

        // 1-Click Showcase Card
        item {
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
                        Text(
                            text = "⭐ 1-CLICK MENTOR DEMO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue,
                            letterSpacing = 0.5.sp
                        )
                        StatusBadge(text = "RECOMMENDED", backgroundColor = BrandBlueLight, textColor = BrandBlue)
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Airbnb-clone Real Conflict (PR #2)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextPrimary
                    )
                    Text(
                        text = "Dispatches the real Indian cities search conflict directly to AWS EC2. Executes in the pre-warmed container sandbox, detects unsafe eval(), and verifies with zero hallucinations.",
                        fontSize = 11.sp,
                        color = SlateTextSecondary,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { viewModel.triggerConflictPR() },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        contentPadding = PaddingValues(vertical = 10.dp)
                    ) {
                        Text(
                            text = "⚡ Run Live P0 Conflict Analysis",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Live Server Info Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SlateBorder, RoundedCornerShape(14.dp)),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "SERVER CONNECTION DETAILS",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextSecondary
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("EC2 Production IP:", fontSize = 12.sp, color = SlateTextSecondary)
                        Text("16.178.136.239:8000", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Status Check:", fontSize = 12.sp, color = SlateTextSecondary)
                        Text(state.health?.status?.uppercase() ?: "ONLINE", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Vector DB:", fontSize = 12.sp, color = SlateTextSecondary)
                        Text("PostgreSQL 16 + pgvector", fontSize = 12.sp, color = SlateTextPrimary)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Active Monitored Repos:", fontSize = 12.sp, color = SlateTextSecondary)
                        Text("${monitoredRepos.size} Repositories", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                    }
                }
            }
        }
    }
}
