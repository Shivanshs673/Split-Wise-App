package com.example.splitwise.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.splitwise.domain.model.Expense
import com.example.splitwise.domain.model.ExpenseParticipantShare
import com.example.splitwise.domain.model.ExpenseSplitType
import com.example.splitwise.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID


data class AddEditExpenseUiState(
    val id: String? = null,
    val groupId: String = "",
    val payerId: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val date: Long = System.currentTimeMillis(),
    val splitType: ExpenseSplitType = ExpenseSplitType.EQUAL,
    val participants: List<ExpenseParticipantShare> = emptyList(),
    val isSaving: Boolean = false,
    val error: String? = null,
    val completed: Boolean = false
)

@HiltViewModel
class AddEditExpenseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddEditExpenseUiState())
    val uiState: StateFlow<AddEditExpenseUiState> = _uiState

    fun bootstrap(groupId: String, expense: Expense?) {
        _uiState.update {
            it.copy(
                id = expense?.id,
                groupId = groupId,
                payerId = expense?.payerId ?: "",
                amount = expense?.amount ?: 0.0,
                description = expense?.description.orEmpty(),
                date = expense?.date ?: System.currentTimeMillis(),
                splitType = expense?.splitType ?: ExpenseSplitType.EQUAL,
                participants = expense?.participants ?: emptyList()
            )
        }
    }

    fun updateAmount(amount: Double) = _uiState.update { it.copy(amount = amount) }
    fun updateDescription(description: String) = _uiState.update { it.copy(description = description) }
    fun updatePayer(payerId: String) = _uiState.update { it.copy(payerId = payerId) }
    fun updateDate(date: Long) = _uiState.update { it.copy(date = date) }
    fun updateSplitType(type: ExpenseSplitType) = _uiState.update { it.copy(splitType = type) }
    fun updateParticipants(participants: List<ExpenseParticipantShare>) =
        _uiState.update { it.copy(participants = participants) }

    fun save() {
        val state = _uiState.value
        if (state.groupId.isBlank() || state.payerId.isBlank()) {
            _uiState.update { it.copy(error = "Missing payer or group") }
            return
        }
        val expense = Expense(
            id = state.id ?: UUID.randomUUID().toString(),
            groupId = state.groupId,
            payerId = state.payerId,
            amount = state.amount,
            description = state.description,
            date = state.date,
            splitType = state.splitType,
            participants = state.participants
        )
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val result = if (state.id == null) expenseRepository.addExpense(expense) else expenseRepository.updateExpense(expense)
            _uiState.update {
                it.copy(
                    isSaving = false,
                    error = result.exceptionOrNull()?.message,
                    completed = result.isSuccess
                )
            }
        }
    }
}
