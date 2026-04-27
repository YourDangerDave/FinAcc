package com.example.finacc.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,        // сумма
    val category: String,      // категория
    val date: Date,            // дата
    val note: String = "",     // комментарий
    val type: TransactionType  // доход или расход
)

enum class TransactionType {
    INCOME, EXPENSE
}