package com.example.vonic.data.remote.api

import com.example.vonic.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface VonicApiService {

    // ─── Auth ─────────────────────────────────────────────────────────────
    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<LoginData>>

    @POST("api/auth/logout")
    suspend fun logout(
        @Header("Authorization") token: String
    ): Response<ApiResponse<Unit>>

    // ─── Polls ────────────────────────────────────────────────────────────
    @GET("api/polls")
    suspend fun getPolls(
        @Header("Authorization") token: String,
        @Query("status") status: String? = null,   // "active" | "closed" | "upcoming"
        @Query("page")   page: Int = 1
    ): Response<ApiResponse<List<PollDto>>>

    @GET("api/polls/{id}")
    suspend fun getPollDetail(
        @Header("Authorization") token: String,
        @Path("id") pollId: Int
    ): Response<ApiResponse<PollDto>>

    // ─── Vote ─────────────────────────────────────────────────────────────
    @POST("api/votes")
    suspend fun submitVote(
        @Header("Authorization") token: String,
        @Body request: VoteRequest
    ): Response<ApiResponse<Unit>>

    // ─── History ──────────────────────────────────────────────────────────
    @GET("api/votes/history")
    suspend fun getVoteHistory(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1
    ): Response<ApiResponse<List<VoteHistoryDto>>>

    // ─── Notifications ────────────────────────────────────────────────────
    @GET("api/notifications")
    suspend fun getNotifications(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<NotificationDto>>>

    @PATCH("api/notifications/{id}/read")
    suspend fun markNotificationRead(
        @Header("Authorization") token: String,
        @Path("id") notificationId: Int
    ): Response<ApiResponse<Unit>>

    // ─── Profile ──────────────────────────────────────────────────────────
    @GET("api/user/profile")
    suspend fun getUserProfile(
        @Header("Authorization") token: String
    ): Response<ApiResponse<UserDto>>
}
