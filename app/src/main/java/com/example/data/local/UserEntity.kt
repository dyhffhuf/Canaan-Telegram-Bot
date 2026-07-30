package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val username: String,
    val email: String,
    val passwordHash: String,
    val sessionToken: String = "",
    val role: String = "DEVELOPER",
    val createdAt: Long = System.currentTimeMillis()
)
