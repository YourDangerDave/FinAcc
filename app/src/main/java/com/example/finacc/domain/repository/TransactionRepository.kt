package com.example.finacc.domain.repository

import com.example.finacc.data.dao.TransactionDao
import com.example.finacc.data.entity.Transaction
import com.example.finacc.data.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Date

class TransactionRepository(private val dao: TransactionDao) {

    fun getAllTransactions(): Flow<List<Transaction>> = dao.getAllTransactions()

    fun getTransactionsBetweenDates(start: Date, end: Date): Flow<List<Transaction>> =
        dao.getTransactionsBetweenDates(start, end)

    fun getTotalIncome(): Flow<Double?> = dao.getTotalByType(TransactionType.INCOME)

    fun getTotalExpense(): Flow<Double?> = dao.getTotalByType(TransactionType.EXPENSE)

    fun getCategorySums(type: TransactionType): Flow<List<TransactionDao.CategorySum>> =
        dao.getSumGroupedByCategory(type)

    suspend fun insert(transaction: Transaction) = dao.insert(transaction)

    suspend fun update(transaction: Transaction) = dao.update(transaction)

    suspend fun delete(transaction: Transaction) = dao.delete(transaction)
}