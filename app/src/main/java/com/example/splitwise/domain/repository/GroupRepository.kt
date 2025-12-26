package com.example.splitwise.domain.repository

import com.example.splitwise.domain.model.Group
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    fun observeGroups(): Flow<List<Group>>
    suspend fun refreshGroups(): Result<Unit>
    suspend fun createGroup(name: String, memberIds: List<String>): Result<Group>
    suspend fun renameGroup(groupId: String, name: String): Result<Unit>
    suspend fun deleteGroup(groupId: String): Result<Unit>
    suspend fun inviteMember(groupId: String, email: String): Result<Unit>
    suspend fun leaveGroup(groupId: String): Result<Unit>
}
