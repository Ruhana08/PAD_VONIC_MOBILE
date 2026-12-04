package com.example.vonic.data.model

data class Notification(
    val id: Int,
    val title: String,
    val message: String,
    val isRead: Boolean,
    val createdAt: String
)
