package com.example.finacc.presentation.screens.transactionlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.finacc.data.entity.Transaction
import com.example.finacc.presentation.components.TransactionItem

// направление свайпа
enum class SwipeDirection { LEFT, RIGHT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionListScreen(
    viewModel: TransactionListViewModel,
    onNavigateBack: () -> Unit,
    onEditTransaction: (Transaction) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<Transaction?>(null) }

    if (showDeleteDialog != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("Удалить транзакцию?") },
            text = { Text("Сумма: %.2f ₽\nКатегория: %s".format(
                showDeleteDialog!!.amount,
                showDeleteDialog!!.category
            )) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog?.let { viewModel.deleteTransaction(it) }
                    showDeleteDialog = null
                }) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("Отмена")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Транзакции") },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text("Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // поиск
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Поиск по комментарию или категории...") },
                leadingIcon = { Text("🔍") },
                singleLine = true
            )

            // фильтры по типу
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Все", "Доходы", "Расходы").forEach { type ->
                    FilterChip(
                        selected = uiState.filterType == type,
                        onClick = { viewModel.onFilterTypeChange(type) },
                        label = { Text(type) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // фильтры по периоду
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Неделя", "Месяц", "Год", "Всё время").forEach { period ->
                    FilterChip(
                        selected = uiState.filterPeriod == period,
                        onClick = { viewModel.onFilterPeriodChange(period) },
                        label = { Text(period) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // подсказка по свайпам
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Text(
                        "← Свайп влево: удалить",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        "Свайп вправо: изменить →",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // список транзакций со свайпами
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else if (uiState.transactions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Транзакций не найдено",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(
                        items = uiState.transactions,
                        key = { it.id }
                    ) { transaction ->
                        SwipeableTransactionItem(
                            transaction = transaction,
                            onDelete = { showDeleteDialog = transaction },
                            onEdit = { onEditTransaction(transaction) }
                        )
                    }
                }
            }
        }
    }
}

// Компонент одной транзакции со свайпом
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeableTransactionItem(
    transaction: Transaction,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    // Состояние для свайпа влево (удаление)
    val dismissStateLeft = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                false // Не даём смахнуться до конца, показываем диалог
            } else {
                false
            }
        }
    )

    // Состояние для свайпа вправо (редактирование)
    val dismissStateRight = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.StartToEnd) {
                onEdit()
                false // Не даём смахнуться до конца, сразу открываем редактирование
            } else {
                false
            }
        }
    )

    // Мы используем два SwipeToDismissBox: внешний для удаления, внутренний для редактирования
    // Но так как нельзя вложить два, используем один с проверкой направления

    SwipeToDismissBox(
        state = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                when (value) {
                    SwipeToDismissBoxValue.EndToStart -> {
                        // Свайп влево — удалить
                        onDelete()
                        false
                    }
                    SwipeToDismissBoxValue.StartToEnd -> {
                        // Свайп вправо — редактировать
                        onEdit()
                        false
                    }
                    else -> false
                }
            }
        ),
        backgroundContent = { /* Фон при свайпе не показываем */ },
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = true
    ) {
        // Сама карточка транзакции
        TransactionItem(
            transaction = transaction,
            modifier = Modifier.fillMaxWidth()
        )
    }
}