package com.prassistant.mobile.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import com.prassistant.mobile.domain.PullRequestItem
import com.prassistant.mobile.domain.RepositoryItem
import com.prassistant.mobile.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectsScreen(viewModel: AppViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showTeamDropdown by remember { mutableStateOf(false) }

    // Dialog input states
    var newRepoInput by remember { mutableStateOf("") }
    var tokenInput by remember { mutableStateOf("") }

    val filteredRepos = remember(state.repos, state.repoSearchQuery, state.filterConnectedOnly) {
        state.repos.filter { repo ->
            val matchesQuery = state.repoSearchQuery.isBlank() ||
                    repo.fullName.contains(state.repoSearchQuery, ignoreCase = true) ||
                    repo.name.contains(state.repoSearchQuery, ignoreCase = true)
            val matchesFilter = !state.filterConnectedOnly || repo.isConnected
            matchesQuery && matchesFilter
        }
    }

    val connectedCount = remember(state.repos) {
        state.repos.count { it.isConnected }
    }

    // Add Repository Dialog
    if (state.showAddRepoDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowAddRepoDialog(false) },
            title = {
                Text(
                    text = "Connect New Repository",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = SlateTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Enter any GitHub repository (format: owner/repo) to start continuous AI monitoring.",
                        fontSize = 12.sp,
                        color = SlateTextSecondary
                    )
                    OutlinedTextField(
                        value = newRepoInput,
                        onValueChange = { newRepoInput = it },
                        label = { Text("Repository Full Name", fontSize = 12.sp) },
                        placeholder = { Text("e.g. HIMpcgithub3000/codeshift", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )

                    // Quick suggestions from available repos
                    val suggestions = state.repos.filter { !it.isConnected }.take(3)
                    if (suggestions.isNotEmpty()) {
                        Text("Suggested from your GitHub:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SlateTextSecondary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            suggestions.forEach { s ->
                                SuggestionChip(
                                    onClick = { newRepoInput = s.fullName },
                                    label = { Text(s.name, fontSize = 10.sp) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newRepoInput.isNotBlank()) {
                            viewModel.connectRepository(newRepoInput)
                            newRepoInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !state.isEnrollingRepo && newRepoInput.isNotBlank()
                ) {
                    if (state.isEnrollingRepo) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PureWhite, strokeWidth = 2.dp)
                    } else {
                        Text("Connect & Monitor", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setShowAddRepoDialog(false) }) {
                    Text("Cancel", fontSize = 12.sp)
                }
            }
        )
    }

    // GitHub PAT Token Dialog
    if (state.showTokenDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.setShowTokenDialog(false) },
            title = {
                Text(
                    text = "Update GitHub Token",
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp,
                    color = SlateTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Connect a Personal Access Token (classic `ghp_...` or fine-grained `github_pat_...`) with `repo` permissions to sync private repositories and webhook deliveries.",
                        fontSize = 12.sp,
                        color = SlateTextSecondary
                    )
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = { tokenInput = it },
                        label = { Text("GitHub Token (PAT)", fontSize = 12.sp) },
                        placeholder = { Text("ghp_...", fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (tokenInput.isNotBlank()) {
                            viewModel.updateGithubToken(tokenInput)
                            tokenInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !state.isUpdatingToken && tokenInput.isNotBlank()
                ) {
                    if (state.isUpdatingToken) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = PureWhite, strokeWidth = 2.dp)
                    } else {
                        Text("Validate & Connect", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.setShowTokenDialog(false) }) {
                    Text("Cancel", fontSize = 12.sp)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Enterprise Team Switcher & Workspace
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SlateBorder, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ENTERPRISE WORKSPACE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlue,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Acme Corp • Global Engineering",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = SlateTextPrimary
                            )
                        }
                        Box {
                            OutlinedButton(
                                onClick = { showTeamDropdown = true },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Switch Team",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            DropdownMenu(
                                expanded = showTeamDropdown,
                                onDismissRequest = { showTeamDropdown = false }
                            ) {
                                state.availableTeams.forEach { team ->
                                    DropdownMenuItem(
                                        text = { Text(team, fontSize = 12.sp) },
                                        onClick = {
                                            viewModel.selectTeam(team)
                                            showTeamDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(SlateBackground)
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldSuccess)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Enrolled Team: ",
                                    fontSize = 12.sp,
                                    color = SlateTextSecondary
                                )
                                Text(
                                    text = state.selectedTeam,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateTextPrimary
                                )
                            }
                            Text(
                                text = "${connectedCount} Monitored",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldSuccess
                            )
                        }
                    }
                }
            }
        }

        // Action Message Pill
        if (state.actionMessage != null) {
            item {
                val isError = state.actionMessage!!.startsWith("❌") || state.actionMessage!!.contains("failed", ignoreCase = true)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isError) RoseDangerLight else BrandBlueLight
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = state.actionMessage!!,
                        modifier = Modifier.padding(12.dp),
                        fontSize = 12.sp,
                        color = if (isError) RoseDanger else BrandBlue,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Live Trigger Execution Result Card directly visible in Projects
        if (state.lastTriggerResult != null) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EmeraldSuccess, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "LATEST AST VERIFICATION RESULT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldSuccess
                        )
                        Text(
                            text = state.lastTriggerResult!!,
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            color = SlateTextPrimary,
                            maxLines = 6
                        )
                    }
                }
            }
        }

        // 2. Metrics Grid (Kafka Partitions & Headroom)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricCard(
                    title = "Cluster Headroom",
                    value = "${state.queues?.clusterHeadroom ?: 9} Idle",
                    subtitle = "10 Max Capacity",
                    badgeColor = EmeraldSuccess,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "P0 Hotfix Lag",
                    value = "${state.queues?.priorityTopics?.get("pr-p0-hotfix") ?: 0}",
                    subtitle = "Zero Queue Wait",
                    badgeColor = RoseDanger,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 3. Action Bar: Add Repo & Update Token Buttons
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.setShowAddRepoDialog(true) },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Connect Repo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { viewModel.setShowTokenDialog(true) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, modifier = Modifier.size(16.dp), tint = SlateTextPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("GitHub PAT", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SlateTextPrimary)
                }
            }
        }

        // 4. Search & Filter Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = state.repoSearchQuery,
                    onValueChange = { viewModel.setRepoSearchQuery(it) },
                    placeholder = { Text("Search ${state.repos.size} repositories...", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp), tint = SlateTextSecondary)
                    },
                    trailingIcon = {
                        if (state.repoSearchQuery.isNotBlank()) {
                            IconButton(onClick = { viewModel.setRepoSearchQuery("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !state.filterConnectedOnly,
                            onClick = { viewModel.setFilterConnectedOnly(false) },
                            label = { Text("All (${state.repos.size})", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = state.filterConnectedOnly,
                            onClick = { viewModel.setFilterConnectedOnly(true) },
                            label = { Text("Monitored (${connectedCount})", fontSize = 11.sp) }
                        )
                    }

                    IconButton(onClick = { viewModel.refreshAll() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh",
                            tint = BrandBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // 5. Dynamic Repositories List
        items(filteredRepos, key = { it.fullName }) { repo ->
            val isExpanded = state.expandedRepoPulls == repo.fullName
            val pulls = state.repoPullsMap[repo.fullName] ?: emptyList()
            val isActive = state.activeRepo == repo.fullName

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isActive) 1.5.dp else 1.dp,
                        color = if (isActive) BrandBlue else (if (repo.isConnected) EmeraldSuccess else SlateBorder),
                        shape = RoundedCornerShape(14.dp)
                    ),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = repo.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SlateTextPrimary
                                )
                                if (isActive) {
                                    StatusBadge(text = "ACTIVE", backgroundColor = BrandBlueLight, textColor = BrandBlue)
                                }
                            }
                            Text(
                                text = repo.fullName,
                                fontSize = 11.sp,
                                color = SlateTextSecondary,
                                fontFamily = FontFamily.Monospace
                            )
                        }

                        if (repo.isConnected) {
                            StatusBadge(
                                text = "MONITORED",
                                backgroundColor = EmeraldSuccessLight,
                                textColor = EmeraldSuccess
                            )
                        } else {
                            StatusBadge(
                                text = "AVAILABLE",
                                backgroundColor = SlateBackground,
                                textColor = SlateTextSecondary
                            )
                        }
                    }

                    // Run details & stats if available
                    if (repo.isConnected) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (repo.latestRun != null) {
                                    PriorityBadge(repo.latestRun.priority ?: "P2")
                                    Text(
                                        text = "PR #${repo.latestRun.prNumber} • ${repo.latestRun.headSha?.take(8) ?: "HEAD"}",
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = SlateTextPrimary
                                    )
                                } else {
                                    Text(
                                        text = "${repo.totalRuns} Historical Runs",
                                        fontSize = 11.sp,
                                        color = SlateTextSecondary
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (!isActive) {
                                    TextButton(
                                        onClick = { viewModel.setActiveRepo(repo.fullName) },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text("Set Active", fontSize = 11.sp, color = BrandBlue, fontWeight = FontWeight.Bold)
                                    }
                                }
                                OutlinedButton(
                                    onClick = { viewModel.toggleRepoPulls(repo.fullName) },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(if (isExpanded) "Hide PRs" else "Live PRs", fontSize = 11.sp)
                                    Icon(
                                        if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // 1-Click Connect Button for Available Repo
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.connectRepository(repo.fullName) },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("⚡ Connect & Monitor This Repo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Expanded Live PRs List
                    if (isExpanded) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Divider(color = SlateBorder, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "LIVE PULL REQUESTS (${pulls.size})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandBlue,
                            letterSpacing = 0.5.sp
                        )

                        if (pulls.isEmpty()) {
                            Text(
                                text = "No open or recent PRs detected on GitHub for this repo.",
                                fontSize = 11.sp,
                                color = SlateTextSecondary,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Column(
                                modifier = Modifier.padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pulls.forEach { pr ->
                                    val prKey = "${repo.fullName}#${pr.number}"
                                    PullRequestCard(
                                        repo = repo.fullName,
                                        pr = pr,
                                        isAnalyzing = state.isTriggeringAnalysis && state.triggeringPrKey == prKey,
                                        isAnyAnalyzing = state.isTriggeringAnalysis,
                                        onAnalyze = { priority ->
                                            viewModel.triggerAnalysis(
                                                repositoryId = repo.fullName,
                                                prNumber = pr.number,
                                                baseSha = pr.baseSha ?: "0000000000000000000000000000000000000000",
                                                headSha = pr.headSha ?: "1111111111111111111111111111111111111111",
                                                priority = priority
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PullRequestCard(
    repo: String,
    pr: PullRequestItem,
    isAnalyzing: Boolean = false,
    isAnyAnalyzing: Boolean = false,
    onAnalyze: (priority: String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SlateBorder, RoundedCornerShape(10.dp)),
        colors = CardDefaults.cardColors(containerColor = SlateBackground),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PR #${pr.number} • ${pr.title}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = SlateTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                StatusBadge(
                    text = pr.state.uppercase(),
                    backgroundColor = if (pr.state == "open") EmeraldSuccessLight else SlateBackground,
                    textColor = if (pr.state == "open") EmeraldSuccess else SlateTextSecondary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${pr.headRef ?: "head"} → ${pr.baseRef ?: "main"} • SHA: ${pr.headSha?.take(7) ?: "HEAD"}",
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                color = SlateTextSecondary
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { onAnalyze("P0") },
                enabled = !isAnyAnalyzing,
                colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isAnalyzing) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), color = PureWhite, strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Running AST & Sandbox Verification...", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("⚡ Run AI PR Review & AST Verification", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
