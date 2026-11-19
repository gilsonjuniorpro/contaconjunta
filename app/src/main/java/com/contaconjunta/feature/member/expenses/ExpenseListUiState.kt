package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.balance.domain.BalanceCalculator
import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.split.data.mock.HouseholdSeed

data class ExpenseListContent(
    val expenses: List<ExpenseSummary>,
) {
    val totals: ExpenseTotals get() = ExpenseTotals.from(expenses)
    val balances: List<MemberBalance>
        get() = BalanceCalculator.fromPaidExpenses(
            members = HouseholdSeed.members,
            expenses = expenses,
            rule = HouseholdSeed.equalSplit,
        )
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
    UNKNOWN,
}
