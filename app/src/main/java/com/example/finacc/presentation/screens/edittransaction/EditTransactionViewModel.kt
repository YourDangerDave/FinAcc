package com.example.finacc.presentation.screens.edittransaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.finacc.data.entity.Transaction
import com.example.finacc.data.entity.TransactionType
import com.example.finacc.domain.repository.TransactionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Date

data class EditTransactionUiState(
    val transactionId: Long = 0,
    val amount: String = "",
    val selectedCategory: String = "",
    val selectedDate: Date = Date(),
    val note: String = "",
    val isIncome: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class EditTransactionViewModel(
    private val repository: TransactionRepository,
    private val transaction: Transaction
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditTransactionUiState())
    val uiState: StateFlow<EditTransactionUiState> = _uiState.asStateFlow()

    init {
        _uiState.update {
            it.copy(
                transactionId = transaction.id,
                amount = transaction.amount.toString(),
                selectedCategory = transaction.category,
                selectedDate = transaction.date,
                note = transaction.note,
                isIncome = transaction.type == TransactionType.INCOME
            )
        }
    }

    fun onAmountChange(amount: String) {
        if (amount.isEmpty() || amount.matches(Regex("^\\d*\\.?\\d{0,2}$"))) {
            _uiState.update { it.copy(amount = amount, errorMessage = null) }
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onDateChange(date: Date) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onNoteChange(note: String) {
        _uiState.update { it.copy(note = note) }
    }

    fun onTypeChange(isIncome: Boolean) {
        _uiState.update {
            it.copy(
                isIncome = isIncome,
                selectedCategory = if (isIncome) "💰 Зарплата" else "🍔 Еда"
            )
        }
    }

    fun updateTransaction() {
        val state = _uiState.value

        val amount = state.amount.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            _uiState.update { it.copy(errorMessage = "Введите корректную сумму") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val updatedTransaction = Transaction(
                    id = state.transactionId,
                    amount = amount,
                    category = state.selectedCategory,
                    date = state.selectedDate,
                    note = state.note,
                    type = if (state.isIncome) TransactionType.INCOME else TransactionType.EXPENSE
                )

                repository.update(updatedTransaction)
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Ошибка обновления: ${e.message}"
                    )
                }
            }
        }
    }

    class Factory(
        private val repository: TransactionRepository,
        private val transaction: Transaction
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditTransactionViewModel(repository, transaction) as T
        }
    }
}