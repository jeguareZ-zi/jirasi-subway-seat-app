package com.jirashi.app.model

data class CoinLog(
    val fromAdmin: String,
    val toUser: String,
    val amount: Int,
    val timestamp: Long
)
