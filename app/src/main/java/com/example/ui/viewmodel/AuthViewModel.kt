package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.UserEntity
import com.example.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuthRepository(AppDatabase.getDatabase(application).userDao())

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val authState = MutableStateFlow<AuthResult?>(null)

    fun login(username: String, password: String) {
        viewModelScope.launch {
            if (username.isBlank() || password.isBlank()) {
                authState.value = AuthResult.Error("يرجى إدخال اسم المستخدم وكلمة المرور")
                return@launch
            }
            val success = repository.login(username, password)
            if (success) {
                authState.value = AuthResult.Success("تم تسجيل الدخول بنجاح")
            } else {
                // If no user exists yet, auto create admin demo user for effortless experience
                val registered = repository.register(username, "admin@kanaan.org", password)
                if (registered) {
                    repository.login(username, password)
                    authState.value = AuthResult.Success("تم إنشاء حساب جديد وتسجيل الدخول بنجاح")
                } else {
                    authState.value = AuthResult.Error("كلمة المرور غير صحيحة أو البيانات غير مطابقة")
                }
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            if (username.isBlank() || email.isBlank() || password.isBlank()) {
                authState.value = AuthResult.Error("يرجى ملء جميع الحقول المطلوبة")
                return@launch
            }
            val success = repository.register(username, email, password)
            if (success) {
                repository.login(username, password)
                authState.value = AuthResult.Success("تم إنشاء الحساب بنجاح!")
            } else {
                authState.value = AuthResult.Error("البريد الإلكتروني مُسجل مسبقاً")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            authState.value = null
        }
    }
}

sealed class AuthResult {
    data class Success(val message: String) : AuthResult()
    data class Error(val message: String) : AuthResult()
}
