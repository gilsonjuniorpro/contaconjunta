package com.contaconjunta.feature.member.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.expense.domain.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExpenseListUiState>(ExpenseListUiState.Loading)
    val uiState: StateFlow<ExpenseListUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = ExpenseListUiState.Loading
            val result = expenseRepository.listExpenses()
            _uiState.value = result.fold(
                onSuccess = { expenses ->
                    if (expenses.isEmpty()) {
                        ExpenseListUiState.Empty
                    } else {
                        ExpenseListUiState.Success(ExpenseListContent(expenses))
                    }
                },
                onFailure = { error ->
                    ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                },
            )
        }
    }

    fun onMarkPaid(expenseId: String) {
        viewModelScope.launch {
            val result = expenseRepository.markExpensePaid(expenseId)
            result.onSuccess { refresh() }
                .onFailure { error ->
                    _uiState.value = ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }
}

private fun Throwable.toReason(): ExpenseListErrorReason =
    when (this) {
        is ExpenseError.Unavailable -> ExpenseListErrorReason.UNAVAILABLE
        is ExpenseError.NotFound -> ExpenseListErrorReason.NOT_FOUND
        else -> ExpenseListErrorReason.UNKNOWN
    }
