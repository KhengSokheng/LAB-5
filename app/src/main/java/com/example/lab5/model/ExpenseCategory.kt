package com.example.lab5.model

import kotlinx.serialization.Serializable

@Serializable
enum class ExpenseCategory(
    val labelEn: String,
    val labelKm: String
) {
    FOOD("Food", "អាហារ"),
    TRANSPORT("Transport", "ការធ្វើដំណើរ"),
    ENTERTAINMENT("Entertainment", "ការកម្សាន្ត"),
    UTILITIES("Utilities", "ទឹកភ្លើង"),
    OTHER("Other", "ផ្សេងៗ");

    fun getLabel(isKhmer: Boolean): String = if (isKhmer) labelKm else labelEn
}
