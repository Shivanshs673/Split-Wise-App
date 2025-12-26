package com.example.splitwise.ui.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.splitwise.domain.model.BalanceSummary
import com.example.splitwise.domain.model.Expense
import com.example.splitwise.domain.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class ExpenseListUiState(
    val expenses: List<Expense> = emptyList(),
    val balances: List<BalanceSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseListUiState(isLoading = true))
    val uiState: StateFlow<ExpenseListUiState> = _uiState

    fun start(groupId: String) {
        viewModelScope.launch {
            expenseRepository.observeExpenses(groupId).collect { expenses ->
                _uiState.update { it.copy(expenses = expenses, isLoading = false, error = null) }
            }
        }
        viewModelScope.launch {
            expenseRepository.observeBalances(groupId).collect { balances ->
                _uiState.update { it.copy(balances = balances, isLoading = false) }
            }
        }
        refresh(groupId)
    }

    fun refresh(groupId: String) {
        viewModelScope.launch {
            val result = expenseRepository.refreshExpenses(groupId)
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(error = error.message, isLoading = false) }
            }
        }
    }

    fun delete(expenseId: String) {
        viewModelScope.launch { expenseRepository.deleteExpense(expenseId) }
    }
}
