package com.example.splitwise.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.splitwise.domain.model.ExpenseSplitType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val photoUrl: String?
)

@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val membersJson: String,
    val createdAt: Long,
    val createdBy: String
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val payerId: String,
    val amount: Double,
    val description: String,
    val date: Long,
    val splitType: ExpenseSplitType,
    val participantsJson: String
)

@Entity(tableName = "settlements")
data class SettlementEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val fromUserId: String,
    val toUserId: String,
    val amount: Double,
    val settledAt: Long
)

@Serializable
data class GroupMemberSerializable(
    val userId: String,
    val name: String,
    val email: String,
    val photoUrl: String? = null
)

@Serializable
data class ParticipantShareSerializable(
    val userId: String,
    val amount: Double,
    val percentage: Double? = null
)
