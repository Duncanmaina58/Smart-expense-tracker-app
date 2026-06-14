package com.Smart.expensetracker.data.repository

import com.Smart.expensetracker.data.local.dao.UserDao
import com.Smart.expensetracker.data.local.entity.User
import com.Smart.expensetracker.data.preferences.UserPreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

sealed class AuthResult {
    data class Success(val user: User) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

@Singleton
class AuthRepository @Inject constructor(
    private val userDao: UserDao,
    private val userPreferences: UserPreferences
) {
    val isLoggedIn: Flow<Boolean> = userPreferences.isLoggedIn
    val currentUserId: Flow<Int> = userPreferences.userId
    val currentUserName: Flow<String> = userPreferences.userName

    suspend fun register(name: String, email: String, password: String): AuthResult {
        val existing = userDao.getUserByEmail(email)
        if (existing != null) return AuthResult.Error("Email already registered")
        val userId = userDao.insertUser(User(name = name, email = email, password = password))
        userPreferences.saveUser(userId.toInt(), name)
        return AuthResult.Success(User(id = userId.toInt(), name = name, email = email, password = password))
    }

    suspend fun login(email: String, password: String): AuthResult {
        val user = userDao.login(email, password)
            ?: return AuthResult.Error("Invalid email or password")
        userPreferences.saveUser(user.id, user.name)
        return AuthResult.Success(user)
    }

    suspend fun logout() = userPreferences.clearUser()
}