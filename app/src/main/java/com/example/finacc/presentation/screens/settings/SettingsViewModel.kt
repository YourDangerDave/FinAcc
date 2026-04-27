package com.example.finacc.presentation.screens.settings

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.finacc.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val isDarkTheme: Boolean = false,
    val userEmail: String = "",
    val appVersion: String = "1.0.0"
)

class SettingsViewModel(
    application: Application,
    private val authRepository: AuthRepository
) : AndroidViewModel(application) {

    private val prefs: SharedPreferences =
        application.getSharedPreferences("finacc_settings", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        val isDark = prefs.getBoolean("dark_theme", false)
        val user = authRepository.getCurrentUser()

        _uiState.update {
            it.copy(
                isDarkTheme = isDark,
                userEmail = user?.email ?: "Неизвестно"
            )
        }
    }

    fun onThemeChanged(isDark: Boolean) {
        prefs.edit().putBoolean("dark_theme", isDark).apply()
        _uiState.update { it.copy(isDarkTheme = isDark) }
    }

    fun logout() {
        authRepository.logout()
    }

    class Factory(
        private val application: Application,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(application, authRepository) as T
        }
    }
}