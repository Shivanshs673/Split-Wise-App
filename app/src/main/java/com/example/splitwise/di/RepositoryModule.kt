package com.example.splitwise.di

import com.example.splitwise.data.repository.AuthRepositoryImpl
import com.example.splitwise.data.repository.ExpenseRepositoryImpl
import com.example.splitwise.data.repository.GroupRepositoryImpl
import com.example.splitwise.data.repository.NotificationRepositoryImpl
import com.example.splitwise.data.repository.SettlementRepositoryImpl
import com.example.splitwise.domain.repository.AuthRepository
import com.example.splitwise.domain.repository.ExpenseRepository
import com.example.splitwise.domain.repository.GroupRepository
import com.example.splitwise.domain.repository.NotificationRepository
import com.example.splitwise.domain.repository.SettlementRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindGroupRepository(impl: GroupRepositoryImpl): GroupRepository

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository

    @Binds
    @Singleton
    abstract fun bindSettlementRepository(impl: SettlementRepositoryImpl): SettlementRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(impl: NotificationRepositoryImpl): NotificationRepository
}
