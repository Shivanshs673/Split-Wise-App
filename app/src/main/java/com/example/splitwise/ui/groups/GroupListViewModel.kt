package com.example.splitwise.ui.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.splitwise.domain.model.Group
import com.example.splitwise.domain.repository.GroupRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class GroupListUiState(
    val groups: List<Group> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class GroupListViewModel @Inject constructor(
    private val groupRepository: GroupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupListUiState(isLoading = true))
    val uiState: StateFlow<GroupListUiState> = _uiState

    init {
        observeGroups()
        refresh()
    }

    private fun observeGroups() {
        viewModelScope.launch {
            groupRepository.observeGroups().collect { groups ->
                _uiState.update { it.copy(groups = groups, isLoading = false, error = null) }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val result = groupRepository.refreshGroups()
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(error = error.message, isLoading = false) }
            }
        }
    }

    fun createGroup(name: String) {
        viewModelScope.launch {
            val result = groupRepository.createGroup(name, emptyList())
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(error = error.message) }
            }
        }
    }

    fun leaveGroup(groupId: String) {
        viewModelScope.launch {
            val result = groupRepository.leaveGroup(groupId)
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(error = error.message) }
            }
        }
    }

    fun inviteMember(groupId: String, email: String) {
        viewModelScope.launch {
            val result = groupRepository.inviteMember(groupId, email)
            result.exceptionOrNull()?.let { error ->
                _uiState.update { it.copy(error = error.message) }
            }
        }
    }
}
