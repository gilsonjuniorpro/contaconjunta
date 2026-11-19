package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.domain.ExpenseTotals

data class ExpenseListContent(
    val expenses: List<ExpenseSummary>,
) {
    val totals: ExpenseTotals get() = ExpenseTotals.from(expenses)
}

sealed interface ExpenseListUiState {
    data object Loading : ExpenseListUiState
    data object Empty : ExpenseListUiState
    data class Success(val content: ExpenseListContent) : ExpenseListUiState
    data class Error(
        val reason: ExpenseListErrorReason,
        val canRetry: Boolean,
    ) : ExpenseListUiState
}

enum class ExpenseListErrorReason {
    UNAVAILABLE,
    UNKNOWN,
}
