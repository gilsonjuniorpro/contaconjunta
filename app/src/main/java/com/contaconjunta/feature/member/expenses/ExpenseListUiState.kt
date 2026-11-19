package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.balance.domain.BalanceCalculator
import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.SplitRule
import com.contaconjunta.core.split.domain.SplitRuleCatalog

enum class ExpenseStatusFilter {
    ALL,
    PENDING,
    PAID,
}

data class ExpenseListContent(
    val expenses: List<ExpenseSummary>,
    val statusFilter: ExpenseStatusFilter = ExpenseStatusFilter.ALL,
    val categoryFilter: String? = null,
    val splitRule: SplitRule = SplitRuleCatalog.equal,
    val draftTitle: String = "",
    val draftAmountReais: String = "",
    val draftNote: String = "",
    val formError: Boolean = false,
) {
    val totals: ExpenseTotals get() = ExpenseTotals.from(expenses)
    val balances: List<MemberBalance>
        get() = BalanceCalculator.fromPaidExpenses(
            members = HouseholdSeed.members,
            expenses = expenses,
            rule = splitRule,
        )
    val availableCategories: List<String>
        get() = expenses.map { it.categoryLabel }.distinct().sorted()
    val visibleExpenses: List<ExpenseSummary>
        get() {
            val byStatus = when (statusFilter) {
                ExpenseStatusFilter.ALL -> expenses
                ExpenseStatusFilter.PENDING -> expenses.filter { !it.isPaid }
                ExpenseStatusFilter.PAID -> expenses.filter { it.isPaid }
            }
            return if (categoryFilter == null) {
                byStatus
            } else {
                byStatus.filter { it.categoryLabel == categoryFilter }
            }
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
