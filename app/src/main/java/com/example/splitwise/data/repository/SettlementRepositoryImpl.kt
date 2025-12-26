package com.example.splitwise.data.repository

import com.example.splitwise.data.local.dao.SettlementDao
import com.example.splitwise.data.mapper.toDomain
import com.example.splitwise.data.mapper.toEntity
import com.example.splitwise.data.remote.api.SplitwiseApi
import com.example.splitwise.domain.model.Settlement
import com.example.splitwise.domain.repository.SettlementRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettlementRepositoryImpl @Inject constructor(
    private val api: SplitwiseApi,
    private val settlementDao: SettlementDao
) : SettlementRepository {

    override fun observeSettlements(groupId: String): Flow<List<Settlement>> =
        settlementDao.observeSettlements(groupId).map { list -> list.map { it.toDomain() } }

    override suspend fun refreshSettlements(groupId: String): Result<Unit> = runCatching {
        val remote = api.getSettlements(groupId)
        settlementDao.upsertAll(remote.map { it.toEntity() })
    }

    override suspend fun markSettlement(settlement: Settlement): Result<Unit> = runCatching {
        api.markSettlement(settlement.groupId, settlement.toEntity().toDto())
        settlementDao.upsertAll(listOf(settlement.toEntity()))
    }
}

private fun com.example.splitwise.data.local.entity.SettlementEntity.toDto(): com.example.splitwise.data.remote.dto.SettlementDto =
    com.example.splitwise.data.remote.dto.SettlementDto(
        id = id,
        groupId = groupId,
        fromUserId = fromUserId,
        toUserId = toUserId,
        amount = amount,
        settledAt = settledAt
    )
