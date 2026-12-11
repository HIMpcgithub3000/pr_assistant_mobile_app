package com.prassistant.mobile.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prassistant.mobile.data.PRAssistantApi
import com.prassistant.mobile.domain.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class Screen(val route: String, val title: String) {
    object Projects : Screen("projects", "Projects")
    object PRReviews : Screen("reviews", "PR Reviews")
    object MergeTrain : Screen("merge_train", "Merge Train")
    object Simulator : Screen("simulator", "Quick Trigger")
}

data class UiState(
    val isLoading: Boolean = false,
    val selectedTeam: String = "Platform & DevOps Core",
    val availableTeams: List<String> = listOf("Platform & DevOps Core", "Core Infrastructure", "Payment Services", "Frontend Squad"),
    val activeRepo: String = "HIMpcgithub3000/Airbnb-clone",
    val health: HealthResponse? = null,
    val queues: QueueResponse? = null,
    val repos: List<RepositoryItem> = emptyList(),
    val runs: List<AnalysisRunItem> = emptyList(),
    val selectedRunDetail: AnalysisRunDetail? = null,
    val mergeTrain: MergeTrainResponse? = null,
    val actionMessage: String? = null,
    val repoSearchQuery: String = "",
    val filterConnectedOnly: Boolean = false,
    val repoPullsMap: Map<String, List<PullRequestItem>> = emptyMap(),
    val expandedRepoPulls: String? = null,
    val showAddRepoDialog: Boolean = false,
    val showTokenDialog: Boolean = false,
    val isEnrollingRepo: Boolean = false,
    val isUpdatingToken: Boolean = false,
    val isTriggeringAnalysis: Boolean = false,
    val triggeringPrKey: String? = null,
    val lastTriggerResult: String? = null,
    val runRepoFilter: String = "ALL"
)

