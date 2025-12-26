package com.example.splitwise.data.repository

import com.example.splitwise.data.remote.api.SplitwiseApi
import com.example.splitwise.domain.repository.NotificationRepository
import com.google.firebase.messaging.FirebaseMessaging
import javax.inject.Inject
import kotlinx.coroutines.tasks.await

class NotificationRepositoryImpl @Inject constructor(
    private val firebaseMessaging: FirebaseMessaging,
    private val api: SplitwiseApi
) : NotificationRepository {
    override suspend fun updateFcmToken(token: String): Result<Unit> = runCatching {
        val actualToken = if (token.isBlank()) {
            firebaseMessaging.token.await()
        } else {
            token
        }

        // Send token to backend
        // api.updateFcmToken(mapOf("token" to actualToken))

        // For now, just verify token exists
        check(actualToken.isNotBlank()) { "FCM token is blank" }
    }
}
