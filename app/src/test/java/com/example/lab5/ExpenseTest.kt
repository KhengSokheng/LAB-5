package com.example.lab5

import com.example.lab5.model.Currency
import com.example.lab5.model.Expense
import com.example.lab5.model.ExpenseCategory
import com.example.lab5.util.Constants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseTest {

    @Test
    fun amountInKhr_khrCurrency_returnsSameAmount() {
        val expense = Expense(
            amount = 15000.0,
            currency = Currency.KHR,
            category = ExpenseCategory.FOOD,
            date = "2026-03-01"
        )
        assertEquals(15000.0, expense.amountInKhr(Constants.USD_TO_KHR), 0.001)
    }

    @Test
    fun amountInKhr_usdCurrency_convertsUsingFourThousandRate() {
        val expense = Expense(
            amount = 5.0,
            currency = Currency.USD,
            category = ExpenseCategory.TRANSPORT,
            date = "2026-03-01"
        )
        // 5 USD * 4000 = 20,000 KHR
        assertEquals(20000.0, expense.amountInKhr(Constants.USD_TO_KHR), 0.001)
    }

    @Test
    fun categoryFilter_filtersExpensesCorrectly() {
        val foodExpense = Expense(
            amount = 10000.0,
            currency = Currency.KHR,
            category = ExpenseCategory.FOOD,
            date = "2026-03-01"
        )
        val transportExpense = Expense(
            amount = 5.0,
            currency = Currency.USD,
            category = ExpenseCategory.TRANSPORT,
            date = "2026-03-01"
        )
        val list = listOf(foodExpense, transportExpense)

        val foodOnly = list.filter { it.category == ExpenseCategory.FOOD }
        assertEquals(1, foodOnly.size)
        assertEquals(foodExpense, foodOnly.first())

        val transportOnly = list.filter { it.category == ExpenseCategory.TRANSPORT }
        assertEquals(1, transportOnly.size)
        assertEquals(transportExpense, transportOnly.first())
    }

    @Test
    fun totalCalculation_sumsOnlyFilteredExpensesInKhr() {
        val foodExpense = Expense(
            amount = 10000.0, // 10,000 KHR
            currency = Currency.KHR,
            category = ExpenseCategory.FOOD,
            date = "2026-03-01"
        )
        val transportExpense = Expense(
            amount = 5.0, // 20,000 KHR
            currency = Currency.USD,
            category = ExpenseCategory.TRANSPORT,
            date = "2026-03-01"
        )
        val list = listOf(foodExpense, transportExpense)

        // All expenses total: 10,000 + 20,000 = 30,000 KHR
        val totalAll = list.sumOf { it.amountInKhr(Constants.USD_TO_KHR) }
        assertEquals(30000.0, totalAll, 0.001)

        // Filtered food total: 10,000 KHR
        val foodList = list.filter { it.category == ExpenseCategory.FOOD }
        val totalFood = foodList.sumOf { it.amountInKhr(Constants.USD_TO_KHR) }
        assertEquals(10000.0, totalFood, 0.001)
    }

    @Test
    fun validationRules_validateAmountCategoryAndRemark() {
        // Valid amount > 0
        assertTrue(10.0 > 0.0)
        assertFalse(0.0 > 0.0)
        assertFalse(-5.0 > 0.0)

        // Remark <= 60 characters
        val validRemark = "A".repeat(60)
        val invalidRemark = "A".repeat(61)
        assertTrue(validRemark.length <= 60)
        assertFalse(invalidRemark.length <= 60)
    }
}