class AppViewModel(
    private val api: PRAssistantApi = PRAssistantApi.create()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        refreshAll()
    }

    fun selectTeam(teamName: String) {
        _uiState.value = _uiState.value.copy(selectedTeam = teamName)
    }

    fun setRepoSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(repoSearchQuery = query)
    }

    fun setFilterConnectedOnly(connectedOnly: Boolean) {
        _uiState.value = _uiState.value.copy(filterConnectedOnly = connectedOnly)
    }

    fun setRunRepoFilter(repo: String) {
        _uiState.value = _uiState.value.copy(runRepoFilter = repo)
    }

    fun setShowAddRepoDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showAddRepoDialog = show)
    }

    fun setShowTokenDialog(show: Boolean) {
        _uiState.value = _uiState.value.copy(showTokenDialog = show)
    }

    fun setActiveRepo(repoFullName: String) {
        _uiState.value = _uiState.value.copy(activeRepo = repoFullName)
        // Refresh merge train for the new active repo
        viewModelScope.launch {
            val parts = repoFullName.split("/")
            if (parts.size == 2) {
                val train = runCatching { api.getMergeTrain(parts[0], parts[1]) }.getOrNull()
                _uiState.value = _uiState.value.copy(mergeTrain = train)
            }
        }
    }

    fun toggleRepoPulls(repoFullName: String) {
        if (_uiState.value.expandedRepoPulls == repoFullName) {
            _uiState.value = _uiState.value.copy(expandedRepoPulls = null)
            return
        }
        _uiState.value = _uiState.value.copy(expandedRepoPulls = repoFullName)
        val parts = repoFullName.split("/")
        if (parts.size == 2) {
            viewModelScope.launch {
                try {
                    val pullsRes = api.getRepoPulls(parts[0], parts[1])
                    val updatedMap = _uiState.value.repoPullsMap.toMutableMap()
                    updatedMap[repoFullName] = pullsRes.pulls
                    _uiState.value = _uiState.value.copy(repoPullsMap = updatedMap)
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(actionMessage = "Failed to fetch PRs: ${e.localizedMessage}")
                }
            }
        }
    }

    fun connectRepository(repoFullName: String) {
        val trimmed = repoFullName.trim()
        if (!trimmed.contains("/")) {
            _uiState.value = _uiState.value.copy(actionMessage = "Please enter repository in format 'owner/repo'")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isEnrollingRepo = true, actionMessage = null)
            try {
                val res = api.connectRepository(ConnectRepoRequest(repositoryId = trimmed))
                _uiState.value = _uiState.value.copy(
                    isEnrollingRepo = false,
                    showAddRepoDialog = false,
                    actionMessage = "Successfully connected $trimmed! Monitored in real-time."
                )
                setActiveRepo(trimmed)
                refreshAll()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isEnrollingRepo = false,
                    actionMessage = "Connection failed: ${e.localizedMessage}"
                )
            }
        }
    }

    fun updateGithubToken(token: String) {
        val trimmed = token.trim()
        if (!trimmed.startsWith("ghp_") && !trimmed.startsWith("github_pat_")) {
            _uiState.value = _uiState.value.copy(actionMessage = "Token must start with ghp_ or github_pat_")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUpdatingToken = true, actionMessage = null)
            try {
                val res = api.updateToken(TokenRequest(token = trimmed))
                val userLogin = (res.user?.get("login") as? String) ?: "authenticated"
                _uiState.value = _uiState.value.copy(
                    isUpdatingToken = false,
                    showTokenDialog = false,
                    actionMessage = "GitHub token updated successfully for @$userLogin!"
                )
                refreshAll()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isUpdatingToken = false,
                    actionMessage = "Token error: ${e.localizedMessage}"
                )
            }
        }
    }

    fun triggerAnalysis(
        repositoryId: String,
        prNumber: Int,
        baseSha: String,
        headSha: String,
        priority: String = "P0"
    ) {
        val prKey = "$repositoryId#$prNumber"
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isTriggeringAnalysis = true,
                triggeringPrKey = prKey,
                actionMessage = "Running zero-trust checkout & AST verification for $repositoryId PR #$prNumber...",
                lastTriggerResult = null
            )
            try {
                val repoCloneUrl = if (repositoryId.contains("/")) "https://github.com/$repositoryId.git" else null
                val res = api.triggerAnalysis(
                    TriggerRequest(
                        repositoryId = repositoryId,
                        prNumber = prNumber,
                        baseSha = baseSha.ifBlank { "0000000000000000000000000000000000000000" },
                        headSha = headSha.ifBlank { "1111111111111111111111111111111111111111" },
                        priority = priority,
                        cloneUrl = repoCloneUrl
                    )
                )
                val status = res["status"] as? String ?: "COMPLETED"
                val validatedCount = (res["validated_findings"] as? Number)?.toInt() ?: 0
                val summary = res["summary"] as? String ?: "Analysis finished."
                _uiState.value = _uiState.value.copy(
                    isTriggeringAnalysis = false,
                    triggeringPrKey = null,
                    lastTriggerResult = "Repository: $repositoryId (PR #$prNumber)\nStatus: $status | Validated Findings: $validatedCount\n$summary",
                    actionMessage = "✅ $repositoryId PR #$prNumber verified: $status ($validatedCount validated findings)"
                )
                refreshAll()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isTriggeringAnalysis = false,
                    triggeringPrKey = null,
                    actionMessage = "❌ Analysis failed for PR #$prNumber: ${e.localizedMessage}"
                )
            }
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, actionMessage = null)
            try {
                val health = runCatching { api.getHealth() }.getOrNull()
                val queues = runCatching { api.getQueues() }.getOrNull()
                val reposRes = runCatching { api.getRepositories() }.getOrNull()
                val runs = runCatching { api.getRuns(30) }.getOrDefault(emptyList())
                val mergeTrain = runCatching {
                    val parts = _uiState.value.activeRepo.split("/")
                    if (parts.size == 2) api.getMergeTrain(parts[0], parts[1]) else null
                }.getOrNull()

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    health = health,
                    queues = queues,
                    repos = reposRes?.repositories ?: emptyList(),
                    runs = runs,
                    mergeTrain = mergeTrain
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    actionMessage = "Network error: ${e.localizedMessage}"
                )
            }
        }
    }

    fun inspectRun(runId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val detail = api.getRunDetail(runId)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    selectedRunDetail = detail
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    actionMessage = "Failed to load details: ${e.localizedMessage}"
                )
            }
        }
    }

    fun clearSelectedRun() {
        _uiState.value = _uiState.value.copy(selectedRunDetail = null)
    }

    fun submitFeedback(prNumber: Int, eventType: String, category: String, title: String) {
        viewModelScope.launch {
            try {
                val res = api.submitFeedback(
                    FeedbackRequest(
                        repositoryId = _uiState.value.activeRepo,
                        prNumber = prNumber,
                        reviewerHandle = "lead_dev_mobile",
                        eventType = eventType,
                        findingCategory = category,
                        ruleOrTitle = title,
                        feedbackText = "Calibrated from Android Studio Mobile App"
                    )
                )
                val sign = if (res.weightDelta > 0) "+" else ""
                _uiState.value = _uiState.value.copy(
                    actionMessage = "Feedback logged ($eventType): delta $sign${res.weightDelta}. Net: ${res.netHistoricalCalibration}"
                )
                refreshAll()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(actionMessage = "Feedback failed: ${e.localizedMessage}")
            }
        }
    }

    fun enqueueCandidate(prNumber: Int, headSha: String) {
        viewModelScope.launch {
            try {
                api.enqueueMergeCandidate(
                    EnqueueRequest(
                        repositoryId = _uiState.value.activeRepo,
                        prNumber = prNumber,
                        headSha = headSha
                    )
                )
                _uiState.value = _uiState.value.copy(actionMessage = "Enqueued PR #$prNumber into Speculative Merge Train!")
                refreshAll()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(actionMessage = "Enqueue failed: ${e.localizedMessage}")
            }
        }
    }

    fun simulateCandidate(candidateId: String, mockConflict: Boolean) {
        viewModelScope.launch {
            try {
                val res = api.simulateMergeCandidate(
                    SimulateRequest(candidateId = candidateId, mockConflict = mockConflict)
                )
                val status = res["status"] ?: "COMPLETED"
                _uiState.value = _uiState.value.copy(
                    actionMessage = "Simulation finished: $status (conflict: $mockConflict)"
                )
                refreshAll()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(actionMessage = "Simulation error: ${e.localizedMessage}")
            }
        }
    }

    fun triggerConflictPR() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, actionMessage = null)
            try {
                api.triggerAnalysis(
                    TriggerRequest(
                        repositoryId = _uiState.value.activeRepo,
                        prNumber = 2,
                        baseSha = "28b8d6563bc40af0658f3f9e7b5cdcdcd5cf3573",
                        headSha = "4679557b1d7e015f14fdabcbbc0d1c3e50b6e53c",
                        priority = "P0"
                    )
                )
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    actionMessage = "Dispatched real P0 conflict analysis! Processing in pre-warmed sandbox..."
                )
                refreshAll()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    actionMessage = "Trigger failed: ${e.localizedMessage}"
                )
            }
        }
    }
}
