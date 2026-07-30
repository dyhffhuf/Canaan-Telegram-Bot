package com.example.data.repository

import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AuthRepository(private val userDao: UserDao) {
    val currentUser: Flow<UserEntity?> = userDao.getCurrentUserFlow()

    suspend fun login(username: String, password: String): Boolean {
        val hash = hashPassword(password)
        val user = userDao.login(username.trim(), hash)
        if (user != null) {
            val token = UUID.randomUUID().toString()
            userDao.insertUser(user.copy(sessionToken = token))
            return true
        }
        return false
    }

    suspend fun register(username: String, email: String, password: String): Boolean {
        val existing = userDao.getUserByEmail(email.trim())
        if (existing != null) return false

        val newUser = UserEntity(
            username = username.trim(),
            email = email.trim(),
            passwordHash = hashPassword(password),
            sessionToken = UUID.randomUUID().toString(),
            role = "القيادة كنعان - المطور"
        )
        userDao.insertUser(newUser)
        return true
    }

    suspend fun logout() {
        userDao.clearUsers()
    }

    private fun hashPassword(password: String): String {
        return password.hashCode().toString()
    }
}
