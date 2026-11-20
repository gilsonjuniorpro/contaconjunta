package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExpenseListActiveFilterSummaryTest {

    @Test
    fun activeFilterCount_countsStatusCategoryPayerAndQuery() {
        val content = ExpenseListContent(
            expenses = listOf(
                ExpenseSummary(
                    id = "a",
                    title = "Aluguel",
                    categoryLabel = "Moradia",
                    amountMinor = 1_000,
                    paidByMemberId = "member_ana",
                    paidByLabel = "Ana",
                    isPaid = false,
                    recordedOnLabel = "01 nov",
                    monthKey = "2025-11",
                ),
            ),
            statusFilter = ExpenseStatusFilter.PENDING,
            categoryFilter = "Moradia",
            payerFilterId = "member_ana",
            titleQuery = "alu",
        )

        assertThat(content.hasActiveListFilters).isTrue()
        assertThat(content.activeFilterCount).isEqualTo(4)
        assertThat(content.visibleExpenses).hasSize(1)
    }

    @Test
    fun activeFilterCount_isZeroWhenNoFilters() {
        val content = ExpenseListContent(
            expenses = listOf(
                ExpenseSummary(
                    id = "a",
                    title = "Aluguel",
                    categoryLabel = "Moradia",
                    amountMinor = 1_000,
                    paidByMemberId = "member_ana",
                    paidByLabel = "Ana",
                    isPaid = false,
                    recordedOnLabel = "01 nov",
                    monthKey = "2025-11",
                ),
            ),
        )
        assertThat(content.activeFilterCount).isEqualTo(0)
    }
}
