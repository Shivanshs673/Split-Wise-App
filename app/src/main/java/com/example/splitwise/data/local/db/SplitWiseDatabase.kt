package com.example.splitwise.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.splitwise.data.local.dao.ExpenseDao
import com.example.splitwise.data.local.dao.GroupDao
import com.example.splitwise.data.local.dao.SettlementDao
import com.example.splitwise.data.local.dao.UserDao
import com.example.splitwise.data.local.entity.ExpenseEntity
import com.example.splitwise.data.local.entity.GroupEntity
import com.example.splitwise.data.local.entity.SettlementEntity
import com.example.splitwise.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, GroupEntity::class, ExpenseEntity::class, SettlementEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(RoomTypeConverters::class)
abstract class SplitWiseDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun groupDao(): GroupDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun settlementDao(): SettlementDao
}
