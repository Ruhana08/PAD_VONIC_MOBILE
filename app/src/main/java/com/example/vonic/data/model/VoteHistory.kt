package com.example.vonic.data.model

data class VoteHistory(
    val id: Int,
    val pollId: Int,
    val pollTitle: String,
    val votedAt: String,
    val selectedCandidates: List<Candidate>,
    val status: String,       // "selesai" | "berlangsung"
    val totalParticipants: Int,
    val destination: String?  // khusus piknik/destinasi
)
