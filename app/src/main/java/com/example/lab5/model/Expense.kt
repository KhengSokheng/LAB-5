package com.example.lab5.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val currency: Currency = Currency.KHR,
    val category: ExpenseCategory,
    val date: String,
    val remark: String = ""
) {
    /**
     * Converts expense amount to KHR using 1 USD = 4,000 KHR rate.
     */
    fun amountInKhr(usdToKhrRate: Double = 4000.0): Double {
        return when (currency) {
            Currency.KHR -> amount
            Currency.USD -> amount * usdToKhrRate
        }
    }
}
