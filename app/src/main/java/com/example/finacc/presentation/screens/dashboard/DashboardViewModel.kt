package com.example.finacc.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finacc.data.entity.Transaction
import com.example.finacc.data.entity.TransactionType
import com.example.finacc.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val balance: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val recentTransactions: List<Transaction> = emptyList()
)

class DashboardViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            // Загружаем доходы
            repository.getTotalIncome().collect { income ->
                val inc = income ?: 0.0
                _uiState.update { it.copy(totalIncome = inc) }
                recalculateBalance()
            }
        }

        viewModelScope.launch {
            // Загружаем расходы
            repository.getTotalExpense().collect { expense ->
                val exp = expense ?: 0.0
                _uiState.update { it.copy(totalExpense = exp) }
                recalculateBalance()
            }
        }

        viewModelScope.launch {
            // Загружаем последние 5 транзакций
            repository.getAllTransactions().collect { transactions ->
                _uiState.update {
                    it.copy(recentTransactions = transactions.take(5))
                }
            }
        }
    }

    private fun recalculateBalance() {
        val current = _uiState.value
        _uiState.update {
            it.copy(balance = current.totalIncome - current.totalExpense)
        }
    }

    // Фабрика для создания ViewModel с параметрами
    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(repository) as T
        }
    }
}