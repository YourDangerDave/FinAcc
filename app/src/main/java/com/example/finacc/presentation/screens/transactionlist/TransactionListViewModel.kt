package com.example.finacc.presentation.screens.transactionlist


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finacc.data.entity.Transaction
import com.example.finacc.data.entity.TransactionType
import com.example.finacc.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*

data class TransactionListUiState(
    val transactions: List<Transaction> = emptyList(),
    val allTransactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val filterType: String = "Все",
    val filterPeriod: String = "Всё время",
    val isLoading: Boolean = false
)

class TransactionListViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionListUiState())
    val uiState: StateFlow<TransactionListUiState> = _uiState.asStateFlow()

    init {
        loadTransactions()
    }

    private fun loadTransactions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.getAllTransactions().collect { transactions ->
                _uiState.update {
                    it.copy(
                        allTransactions = transactions,
                        isLoading = false
                    )
                }
                applyFilters()
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilters()
    }

    fun onFilterTypeChange(type: String) {
        _uiState.update { it.copy(filterType = type) }
        applyFilters()
    }

    fun onFilterPeriodChange(period: String) {
        _uiState.update { it.copy(filterPeriod = period) }
        applyFilters()
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.delete(transaction)
        }
    }

    private fun applyFilters() {
        val state = _uiState.value
        var filtered = state.allTransactions

        // фильтр по типу
        filtered = when (state.filterType) {
            "Доходы" -> filtered.filter { it.type == TransactionType.INCOME }
            "Расходы" -> filtered.filter { it.type == TransactionType.EXPENSE }
            else -> filtered
        }

        // фильтр по периоду
        val calendar = Calendar.getInstance()
        val now = Date()

        filtered = when (state.filterPeriod) {
            "Неделя" -> {
                calendar.time = now
                calendar.add(Calendar.DAY_OF_YEAR, -7)
                filtered.filter { it.date.after(calendar.time) }
            }
            "Месяц" -> {
                calendar.time = now
                calendar.add(Calendar.MONTH, -1)
                filtered.filter { it.date.after(calendar.time) }
            }
            "Год" -> {
                calendar.time = now
                calendar.add(Calendar.YEAR, -1)
                filtered.filter { it.date.after(calendar.time) }
            }
            else -> filtered
        }

        // поиск по комментарию
        if (state.searchQuery.isNotBlank()) {
            filtered = filtered.filter {
                it.note.contains(state.searchQuery, ignoreCase = true) ||
                        it.category.contains(state.searchQuery, ignoreCase = true)
            }
        }

        _uiState.update { it.copy(transactions = filtered) }
    }

    class Factory(private val repository: TransactionRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TransactionListViewModel(repository) as T
        }
    }
}