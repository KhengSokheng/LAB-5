package com.example.lab5

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab5.model.Currency
import com.example.lab5.model.Expense
import com.example.lab5.model.ExpenseCategory
import com.example.lab5.navigation.DashboardRoute
import com.example.lab5.navigation.DetailRoute
import com.example.lab5.navigation.FormRoute
import com.example.lab5.ui.DashboardScreen
import com.example.lab5.ui.ExpenseDetailScreen
import com.example.lab5.ui.ExpenseFormScreen
import com.example.lab5.ui.theme.Lab5Theme
import com.example.lab5.util.Strings
import kotlinx.coroutines.launch
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Lab5Theme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    // Language toggle state (persistent across rotation)
    var isKhmer by rememberSaveable { mutableStateOf(false) }

    // Initial sample expenses list
    val initialExpenses = remember {
        listOf(
            Expense(
                id = UUID.randomUUID().toString(),
                amount = 12000.0,
                currency = Currency.KHR,
                category = ExpenseCategory.FOOD,
                date = "2026-03-01",
                remark = "Lunch at Noodle Shop"
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                amount = 5.0,
                currency = Currency.USD,
                category = ExpenseCategory.TRANSPORT,
                date = "2026-03-02",
                remark = "TukTuk ride to work"
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                amount = 50000.0,
                currency = Currency.KHR,
                category = ExpenseCategory.UTILITIES,
                date = "2026-03-03",
                remark = "Water & Electricity bill"
            ),
            Expense(
                id = UUID.randomUUID().toString(),
                amount = 10.0,
                currency = Currency.USD,
                category = ExpenseCategory.ENTERTAINMENT,
                date = "2026-03-04",
                remark = "Movie ticket"
            )
        )
    }

    val expenses = remember { initialExpenses.toMutableStateList() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Part 1: Navigation 3 - rememberNavBackStack with DashboardRoute as initial route
    val backStack = rememberNavBackStack(DashboardRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = { key ->
            when (key) {
                is DashboardRoute -> NavEntry(key) {
                    DashboardScreen(
                        expenses = expenses,
                        isKhmer = isKhmer,
                        onLanguageToggle = { isKhmer = !isKhmer },
                        onAddExpenseClick = {
                            backStack.add(FormRoute(expenseId = null))
                        },
                        onExpenseClick = { expenseId ->
                            backStack.add(DetailRoute(expenseId = expenseId))
                        },
                        onDeleteExpense = { expenseToDelete ->
                            val deletedIndex = expenses.indexOfFirst { it.id == expenseToDelete.id }
                            if (deletedIndex != -1) {
                                expenses.removeAt(deletedIndex)
                                scope.launch {
                                    val result = snackbarHostState.showSnackbar(
                                        message = Strings.expenseDeleted(isKhmer),
                                        actionLabel = Strings.undo(isKhmer),
                                        duration = SnackbarDuration.Short
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        expenses.add(deletedIndex.coerceIn(0, expenses.size), expenseToDelete)
                                    }
                                }
                            }
                        },
                        snackbarHostState = snackbarHostState
                    )
                }

                is DetailRoute -> NavEntry(key) {
                    val currentExpense = expenses.find { it.id == key.expenseId }
                    ExpenseDetailScreen(
                        expense = currentExpense,
                        isKhmer = isKhmer,
                        onBack = { backStack.removeLastOrNull() },
                        onEditClick = { id ->
                            backStack.add(FormRoute(expenseId = id))
                        },
                        onDeleteConfirm = { expenseToDelete ->
                            expenses.removeIf { it.id == expenseToDelete.id }
                            backStack.removeLastOrNull() // Pops Detail screen
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = Strings.expenseDeleted(isKhmer),
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    )
                }

                is FormRoute -> NavEntry(key) {
                    val editingExpense = key.expenseId?.let { id -> expenses.find { it.id == id } }
                    ExpenseFormScreen(
                        initialExpense = editingExpense,
                        isKhmer = isKhmer,
                        onBack = { backStack.removeLastOrNull() },
                        onSave = { savedExpense ->
                            val existingIndex = expenses.indexOfFirst { it.id == savedExpense.id }
                            if (existingIndex != -1) {
                                expenses[existingIndex] = savedExpense
                            } else {
                                expenses.add(0, savedExpense)
                            }

                            // Requirement: "After a save or a delete, Back never shows that form or that expense again."
                            backStack.removeLastOrNull()

                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = Strings.expenseSaved(isKhmer),
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    )
                }

                else -> error("Unknown route: $key")
            }
        }
    )
}
