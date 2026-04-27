package com.example.finacc.presentation.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finacc.data.entity.TransactionType
import com.example.finacc.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class StatisticsUiState(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val balance: Double = 0.0,
    val expenseByCategory: List<Pair<String, Double>> = emptyList(),
    val incomeByCategory: List<Pair<String, Double>> = emptyList(),
    val selectedPeriod: String = "Месяц",
    val isLoading: Boolean = true
)

class StatisticsViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        loadStatistics()
    }

    fun onPeriodChange(period: String) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadStatistics()
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
        }

        // сбор всех данных через combine
        viewModelScope.launch {
            combine(
                repository.getTotalIncome(),
                repository.getTotalExpense(),
                repository.getCategorySums(TransactionType.EXPENSE),
                repository.getCategorySums(TransactionType.INCOME)
            ) { income, expense, expenseSums, incomeSums ->
                val inc = income ?: 0.0
                val exp = expense ?: 0.0

                StatisticsUiState(
                    totalIncome = inc,
                    totalExpense = exp,
                    balance = inc - exp,
                    expenseByCategory = expenseSums.map { it.category to it.total },
                    incomeByCategory = incomeSums.map { it.category to it.total },
                    selectedPeriod = _uiState.value.selectedPeriod,
                    isLoading = false
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatisticsViewModel(repository) as T
        }
    }
}