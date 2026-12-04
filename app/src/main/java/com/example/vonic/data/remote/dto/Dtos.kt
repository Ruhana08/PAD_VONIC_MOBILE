package com.example.vonic.data.remote.dto

import com.google.gson.annotations.SerializedName

// =========================================
// Generic API Wrapper
// =========================================
data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("data")    val data: T?
)

// =========================================
// Auth
// =========================================
data class LoginRequest(
    @SerializedName("email")    val email: String,
    @SerializedName("password") val password: String
)

data class LoginData(
    @SerializedName("token")  val token: String,
    @SerializedName("user")   val user: UserDto
)

data class UserDto(
    @SerializedName("id")          val id: Int,
    @SerializedName("name")        val name: String,
    @SerializedName("email")       val email: String,
    @SerializedName("role")        val role: String,
    @SerializedName("nip")         val nip: String?,
    @SerializedName("unit")        val unit: String?,
    @SerializedName("is_verified") val isVerified: Boolean
)

// =========================================
// Poll & Candidate
// =========================================
data class PollDto(
    @SerializedName("id")                 val id: Int,
    @SerializedName("title")             val title: String,
    @SerializedName("description")       val description: String,
    @SerializedName("type")              val type: String,
    @SerializedName("status")            val status: String,
    @SerializedName("start_date")        val startDate: String,
    @SerializedName("end_date")          val endDate: String,
    @SerializedName("total_participants") val totalParticipants: Int,
    @SerializedName("has_voted")         val hasVoted: Boolean,
    @SerializedName("candidates")        val candidates: List<CandidateDto>
)

data class CandidateDto(
    @SerializedName("id")          val id: Int,
    @SerializedName("poll_id")     val pollId: Int,
    @SerializedName("name")        val name: String,
    @SerializedName("description") val description: String?,
    @SerializedName("image_url")   val imageUrl: String?,
    @SerializedName("vote_count")  val voteCount: Int
)

// =========================================
// Vote
// =========================================
data class VoteRequest(
    @SerializedName("poll_id")      val pollId: Int,
    @SerializedName("candidate_ids") val candidateIds: List<Int>
)

// =========================================
// History
// =========================================
data class VoteHistoryDto(
    @SerializedName("id")                 val id: Int,
    @SerializedName("poll_id")           val pollId: Int,
    @SerializedName("poll_title")        val pollTitle: String,
    @SerializedName("voted_at")          val votedAt: String,
    @SerializedName("selected_candidates") val selectedCandidates: List<CandidateDto>,
    @SerializedName("status")            val status: String,
    @SerializedName("total_participants") val totalParticipants: Int,
    @SerializedName("destination")       val destination: String?
)

// =========================================
// Notification
// =========================================
data class NotificationDto(
    @SerializedName("id")         val id: Int,
    @SerializedName("title")      val title: String,
    @SerializedName("message")    val message: String,
    @SerializedName("is_read")    val isRead: Boolean,
    @SerializedName("created_at") val createdAt: String
)
