package com.example.lab5.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lab5.model.Currency
import com.example.lab5.model.Expense
import com.example.lab5.model.ExpenseCategory
import com.example.lab5.util.Constants
import com.example.lab5.util.Strings
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    expenses: List<Expense>,
    isKhmer: Boolean,
    onLanguageToggle: () -> Unit,
    onAddExpenseClick: () -> Unit,
    onExpenseClick: (String) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    snackbarHostState: SnackbarHostState
) {
    // Part 4: Category filter state saved across configuration changes (D9)
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = selectedCategoryName?.let { name ->
        ExpenseCategory.entries.find { it.name == name }
    }

    // Filtered list
    val filteredExpenses = remember(expenses, selectedCategory) {
        if (selectedCategory == null) {
            expenses
        } else {
            expenses.filter { it.category == selectedCategory }
        }
    }

    // Calculate total in KHR (1 USD = 4000 KHR)
    val targetTotalKhr = remember(filteredExpenses) {
        filteredExpenses.sumOf { it.amountInKhr(Constants.USD_TO_KHR) }
    }

    // Part 5: Animated total (counts up/down smoothly in ~0.5s)
    val animatedTotalKhr by animateFloatAsState(
        targetValue = targetTotalKhr.toFloat(),
        animationSpec = tween(durationMillis = 500),
        label = "TotalAnimation"
    )

    val numberFormatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Strings.appTitle(isKhmer)) },
                actions = {
                    TextButton(onClick = onLanguageToggle) {
                        Text(
                            text = if (isKhmer) "EN" else "ខ្មែរ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddExpenseClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = Strings.addExpense(isKhmer)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Category Filter Row (D9)
            CategoryFilterBar(
                selectedCategory = selectedCategory,
                isKhmer = isKhmer,
                onCategorySelect = { category ->
                    selectedCategoryName = category?.name
                }
            )

            // Animated Total Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = Strings.totalExpenses(isKhmer),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${numberFormatter.format(animatedTotalKhr.toInt())} ${Currency.KHR.symbol}",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Expense List
            if (filteredExpenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Strings.noExpenses(isKhmer),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filteredExpenses,
                        key = { it.id }
                    ) { expense ->
                        ExpenseListItem(
                            expense = expense,
                            isKhmer = isKhmer,
                            numberFormatter = numberFormatter,
                            onClick = { onExpenseClick(expense.id) },
                            onDelete = { onDeleteExpense(expense) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryFilterBar(
    selectedCategory: ExpenseCategory?,
    isKhmer: Boolean,
    onCategorySelect: (ExpenseCategory?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilterChip(
            selected = selectedCategory == null,
            onClick = { onCategorySelect(null) },
            label = { Text(Strings.filterAll(isKhmer)) }
        )

        ExpenseCategory.entries.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelect(category) },
                label = { Text(category.getLabel(isKhmer)) }
            )
        }
    }
}

@Composable
fun ExpenseListItem(
    expense: Expense,
    isKhmer: Boolean,
    numberFormatter: NumberFormat,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = getCategoryIcon(expense.category),
                            contentDescription = expense.category.getLabel(isKhmer),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = expense.category.getLabel(isKhmer),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (expense.remark.isNotBlank()) {
                        Text(
                            text = expense.remark,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = expense.date,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${numberFormatter.format(expense.amount)} ${expense.currency.symbol}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = Strings.delete(isKhmer),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

fun getCategoryIcon(category: ExpenseCategory): ImageVector {
    return when (category) {
        ExpenseCategory.FOOD -> Icons.Default.Fastfood
        ExpenseCategory.TRANSPORT -> Icons.Default.DirectionsCar
        ExpenseCategory.ENTERTAINMENT -> Icons.Default.Movie
        ExpenseCategory.UTILITIES -> Icons.Default.Lightbulb
        ExpenseCategory.OTHER -> Icons.Default.MoreHoriz
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardScreenPreview() {
    val sampleExpenses = listOf(
        Expense(amount = 12000.0, currency = Currency.KHR, category = ExpenseCategory.FOOD, date = "2026-03-01", remark = "Lunch"),
        Expense(amount = 5.0, currency = Currency.USD, category = ExpenseCategory.TRANSPORT, date = "2026-03-02", remark = "TukTuk")
    )
    MaterialTheme {
        DashboardScreen(
            expenses = sampleExpenses,
            isKhmer = false,
            onLanguageToggle = {},
            onAddExpenseClick = {},
            onExpenseClick = {},
            onDeleteExpense = {},
            snackbarHostState = remember { SnackbarHostState() }
        )
    }
}
