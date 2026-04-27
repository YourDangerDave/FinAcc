package com.example.finacc.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Категории расходов
val expenseCategories = listOf(
    "🍔 Еда",
    "🚗 Транспорт",
    "🏠 Жильё",
    "💊 Здоровье",
    "🎮 Развлечения",
    "📚 Образование",
    "👗 Одежда",
    "💡 Коммуналка",
    "📱 Связь",
    "🛒 Прочее"
)

// Категории доходов
val incomeCategories = listOf(
    "💰 Зарплата",
    "🎁 Подарок",
    "📈 Инвестиции",
    "💼 Фриланс",
    "🏪 Продажа",
    "💸 Прочее"
)

@Composable
fun CategorySelector(
    selectedCategory: String,
    isIncome: Boolean,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = if (isIncome) incomeCategories else expenseCategories

    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Выберите категорию",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.height(200.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = category == selectedCategory
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCategorySelected(category) },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val parts = category.split(" ", limit = 2)
                            Text(
                                text = parts[0],
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = parts.getOrElse(1) { "" },
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = if (isSelected)
                                    MaterialTheme.colorScheme.onPrimary
                                else
                                    MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}