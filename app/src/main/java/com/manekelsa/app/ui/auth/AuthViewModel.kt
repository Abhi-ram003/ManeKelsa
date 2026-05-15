package com.manekelsa.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manekelsa.app.data.AuthRepository
import com.manekelsa.app.model.UserRole
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository = AuthRepository()) : ViewModel() {
    fun register(
        name: String,
        email: String,
        password: String,
        phone: String,
        role: UserRole,
        onResult: (Result<UserRole>) -> Unit
    ) {
        viewModelScope.launch {
            runCatching {
                repository.register(name, email, password, phone, role)
                role
            }.also(onResult)
        }
    }

    fun login(email: String, password: String, selectedRole: UserRole, onResult: (Result<UserRole>) -> Unit) {
        viewModelScope.launch {
            runCatching {
                val uid = repository.login(email, password)
                runCatching { repository.saveRole(uid, selectedRole) }
                selectedRole
            }.also(onResult)
        }
    }

    fun googleLogin(idToken: String, selectedRole: UserRole, onResult: (Result<UserRole>) -> Unit) {
        viewModelScope.launch {
            runCatching {
                repository.signInWithGoogle(idToken, selectedRole)
                selectedRole
            }.also(onResult)
        }
    }
}
