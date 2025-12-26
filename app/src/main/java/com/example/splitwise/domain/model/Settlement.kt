package com.example.splitwise.domain.model

data class Settlement(
    val id: String,
    val groupId: String,
    val fromUserId: String,
    val toUserId: String,
    val amount: Double,
    val settledAt: Long
)

data class BalanceSummary(
    val userId: String,
    val amountOwed: Double,
    val amountDue: Double
)
