package com.example.menugo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.menugo.domain.model.Branch
import com.example.menugo.domain.repository.MenuGoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class BranchError {
    LOAD_FAILED,
    BRANCH_NOT_FOUND
}

data class BranchUiState(
    val branches: List<Branch> = emptyList(),
    val selectedBranch: Branch? = null,
    val error: BranchError? = null
)

class BranchViewModel(
    private val repository: MenuGoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BranchUiState())
    val uiState: StateFlow<BranchUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var selectionJob: Job? = null

    init {
        loadBranches()
    }

    fun loadBranches() {
        loadJob?.cancel()

        loadJob = viewModelScope.launch {
            try {
                val branches = repository.getBranches()
                val selectedId = _uiState.value.selectedBranch?.id

                _uiState.value = _uiState.value.copy(
                    branches = branches,
                    selectedBranch = branches.firstOrNull {
                        it.id == selectedId
                    },
                    error = null
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    branches = emptyList(),
                    selectedBranch = null,
                    error = BranchError.LOAD_FAILED
                )
            }
        }
    }

    fun selectBranch(branchId: String) {
        selectionJob?.cancel()

        selectionJob = viewModelScope.launch {
            try {
                val branch = repository.getBranchById(branchId)
                    ?.takeIf { it.isActive }

                _uiState.value = _uiState.value.copy(
                    selectedBranch = branch,
                    error = if (branch == null) {
                        BranchError.BRANCH_NOT_FOUND
                    } else {
                        null
                    }
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = _uiState.value.copy(
                    selectedBranch = null,
                    error = BranchError.LOAD_FAILED
                )
            }
        }
    }

    fun clearSelection() {
        selectionJob?.cancel()

        _uiState.value = _uiState.value.copy(
            selectedBranch = null,
            error = null
        )
    }

    fun refresh() {
        loadBranches()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}