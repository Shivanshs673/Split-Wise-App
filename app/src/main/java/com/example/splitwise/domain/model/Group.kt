package com.example.splitwise.domain.model

data class Group(
    val id: String,
    val name: String,
    val members: List<GroupMember>,
    val createdAt: Long,
    val createdBy: String
)

data class GroupMember(
    val userId: String,
    val name: String,
    val email: String,
    val photoUrl: String? = null
)
