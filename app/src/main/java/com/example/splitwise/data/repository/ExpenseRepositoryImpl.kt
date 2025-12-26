package com.example.splitwise.data.repository

import com.example.splitwise.data.local.dao.ExpenseDao
import com.example.splitwise.data.mapper.calculateBalances
import com.example.splitwise.data.mapper.toDomain
import com.example.splitwise.data.mapper.toEntity
import com.example.splitwise.data.remote.api.SplitwiseApi
import com.example.splitwise.domain.model.BalanceSummary
import com.example.splitwise.domain.model.Expense
import com.example.splitwise.domain.repository.ExpenseRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepositoryImpl @Inject constructor(
    private val api: SplitwiseApi,
    private val expenseDao: ExpenseDao
) : ExpenseRepository {

    override fun observeExpenses(groupId: String): Flow<List<Expense>> =
        expenseDao.observeExpenses(groupId).map { list -> list.map { it.toDomain() } }

    override fun observeBalances(groupId: String): Flow<List<BalanceSummary>> =
        observeExpenses(groupId).map { expenses -> calculateBalances(expenses) }

    override suspend fun refreshExpenses(groupId: String): Result<Unit> = runCatching {
        val remote = api.getExpenses(groupId)
        expenseDao.upsertAll(remote.map { it.toEntity() })
    }

    override suspend fun addExpense(expense: Expense): Result<Unit> = runCatching {
        val payload = expense.toEntity()
        api.addExpense(expense.groupId, expense.toDomainDto())
        expenseDao.upsertAll(listOf(payload))
    }

    override suspend fun updateExpense(expense: Expense): Result<Unit> = runCatching {
        expenseDao.upsertAll(listOf(expense.toEntity()))
    }

    override suspend fun deleteExpense(expenseId: String): Result<Unit> = runCatching {
        expenseDao.delete(expenseId)
    }
}

// Local helper to convert back to DTO for the add call
private fun Expense.toDomainDto() = com.example.splitwise.data.remote.dto.ExpenseDto(
    id = id,
    groupId = groupId,
    payerId = payerId,
    amount = amount,
    description = description,
    date = date,
    splitType = splitType,
    participants = participants.map {
        com.example.splitwise.data.remote.dto.ParticipantShareDto(
            userId = it.userId,
            amount = it.amount,
            percentage = it.percentage
        )
    }
)
