package com.example.splitwise.domain.repository

import com.example.splitwise.domain.model.BalanceSummary
import com.example.splitwise.domain.model.Expense
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeExpenses(groupId: String): Flow<List<Expense>>
    fun observeBalances(groupId: String): Flow<List<BalanceSummary>>
    suspend fun refreshExpenses(groupId: String): Result<Unit>
    suspend fun addExpense(expense: Expense): Result<Unit>
    suspend fun updateExpense(expense: Expense): Result<Unit>
    suspend fun deleteExpense(expenseId: String): Result<Unit>
}
