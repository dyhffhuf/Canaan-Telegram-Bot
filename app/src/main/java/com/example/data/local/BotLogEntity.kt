package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bot_logs")
data class BotLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val botId: Long,
    val level: String, // INFO, SUCCESS, WARN, ERROR, SYSTEM
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
