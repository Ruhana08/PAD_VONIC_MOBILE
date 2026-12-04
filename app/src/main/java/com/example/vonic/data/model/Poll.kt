package com.example.vonic.data.model

data class Poll(
    val id: Int,
    val title: String,
    val description: String,
    val type: String,          // "single" | "multiple"
    val status: String,        // "active" | "closed" | "upcoming"
    val startDate: String,
    val endDate: String,
    val totalParticipants: Int,
    val hasVoted: Boolean,
    val candidates: List<Candidate>
)

data class Candidate(
    val id: Int,
    val pollId: Int,
    val name: String,
    val description: String?,
    val imageUrl: String?,
    val voteCount: Int
)
