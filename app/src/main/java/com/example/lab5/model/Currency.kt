package com.example.lab5.model

import kotlinx.serialization.Serializable

@Serializable
enum class Currency(val code: String, val symbol: String) {
    KHR("KHR", "៛"),
    USD("USD", "$")
}
