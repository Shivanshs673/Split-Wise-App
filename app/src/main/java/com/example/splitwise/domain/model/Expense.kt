package com.example.splitwise.domain.model

enum class ExpenseSplitType { EQUAL, EXACT, PERCENTAGE }

data class ExpenseParticipantShare(
    val userId: String,
    val amount: Double,
    val percentage: Double? = null
)

data class Expense(
    val id: String,
    val groupId: String,
    val payerId: String,
    val amount: Double,
    val description: String,
    val date: Long,
    val splitType: ExpenseSplitType,
    val participants: List<ExpenseParticipantShare>
)
