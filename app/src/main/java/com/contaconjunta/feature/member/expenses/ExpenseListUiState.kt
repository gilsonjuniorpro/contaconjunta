package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.balance.domain.BalanceCalculator
import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.split.data.mock.HouseholdSeed

enum class ExpenseStatusFilter {
    ALL,
    PENDING,
    PAID,
}

data class ExpenseListContent(
    val expenses: List<ExpenseSummary>,
    val statusFilter: ExpenseStatusFilter = ExpenseStatusFilter.ALL,
    val draftTitle: String = "",
    val draftAmountReais: String = "",
    val formError: Boolean = false,
) {
    val totals: ExpenseTotals get() = ExpenseTotals.from(expenses)
    val balances: List<MemberBalance>
        get() = BalanceCalculator.fromPaidExpenses(
            members = HouseholdSeed.members,
            expenses = expenses,
            rule = HouseholdSeed.equalSplit,
        )
    val visibleExpenses: List<ExpenseSummary>
        get() = when (statusFilter) {
            ExpenseStatusFilter.ALL -> expenses
            ExpenseStatusFilter.PENDING -> expenses.filter { !it.isPaid }
            ExpenseStatusFilter.PAID -> expenses.filter { it.isPaid }
        }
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
    NOT_FOUND,
    INVALID,
    UNKNOWN,
}
