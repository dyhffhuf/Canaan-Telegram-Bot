package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bots")
data class BotEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val botToken: String,
    val language: String, // Python, Node.js, PHP, Go, Java, Rust, C#, Ruby, Bash
    val status: String, // RUNNING, STOPPED, BUILDING, ERROR
    val cpuUsage: Int = 0, // percentage
    val ramUsage: Int = 0, // MB
    val uptimeSeconds: Long = 0,
    val scriptCode: String = "",
    val fileName: String = "main.py",
    val repoUrl: String = "",
    val autoRestart: Boolean = true,
    val detectedDependencies: String = "",
    val envVars: String = "{}",
    val createdAt: Long = System.currentTimeMillis()
)
