package com.example.splitwise.data.repository

import com.example.splitwise.data.local.dao.GroupDao
import com.example.splitwise.data.mapper.toDomain
import com.example.splitwise.data.mapper.toEntity
import com.example.splitwise.data.remote.api.SplitwiseApi
import com.example.splitwise.domain.model.Group
import com.example.splitwise.domain.repository.GroupRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class GroupRepositoryImpl @Inject constructor(
    private val api: SplitwiseApi,
    private val groupDao: GroupDao
) : GroupRepository {

    override fun observeGroups(): Flow<List<Group>> = groupDao.observeGroups().map { list ->
        list.map { it.toDomain() }
    }

    override suspend fun refreshGroups(): Result<Unit> = runCatching {
        val remote = api.getGroups()
        groupDao.upsertAll(remote.map { it.toEntity() })
    }

    override suspend fun createGroup(name: String, memberIds: List<String>): Result<Group> = runCatching {
        val created = api.createGroup(mapOf("name" to name, "member_ids" to memberIds))
        val entity = created.toEntity()
        groupDao.upsertAll(listOf(entity))
        entity.toDomain()
    }

    override suspend fun renameGroup(groupId: String, name: String): Result<Unit> = runCatching {
        val current = groupDao.observeGroups().firstOrNull { list -> list.any { it.id == groupId } }
        current?.firstOrNull { it.id == groupId }?.let { entity ->
            groupDao.upsertAll(listOf(entity.copy(name = name)))
        }
    }

    override suspend fun deleteGroup(groupId: String): Result<Unit> = runCatching {
        groupDao.delete(groupId)
    }

    override suspend fun inviteMember(groupId: String, email: String): Result<Unit> = runCatching {
        // Backend would send invite; locally no-op.
    }

    override suspend fun leaveGroup(groupId: String): Result<Unit> = runCatching {
        groupDao.delete(groupId)
    }
}
