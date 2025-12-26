package com.example.splitwise.data.mapper

import com.example.splitwise.data.local.entity.ExpenseEntity
import com.example.splitwise.data.local.entity.GroupEntity
import com.example.splitwise.data.local.entity.GroupMemberSerializable
import com.example.splitwise.data.local.entity.ParticipantShareSerializable
import com.example.splitwise.data.local.entity.SettlementEntity
import com.example.splitwise.data.local.entity.UserEntity
import com.example.splitwise.data.remote.dto.ExpenseDto
import com.example.splitwise.data.remote.dto.GroupDto
import com.example.splitwise.data.remote.dto.GroupMemberDto
import com.example.splitwise.data.remote.dto.ParticipantShareDto
import com.example.splitwise.data.remote.dto.SettlementDto
import com.example.splitwise.data.remote.dto.UserDto
import com.example.splitwise.domain.model.BalanceSummary
import com.example.splitwise.domain.model.Expense
import com.example.splitwise.domain.model.ExpenseParticipantShare
import com.example.splitwise.domain.model.ExpenseSplitType
import com.example.splitwise.domain.model.Group
import com.example.splitwise.domain.model.GroupMember
import com.example.splitwise.domain.model.Settlement
import com.example.splitwise.domain.model.User
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.util.UUID

// JSON helpers
private val jsonConverter = Json { ignoreUnknownKeys = true }

fun UserDto.toEntity() = UserEntity(id, name, email, photoUrl)
fun UserEntity.toDomain() = User(id, name, email, photoUrl)

fun GroupDto.toEntity(): GroupEntity {
    val membersJson = jsonConverter.encodeToString(
        ListSerializer(GroupMemberSerializable.serializer()),
        members.map { it.toSerializable() }
    )
    return GroupEntity(
        id = id,
        name = name,
        membersJson = membersJson,
        createdAt = createdAt,
        createdBy = createdBy
    )
}

fun GroupMemberDto.toSerializable() = GroupMemberSerializable(userId, name, email, photoUrl)
fun GroupMemberSerializable.toDomain() = GroupMember(userId, name, email, photoUrl)

fun GroupEntity.toDomain(): Group = Group(
    id = id,
    name = name,
    members = jsonConverter.decodeFromString(
        ListSerializer(GroupMemberSerializable.serializer()),
        membersJson
    ).map { it.toDomain() },
    createdAt = createdAt,
    createdBy = createdBy
)

fun ExpenseDto.toEntity(): ExpenseEntity {
    val participantsJson = jsonConverter.encodeToString(
        ListSerializer(ParticipantShareSerializable.serializer()),
        participants.map { it.toSerializable() }
    )
    return ExpenseEntity(
        id = id.ifBlank { UUID.randomUUID().toString() },
        groupId = groupId,
        payerId = payerId,
        amount = amount,
        description = description,
        date = date,
        splitType = splitType,
        participantsJson = participantsJson
    )
}

fun ParticipantShareDto.toSerializable() = ParticipantShareSerializable(userId, amount, percentage)

fun ExpenseEntity.toDomain(): Expense = Expense(
    id = id,
    groupId = groupId,
    payerId = payerId,
    amount = amount,
    description = description,
    date = date,
    splitType = splitType,
    participants = jsonConverter.decodeFromString(
        ListSerializer(ParticipantShareSerializable.serializer()),
        participantsJson
    ).map { it.toDomain() }
)

fun ParticipantShareSerializable.toDomain() = ExpenseParticipantShare(userId, amount, percentage)

fun Expense.toEntity(): ExpenseEntity {
    val participantsJson = jsonConverter.encodeToString(
        ListSerializer(ParticipantShareSerializable.serializer()),
        participants.map { it.toSerializable() }
    )
    return ExpenseEntity(
        id = id.ifBlank { UUID.randomUUID().toString() },
        groupId = groupId,
        payerId = payerId,
        amount = amount,
        description = description,
        date = date,
        splitType = splitType,
        participantsJson = participantsJson
    )
}

fun ExpenseParticipantShare.toSerializable() = ParticipantShareSerializable(userId, amount, percentage)

fun SettlementDto.toEntity(): SettlementEntity = SettlementEntity(
    id = id,
    groupId = groupId,
    fromUserId = fromUserId,
    toUserId = toUserId,
    amount = amount,
    settledAt = settledAt
)

fun SettlementEntity.toDomain(): Settlement = Settlement(id, groupId, fromUserId, toUserId, amount, settledAt)

fun Settlement.toEntity(): SettlementEntity = SettlementEntity(id, groupId, fromUserId, toUserId, amount, settledAt)

fun calculateBalances(expenses: List<Expense>): List<BalanceSummary> {
    val totals = mutableMapOf<String, Double>()
    expenses.forEach { expense ->
        totals[expense.payerId] = (totals[expense.payerId] ?: 0.0) + expense.amount
        expense.participants.forEach { share ->
            totals[share.userId] = (totals[share.userId] ?: 0.0) - share.amount
        }
    }
    return totals.map { (userId, net) ->
        if (net >= 0) {
            BalanceSummary(userId, amountOwed = 0.0, amountDue = net)
        } else {
            BalanceSummary(userId, amountOwed = -net, amountDue = 0.0)
        }
    }
}
