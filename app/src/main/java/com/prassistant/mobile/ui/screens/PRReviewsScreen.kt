package com.prassistant.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prassistant.mobile.domain.AnalysisRunItem
import com.prassistant.mobile.ui.theme.*

@Composable
fun PRReviewsScreen(viewModel: AppViewModel) {
    val state by viewModel.uiState.collectAsState()
    var runSearchQuery by remember { mutableStateOf("") }

    val monitoredRepos = remember(state.repos) {
        state.repos.filter { it.isConnected }.map { it.fullName }
    }

    val filteredRuns = remember(state.runs, state.runRepoFilter, runSearchQuery) {
        state.runs.filter { run ->
            val matchesRepo = state.runRepoFilter == "ALL" || run.repositoryId.equals(state.runRepoFilter, ignoreCase = true)
            val matchesSearch = runSearchQuery.isBlank() ||
                    run.prNumber.toString().contains(runSearchQuery) ||
                    run.repositoryId.contains(runSearchQuery, ignoreCase = true) ||
                    run.headSha.contains(runSearchQuery, ignoreCase = true) ||
                    run.status.contains(runSearchQuery, ignoreCase = true)
            matchesRepo && matchesSearch
        }
    }

    if (state.selectedRunDetail != null) {
        RunDetailView(
            detail = state.selectedRunDetail!!,
            onBack = { viewModel.clearSelectedRun() },
            onSubmitFeedback = { pr, event, cat, title ->
                viewModel.submitFeedback(pr, event, cat, title)
            }
        )
    } else {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateBackground)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Live PR Reviews & Evidence",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            color = SlateTextPrimary
                        )
                        Text(
                            text = "Zero-trust AST physical validation on AWS EC2",
                            fontSize = 11.sp,
                            color = SlateTextSecondary
                        )
                    }
                    IconButton(onClick = { viewModel.refreshAll() }) {
                        Icon(Icons.Default.Refresh, "Refresh", tint = BrandBlue)
                    }
                }
            }

            // Search Bar for Runs
            item {
                OutlinedTextField(
                    value = runSearchQuery,
                    onValueChange = { runSearchQuery = it },
                    placeholder = { Text("Search by PR #, repo, or SHA...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp), tint = SlateTextSecondary)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )
            }

            // Filter Chips by Monitored Repo
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = state.runRepoFilter == "ALL",
                        onClick = { viewModel.setRunRepoFilter("ALL") },
                        label = { Text("All (${state.runs.size})", fontSize = 11.sp) }
                    )
                    monitoredRepos.take(4).forEach { repoFullName ->
                        val shortName = repoFullName.substringAfterLast("/")
                        FilterChip(
                            selected = state.runRepoFilter == repoFullName,
                            onClick = { viewModel.setRunRepoFilter(repoFullName) },
                            label = { Text(shortName, fontSize = 11.sp) }
                        )
                    }
                }
            }

            if (state.actionMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = BrandBlueLight),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = state.actionMessage!!,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 12.sp,
                            color = BrandBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            if (filteredRuns.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No PR runs found matching criteria", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SlateTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Trigger an analysis from the Projects tab or Quick Trigger to generate live evidence.", fontSize = 11.sp, color = SlateTextSecondary)
                        }
                    }
                }
            } else {
                items(filteredRuns) { run ->
                    PRRunCard(run = run, onClick = { viewModel.inspectRun(run.id) })
                }
            }
        }
    }
}

@Composable
fun PRRunCard(run: AnalysisRunItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() },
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
                    PriorityBadge(run.priority)
                    Text(
                        text = "PR #${run.prNumber}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = SlateTextPrimary
                    )
                }
                val (statusBg, statusFg) = when (run.status.uppercase()) {
                    "COMPLETED" -> EmeraldSuccessLight to EmeraldSuccess
                    "FAILED", "STALE" -> RoseDangerLight to RoseDanger
                    else -> AmberWarningLight to AmberWarning
                }
                StatusBadge(
                    text = run.status,
                    backgroundColor = statusBg,
                    textColor = statusFg
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = run.repositoryId,
                fontSize = 12.sp,
                color = SlateTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SHA: ${run.headSha.take(8)}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = SlateTextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(
                        text = "${run.findingsCount} findings",
                        backgroundColor = if (run.findingsCount > 0) RoseDangerLight else SlateBackground,
                        textColor = if (run.findingsCount > 0) RoseDanger else SlateTextSecondary
                    )
                    if (run.testPassed != null) {
                        StatusBadge(
                            text = if (run.testPassed) "Sandbox ✓" else "Sandbox ✗",
                            backgroundColor = if (run.testPassed) EmeraldSuccessLight else RoseDangerLight,
                            textColor = if (run.testPassed) EmeraldSuccess else RoseDanger
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RunDetailView(
    detail: com.prassistant.mobile.domain.AnalysisRunDetail,
    onBack: () -> Unit,
    onSubmitFeedback: (Int, String, String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = SlateTextPrimary)
                }
                Text(
                    text = "Inspection: PR #${detail.prNumber}",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = SlateTextPrimary
                )
            }
        }

        // Summary Card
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        PriorityBadge(detail.priority)
                        StatusBadge(text = detail.status, backgroundColor = EmeraldSuccessLight, textColor = EmeraldSuccess)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = detail.summary ?: "Automated review completed with zero hallucination AST proof.",
                        fontSize = 12.sp,
                        color = SlateTextPrimary
                    )
                }
            }
        }

        // AST Verified Findings
        item {
            Text(
                text = "AST Verified Findings (${detail.findings.size})",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = SlateTextPrimary
            )
        }

        items(detail.findings) { finding ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (finding.severity == "CRITICAL") RoseDanger else SlateBorder, RoundedCornerShape(12.dp)),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(
                            text = "[${finding.category}] ${finding.severity}",
                            backgroundColor = if (finding.severity == "CRITICAL") RoseDangerLight else AmberWarningLight,
                            textColor = if (finding.severity == "CRITICAL") RoseDanger else AmberWarning
                        )
                        Text(
                            text = "Conf: ${(finding.confidence * 100).toInt()}%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = finding.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = SlateTextPrimary
                    )
                    Text(
                        text = finding.description,
                        fontSize = 12.sp,
                        color = SlateTextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "File: ${finding.filePath}:${finding.lineNumber ?: 0}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = BrandBlue
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSubmitFeedback(detail.prNumber, "approved", finding.category, finding.title) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccessLight),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text("👍 Validate (+0.15)", fontSize = 11.sp, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onSubmitFeedback(detail.prNumber, "dismissed", finding.category, finding.title) },
                            colors = ButtonDefaults.buttonColors(containerColor = RoseDangerLight),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            Text("👎 Dismiss (-0.25)", fontSize = 11.sp, color = RoseDanger, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
