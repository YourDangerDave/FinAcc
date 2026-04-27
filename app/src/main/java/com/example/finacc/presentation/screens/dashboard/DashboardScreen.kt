package com.example.finacc.presentation.screens.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finacc.presentation.components.BalanceCard
import com.example.finacc.presentation.components.TransactionItem
import com.example.finacc.data.entity.TransactionType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onAddClick: () -> Unit,
    onSeeAllClick: () -> Unit,
    onStatsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("FinAcc") },
                actions = {
                    IconButton(onClick = onStatsClick) {
                        Text("📊")  // Я знаю что лучше иконки, но времени у
                                    // меня на них уже нет, поэтом я шлёпнула эмодзи))
                    }
                    IconButton(onClick = onSettingsClick) {
                        Text("⚙️")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            // карточка баланса
            BalanceCard(
                balance = uiState.balance,
                income = uiState.totalIncome,
                expense = uiState.totalExpense
            )

            Spacer(modifier = Modifier.height(20.dp))

            // заголовок последних транзакций
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Последние операции",
                    style = MaterialTheme.typography.titleMedium
                )
                TextButton(onClick = onSeeAllClick) {
                    Text("Все")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // список транзакций
            uiState.recentTransactions.forEach { transaction ->
                TransactionItem(transaction = transaction)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
