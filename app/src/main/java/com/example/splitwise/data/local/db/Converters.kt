package com.example.splitwise.data.local.db

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import com.example.splitwise.data.local.entity.GroupMemberSerializable
import com.example.splitwise.data.local.entity.ParticipantShareSerializable
import com.example.splitwise.domain.model.ExpenseSplitType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@ProvidedTypeConverter
class RoomTypeConverters(private val json: Json) {
    @TypeConverter
    fun fromGroupMembers(value: String): List<GroupMemberSerializable> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun toGroupMembers(value: List<GroupMemberSerializable>): String =
        json.encodeToString(value)

    @TypeConverter
    fun fromParticipants(value: String): List<ParticipantShareSerializable> =
        if (value.isBlank()) emptyList() else json.decodeFromString(value)

    @TypeConverter
    fun toParticipants(value: List<ParticipantShareSerializable>): String =
        json.encodeToString(value)

    @TypeConverter
    fun fromSplitType(value: String?): ExpenseSplitType =
        value?.takeIf { it.isNotBlank() }?.let { ExpenseSplitType.valueOf(it) } ?: ExpenseSplitType.EQUAL

    @TypeConverter
    fun toSplitType(value: ExpenseSplitType?): String = value?.name ?: ExpenseSplitType.EQUAL.name
}
