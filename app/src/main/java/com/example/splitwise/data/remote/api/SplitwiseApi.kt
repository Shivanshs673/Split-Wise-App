package com.example.splitwise.data.remote.api

import com.example.splitwise.data.remote.dto.ExpenseDto
import com.example.splitwise.data.remote.dto.GroupDto
import com.example.splitwise.data.remote.dto.SettlementDto
import com.example.splitwise.data.remote.dto.UserDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface SplitwiseApi {
    @GET("/v1/me")
    suspend fun getCurrentUser(): UserDto

    @GET("/v1/groups")
    suspend fun getGroups(): List<GroupDto>

    @POST("/v1/groups")
    suspend fun createGroup(@Body payload: Map<String, Any>): GroupDto

    @GET("/v1/groups/{groupId}/expenses")
    suspend fun getExpenses(@Path("groupId") groupId: String): List<ExpenseDto>

    @POST("/v1/groups/{groupId}/expenses")
    suspend fun addExpense(
        @Path("groupId") groupId: String,
        @Body expense: ExpenseDto
    ): ExpenseDto

    @GET("/v1/groups/{groupId}/settlements")
    suspend fun getSettlements(@Path("groupId") groupId: String): List<SettlementDto>

    @POST("/v1/groups/{groupId}/settlements")
    suspend fun markSettlement(
        @Path("groupId") groupId: String,
        @Body settlement: SettlementDto
    ): SettlementDto
}
