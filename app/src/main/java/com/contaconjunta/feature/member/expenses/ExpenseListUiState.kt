package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.balance.domain.BalanceCalculator
import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.expense.domain.CategoryTotal
import com.contaconjunta.core.expense.domain.CategoryTotals
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.expense.domain.RecurringExpenseTemplate
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.SplitRule
import com.contaconjunta.core.split.domain.SplitRuleCatalog

enum class ExpenseStatusFilter {
    ALL,
    PENDING,
    PAID,
}

enum class ExpenseSortOrder {
    DATE_LABEL,
    AMOUNT_DESC,
    AMOUNT_ASC,
    TITLE,
}

data class ExpenseListContent(
    val expenses: List<ExpenseSummary>,
    val selectedMonthKey: String = "2025-11",
    val statusFilter: ExpenseStatusFilter = ExpenseStatusFilter.ALL,
    val categoryFilter: String? = null,
    val favoriteCategory: String? = null,
    val payerFilterId: String? = null,
    val sortOrder: ExpenseSortOrder = ExpenseSortOrder.DATE_LABEL,
    val splitRule: SplitRule = SplitRuleCatalog.equal,
    val draftTitle: String = "",
    val draftAmountReais: String = "",
    val draftNote: String = "",
    val formError: Boolean = false,
    val titleQuery: String = "",
    val viewerMemberId: String = HouseholdSeed.MEMBER_BRUNO,
    val editingAmountExpenseId: String? = null,
    val draftEditAmountReais: String = "",
    val editingDetailsExpenseId: String? = null,
    val draftEditTitle: String = "",
    val draftEditNote: String = "",
    val selectedTemplate: RecurringExpenseTemplate? = null,
    val pinnedExpenseId: String? = null,
    val compactList: Boolean = false,
    val preferredCategory: String = "Outros",
) {
    val availableMonths: List<String>
        get() = expenses.map { it.monthKey }.distinct().sortedDescending()

    val monthExpenses: List<ExpenseSummary>
        get() = expenses.filter { it.monthKey == selectedMonthKey }

    val monthExpenseCount: Int
        get() = monthExpenses.size

    val selectedMonthLabel: String
        get() = monthLabel(selectedMonthKey)

    val totals: ExpenseTotals get() = ExpenseTotals.from(monthExpenses)
    val categoryTotals: List<CategoryTotal> get() = CategoryTotals.from(monthExpenses)
    val balances: List<MemberBalance>
        get() = BalanceCalculator.fromPaidExpenses(
            members = HouseholdSeed.members,
            expenses = monthExpenses,
            rule = splitRule,
        )
    val availableCategories: List<String>
        get() {
            val sorted = monthExpenses.map { it.categoryLabel }.distinct().sorted()
            val favorite = favoriteCategory ?: return sorted
            return if (favorite in sorted) {
                listOf(favorite) + sorted.filterNot { it == favorite }
            } else {
                sorted
            }
        }
    val visibleExpenses: List<ExpenseSummary>
        get() {
            val byStatus = when (statusFilter) {
                ExpenseStatusFilter.ALL -> monthExpenses
                ExpenseStatusFilter.PENDING -> monthExpenses.filter { !it.isPaid }
                ExpenseStatusFilter.PAID -> monthExpenses.filter { it.isPaid }
            }
            val byCategory = if (categoryFilter == null) {
                byStatus
            } else {
                byStatus.filter { it.categoryLabel == categoryFilter }
            }
            val byPayer = if (payerFilterId == null) {
                byCategory
            } else {
                byCategory.filter { it.paidByMemberId == payerFilterId }
            }
            val query = titleQuery.trim()
            val filtered = if (query.isEmpty()) {
                byPayer
            } else {
                byPayer.filter { it.title.contains(query, ignoreCase = true) }
            }
            val sorted = when (sortOrder) {
                ExpenseSortOrder.DATE_LABEL -> filtered.sortedBy { it.recordedOnLabel }
                ExpenseSortOrder.AMOUNT_DESC -> filtered.sortedByDescending { it.amountMinor }
                ExpenseSortOrder.AMOUNT_ASC -> filtered.sortedBy { it.amountMinor }
                ExpenseSortOrder.TITLE -> filtered.sortedBy { it.title.lowercase() }
            }
            val pinnedId = pinnedExpenseId ?: return sorted
            val pinned = sorted.firstOrNull { it.id == pinnedId } ?: return sorted
            return listOf(pinned) + sorted.filterNot { it.id == pinnedId }
        }

    val availablePayers: List<Pair<String, String>>
        get() = monthExpenses
            .map { it.paidByMemberId to it.paidByLabel }
            .distinct()
            .sortedBy { it.second }

    val hasActiveListFilters: Boolean
        get() = statusFilter != ExpenseStatusFilter.ALL ||
            categoryFilter != null ||
            payerFilterId != null ||
            titleQuery.isNotBlank()

    val activeFilterCount: Int
        get() {
            var count = 0
            if (statusFilter != ExpenseStatusFilter.ALL) count++
            if (categoryFilter != null) count++
            if (payerFilterId != null) count++
            if (titleQuery.isNotBlank()) count++
            return count
        }

    val isFilteredEmpty: Boolean
        get() = visibleExpenses.isEmpty() && monthExpenses.isNotEmpty() && hasActiveListFilters

    val highBalanceAlert: MemberBalance?
        get() = balances
            .filter { kotlin.math.abs(it.netMinor) >= HIGH_BALANCE_THRESHOLD_MINOR }
            .maxByOrNull { kotlin.math.abs(it.netMinor) }

    val newExpenseCount: Int
        get() = monthExpenses.count { it.isNewExpense }

    companion object {
        const val HIGH_BALANCE_THRESHOLD_MINOR = 50_000L
    }
}

val ExpenseSummary.isNewExpense: Boolean
    get() = recordedOnLabel.equals("hoje", ignoreCase = true)

fun monthLabel(monthKey: String): String = when (monthKey) {
    "2025-10" -> "Outubro 2025"
    "2025-11" -> "Novembro 2025"
    "2025-12" -> "Dezembro 2025"
    else -> monthKey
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
