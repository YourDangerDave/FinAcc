package com.example.finacc.di

import android.content.Context
import com.example.finacc.data.AppDatabase
import com.example.finacc.data.dao.TransactionDao
import com.example.finacc.domain.repository.AuthRepository
import com.example.finacc.domain.repository.TransactionRepository

class AppContainer(private val context: Context) {

    // БАЗА ДАННЫХ
    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    // DAO
    val transactionDao: TransactionDao by lazy {
        database.transactionDao()
    }

    // РЕПОЗИТОРИИ
    val transactionRepository: TransactionRepository by lazy {
        TransactionRepository(transactionDao)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(context)
    }

    var editingTransaction: com.example.finacc.data.entity.Transaction? = null
}