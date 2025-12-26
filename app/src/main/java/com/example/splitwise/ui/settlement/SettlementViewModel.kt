package com.example.splitwise.ui.settlement

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.splitwise.domain.model.Settlement
import com.example.splitwise.domain.repository.SettlementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID


data class SettlementUiState(
    val settlements: List<Settlement> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val completed: Boolean = false
)

@HiltViewModel
class SettlementViewModel @Inject constructor(
    private val settlementRepository: SettlementRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettlementUiState(isLoading = true))
    val uiState: StateFlow<SettlementUiState> = _uiState

    fun start(groupId: String) {
        viewModelScope.launch {
            settlementRepository.observeSettlements(groupId).collect { settlements ->
                _uiState.update { it.copy(settlements = settlements, isLoading = false, error = null) }
            }
        }
        refresh(groupId)
    }

    fun refresh(groupId: String) {
        viewModelScope.launch {
            val result = settlementRepository.refreshSettlements(groupId)
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(error = error.message, isLoading = false) }
            }
        }
    }

    fun markSettled(groupId: String, fromUserId: String, toUserId: String, amount: Double) {
        val settlement = Settlement(
            id = UUID.randomUUID().toString(),
            groupId = groupId,
            fromUserId = fromUserId,
            toUserId = toUserId,
            amount = amount,
            settledAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            val result = settlementRepository.markSettlement(settlement)
            _uiState.update {
                it.copy(
                    error = result.exceptionOrNull()?.message,
                    completed = result.isSuccess
                )
            }
        }
    }
}
