package com.example.splitwise.domain.repository

interface NotificationRepository {
    suspend fun updateFcmToken(token: String): Result<Unit>
}
