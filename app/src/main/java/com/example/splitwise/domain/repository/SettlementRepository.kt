package com.example.splitwise.domain.repository

import com.example.splitwise.domain.model.Settlement
import kotlinx.coroutines.flow.Flow

interface SettlementRepository {
    fun observeSettlements(groupId: String): Flow<List<Settlement>>
    suspend fun refreshSettlements(groupId: String): Result<Unit>
    suspend fun markSettlement(settlement: Settlement): Result<Unit>
}
