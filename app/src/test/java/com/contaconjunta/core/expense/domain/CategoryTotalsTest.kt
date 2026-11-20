package com.contaconjunta.core.expense.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CategoryTotalsTest {

    @Test
    fun from_groupsAndSortsByAmountDescending() {
        val expenses = listOf(
            summary("1", "Mercado", 1_000),
            summary("2", "Utilidades", 5_000),
            summary("3", "Mercado", 2_000),
        )
        val totals = CategoryTotals.from(expenses)
        assertThat(totals.map { it.categoryLabel }).containsExactly("Utilidades", "Mercado").inOrder()
        assertThat(totals.first().amountMinor).isEqualTo(5_000)
        assertThat(totals[1].amountMinor).isEqualTo(3_000)
    }

    private fun summary(id: String, category: String, amount: Long) = ExpenseSummary(
        id = id,
        title = id,
        categoryLabel = category,
        amountMinor = amount,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = false,
        recordedOnLabel = "01 nov",
    )
}
