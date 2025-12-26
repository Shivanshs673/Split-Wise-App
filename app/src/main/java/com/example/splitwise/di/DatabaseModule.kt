package com.example.splitwise.di

import android.content.Context
import androidx.room.Room
import com.example.splitwise.data.local.dao.ExpenseDao
import com.example.splitwise.data.local.dao.GroupDao
import com.example.splitwise.data.local.dao.SettlementDao
import com.example.splitwise.data.local.dao.UserDao
import com.example.splitwise.data.local.db.RoomTypeConverters
import com.example.splitwise.data.local.db.SplitWiseDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        json: Json
    ): SplitWiseDatabase = Room.databaseBuilder(
        context,
        SplitWiseDatabase::class.java,
        "splitwise.db"
    ).addTypeConverter(RoomTypeConverters(json))
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    fun provideUserDao(db: SplitWiseDatabase): UserDao = db.userDao()

    @Provides
    fun provideGroupDao(db: SplitWiseDatabase): GroupDao = db.groupDao()

    @Provides
    fun provideExpenseDao(db: SplitWiseDatabase): ExpenseDao = db.expenseDao()

    @Provides
    fun provideSettlementDao(db: SplitWiseDatabase): SettlementDao = db.settlementDao()
}
