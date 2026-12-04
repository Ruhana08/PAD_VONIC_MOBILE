package com.example.vonic.data.model

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,          // "pemilih" / "admin"
    val nip: String?,
    val unit: String?,
    val isVerified: Boolean,
    val token: String?
)
