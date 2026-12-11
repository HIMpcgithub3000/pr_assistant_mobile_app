package com.prassistant.mobile.domain

import com.google.gson.annotations.SerializedName

data class HealthResponse(
    val status: String,
    val env: String,
    val services: Map<String, String>?
)

data class QueueResponse(
    val status: String,
    val broker: String,
    @SerializedName("priority_topics") val priorityTopics: Map<String, Int>?,
    @SerializedName("priority_queues") val priorityQueues: Map<String, Int>?,
    @SerializedName("cluster_headroom") val clusterHeadroom: Any?,
    @SerializedName("active_workers") val activeWorkers: Int
)

data class ReposResponse(
    @SerializedName("total_count") val totalCount: Int,
    @SerializedName("connected_count") val connectedCount: Int,
    val repositories: List<RepositoryItem>
)

data class RepositoryItem(
    val name: String,
    @SerializedName("full_name") val fullName: String,
    @SerializedName("is_connected") val isConnected: Boolean,
    @SerializedName("total_runs") val totalRuns: Int = 0,
    @SerializedName("latest_run") val latestRun: LatestRunSummary? = null
)

data class LatestRunSummary(
    val id: String?,
    val status: String?,
    @SerializedName("pr_number") val prNumber: Int?,
    @SerializedName("head_sha") val headSha: String?,
    val priority: String?
)

data class AnalysisRunItem(
    val id: String,
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("pr_number") val prNumber: Int,
    @SerializedName("head_sha") val headSha: String,
    val priority: String,
    val status: String,
    @SerializedName("findings_count") val findingsCount: Int = 0,
    @SerializedName("test_passed") val testPassed: Boolean? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AnalysisRunDetail(
    val id: String,
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("pr_number") val prNumber: Int,
    @SerializedName("head_sha") val headSha: String,
    val priority: String,
    val status: String,
    val summary: String?,
    val findings: List<FindingDetail> = emptyList(),
    @SerializedName("test_evidence") val testEvidence: List<TestEvidenceDetail> = emptyList()
)

data class FindingDetail(
    @SerializedName("file_path") val filePath: String,
    @SerializedName("line_number") val lineNumber: Int?,
    val category: String,
    val severity: String,
    val title: String,
    val description: String,
    val verified: Boolean = true,
    val confidence: Double = 0.8
)

data class TestEvidenceDetail(
    @SerializedName("test_suite") val testSuite: String,
    val passed: Boolean,
    @SerializedName("exit_code") val exitCode: Int,
    val stdout: String?
)

data class MergeTrainResponse(
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("total_queued") val totalQueued: Int,
    val candidates: List<MergeCandidateItem> = emptyList()
)

data class MergeCandidateItem(
    val id: String,
    @SerializedName("pr_number") val prNumber: Int,
    @SerializedName("head_sha") val headSha: String,
    @SerializedName("queue_position") val queuePosition: Int,
    val status: String,
    @SerializedName("latest_speculation") val latestSpeculation: SpeculationSummary? = null
)

data class SpeculationSummary(
    @SerializedName("speculative_sha") val speculativeSha: String?,
    val mergeable: Boolean,
    @SerializedName("tests_passed") val testsPassed: Boolean,
    @SerializedName("conflict_files") val conflictFiles: List<String>?,
    @SerializedName("exit_code") val exitCode: Int
)

data class EnqueueRequest(
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("pr_number") val prNumber: Int,
    @SerializedName("head_sha") val headSha: String,
    @SerializedName("target_branch") val targetBranch: String = "main"
)

data class SimulateRequest(
    @SerializedName("candidate_id") val candidateId: String,
    @SerializedName("base_target_sha") val baseTargetSha: String = "main_head_sha",
    @SerializedName("mock_conflict") val mockConflict: Boolean = false
)

data class FeedbackRequest(
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("pr_number") val prNumber: Int,
    @SerializedName("reviewer_handle") val reviewerHandle: String,
    @SerializedName("event_type") val eventType: String,
    @SerializedName("finding_category") val findingCategory: String?,
    @SerializedName("rule_or_title") val ruleOrTitle: String?,
    @SerializedName("feedback_text") val feedbackText: String?
)

data class FeedbackResponse(
    val id: String,
    val status: String,
    @SerializedName("weight_delta") val weightDelta: Double,
    @SerializedName("net_historical_calibration") val netHistoricalCalibration: Double
)

data class TriggerRequest(
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("pr_number") val prNumber: Int,
    @SerializedName("base_sha") val baseSha: String,
    @SerializedName("head_sha") val headSha: String,
    val priority: String = "P0",
    @SerializedName("clone_url") val cloneUrl: String? = null,
    @SerializedName("changed_files") val changedFiles: List<String>? = null
)

data class ConnectRepoRequest(
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("target_branch") val targetBranch: String = "main"
)

data class ConnectRepoResponse(
    val status: String,
    @SerializedName("repository_id") val repositoryId: String,
    @SerializedName("is_connected") val isConnected: Boolean,
    val message: String
)

data class TokenRequest(
    val token: String
)

data class TokenResponse(
    val status: String,
    val user: Map<String, Any>? = null
)

data class PullRequestItem(
    val number: Int,
    val title: String,
    val state: String,
    @SerializedName("html_url") val htmlUrl: String? = null,
    @SerializedName("head_sha") val headSha: String? = null,
    @SerializedName("base_sha") val baseSha: String? = null,
    @SerializedName("head_ref") val headRef: String? = null,
    @SerializedName("base_ref") val baseRef: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    val user: String? = null
)

data class RepoPullsResponse(
    val repository: String,
    val pulls: List<PullRequestItem> = emptyList()
)
