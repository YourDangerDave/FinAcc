package com.example.finacc.domain.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.finacc.domain.model.User

class AuthRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("finacc_auth", Context.MODE_PRIVATE)

    fun register(email: String, password: String): Result<User> {
        val savedEmail = prefs.getString("email", null)
        if (savedEmail != null) {
            return Result.failure(Exception("Пользователь уже существует"))
        }

        prefs.edit()
            .putString("email", email)
            .putString("password", password)
            .putBoolean("is_logged_in", true)
            .apply()

        return Result.success(User(email))
    }

    fun login(email: String, password: String): Result<User> {
        val savedEmail = prefs.getString("email", null)
        val savedPassword = prefs.getString("password", null)

        if (savedEmail == email && savedPassword == password) {
            prefs.edit().putBoolean("is_logged_in", true).apply()
            return Result.success(User(email))
        }
        return Result.failure(Exception("Неверный email или пароль"))
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean("is_logged_in", false)
    }

    fun logout() {
        prefs.edit().clear().apply()
    }

    fun getCurrentUser(): User? {
        val email = prefs.getString("email", null) ?: return null
        return User(email)
    }
}