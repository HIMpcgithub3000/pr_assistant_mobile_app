package com.prassistant.mobile.data

import com.prassistant.mobile.domain.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.*
import java.util.concurrent.TimeUnit

interface PRAssistantApi {

    @GET("/health")
    suspend fun getHealth(): HealthResponse

    @GET("/api/v1/queues")
    suspend fun getQueues(): QueueResponse

    @GET("/api/v1/github/repos")
    suspend fun getRepositories(): ReposResponse

    @GET("/api/v1/runs")
    suspend fun getRuns(@Query("limit") limit: Int = 20): List<AnalysisRunItem>

    @GET("/api/v1/runs/{id}")
    suspend fun getRunDetail(@Path("id") id: String): AnalysisRunDetail

    @GET("/api/v1/merge-queue/{owner}/{repo}")
    suspend fun getMergeTrain(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): MergeTrainResponse

    @POST("/api/v1/merge-queue/enqueue")
    suspend fun enqueueMergeCandidate(@Body body: EnqueueRequest): MergeCandidateItem

    @POST("/api/v1/merge-queue/simulate")
    suspend fun simulateMergeCandidate(@Body body: SimulateRequest): Map<String, Any>

    @POST("/api/v1/feedback")
    suspend fun submitFeedback(@Body body: FeedbackRequest): FeedbackResponse

    @POST("/api/v1/trigger")
    suspend fun triggerAnalysis(@Body body: TriggerRequest): Map<String, Any>

    @POST("/api/v1/repos/connect")
    suspend fun connectRepository(@Body body: ConnectRepoRequest): ConnectRepoResponse

    @POST("/api/v1/github/token")
    suspend fun updateToken(@Body body: TokenRequest): TokenResponse

    @GET("/api/v1/github/repos/{owner}/{repo}/pulls")
    suspend fun getRepoPulls(
        @Path("owner") owner: String,
        @Path("repo") repo: String
    ): RepoPullsResponse

    companion object {
        const val DEFAULT_BASE_URL = "http://16.178.136.239:8000/"

        fun create(baseUrl: String = DEFAULT_BASE_URL): PRAssistantApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PRAssistantApi::class.java)
        }
    }
}
