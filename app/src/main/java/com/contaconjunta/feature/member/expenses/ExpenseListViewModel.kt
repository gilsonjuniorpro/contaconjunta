package com.contaconjunta.feature.member.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseSummary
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

    private var statusFilter: ExpenseStatusFilter = ExpenseStatusFilter.ALL
    private var cached: List<ExpenseSummary> = emptyList()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = ExpenseListUiState.Loading
            val result = expenseRepository.listExpenses()
            _uiState.value = result.fold(
                onSuccess = { expenses ->
                    cached = expenses
                    if (expenses.isEmpty()) {
                        ExpenseListUiState.Empty
                    } else {
                        ExpenseListUiState.Success(ExpenseListContent(expenses, statusFilter))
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

    fun onCycleStatusFilter() {
        statusFilter = when (statusFilter) {
            ExpenseStatusFilter.ALL -> ExpenseStatusFilter.PENDING
            ExpenseStatusFilter.PENDING -> ExpenseStatusFilter.PAID
            ExpenseStatusFilter.PAID -> ExpenseStatusFilter.ALL
        }
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(
                current.content.copy(statusFilter = statusFilter),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = ExpenseListUiState.Success(
                ExpenseListContent(cached, statusFilter),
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
