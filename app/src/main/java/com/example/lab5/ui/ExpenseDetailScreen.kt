package com.example.lab5.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lab5.model.Expense
import com.example.lab5.util.Strings
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDetailScreen(
    expense: Expense?,
    isKhmer: Boolean,
    onBack: () -> Unit,
    onEditClick: (String) -> Unit,
    onDeleteConfirm: (Expense) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val numberFormatter = remember { NumberFormat.getNumberInstance(Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(Strings.expenseDetail(isKhmer)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    if (expense != null) {
                        IconButton(onClick = { onEditClick(expense.id) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = Strings.edit(isKhmer)
                            )
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = Strings.delete(isKhmer),
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            if (expense == null) {
                // Graceful fallback requirement: "shows 'Expense not found', not a crash."
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = Strings.expenseNotFound(isKhmer),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = onBack) {
                        Text(if (isKhmer) "ត្រឡប់ក្រោយ" else "Go Back")
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Amount & Currency
                        DetailRow(
                            label = Strings.amountLabel(isKhmer),
                            value = "${numberFormatter.format(expense.amount)} ${expense.currency.symbol} (${expense.currency.code})"
                        )

                        HorizontalDivider()

                        // Category
                        DetailRow(
                            label = Strings.categoryLabel(isKhmer),
                            value = expense.category.getLabel(isKhmer)
                        )

                        HorizontalDivider()

                        // Date
                        DetailRow(
                            label = Strings.dateLabel(isKhmer),
                            value = expense.date
                        )

                        HorizontalDivider()

                        // Remark
                        DetailRow(
                            label = Strings.remarkLabel(isKhmer),
                            value = if (expense.remark.isNotBlank()) expense.remark else "-"
                        )
                    }
                }
            }
        }
    }

    // Confirmation AlertDialog for Delete
    if (showDeleteDialog && expense != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(Strings.confirmDeleteTitle(isKhmer)) },
            text = { Text(Strings.confirmDeleteMessage(isKhmer)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirm(expense)
                    }
                ) {
                    Text(
                        text = Strings.confirm(isKhmer),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(Strings.cancel(isKhmer))
                }
            }
        )
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.outline
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
