package com.example.splitwise.data.remote.dto

import com.example.splitwise.domain.model.ExpenseSplitType
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    @SerialName("photo_url") val photoUrl: String? = null
)

@Serializable
data class GroupDto(
    val id: String,
    val name: String,
    val members: List<GroupMemberDto>,
    @SerialName("created_at") val createdAt: Long,
    @SerialName("created_by") val createdBy: String
)

@Serializable
data class GroupMemberDto(
    @SerialName("user_id") val userId: String,
    val name: String,
    val email: String,
    @SerialName("photo_url") val photoUrl: String? = null
)

@Serializable
data class ExpenseDto(
    val id: String,
    @SerialName("group_id") val groupId: String,
    @SerialName("payer_id") val payerId: String,
    val amount: Double,
    val description: String,
    val date: Long,
    @SerialName("split_type") val splitType: ExpenseSplitType,
    val participants: List<ParticipantShareDto>
)

@Serializable
data class ParticipantShareDto(
    @SerialName("user_id") val userId: String,
    val amount: Double,
    val percentage: Double? = null
)

@Serializable
data class SettlementDto(
    val id: String,
    @SerialName("group_id") val groupId: String,
    @SerialName("from_user_id") val fromUserId: String,
    @SerialName("to_user_id") val toUserId: String,
    val amount: Double,
    @SerialName("settled_at") val settledAt: Long
)
