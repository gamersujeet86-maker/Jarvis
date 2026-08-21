package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val messageType: String = "TEXT", // TEXT, CODE, DIAGNOSTIC, CALCULATION, CIPHER, PROTOCOL
    val payload: String? = null // Optional extra JSON/data for interactive display
)
