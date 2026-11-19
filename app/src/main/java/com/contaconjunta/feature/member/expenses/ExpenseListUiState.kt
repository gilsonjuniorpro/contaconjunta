package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary

sealed interface ExpenseListUiState {
    data object Loading : ExpenseListUiState
    data object Empty : ExpenseListUiState
    data class Success(val expenses: List<ExpenseSummary>) : ExpenseListUiState
    data class Error(
        val reason: ExpenseListErrorReason,
        val canRetry: Boolean,
    ) : ExpenseListUiState
}

enum class ExpenseListErrorReason {
    UNAVAILABLE,
    UNKNOWN,
}
