package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExpenseListMonthCountTest {

    @Test
    fun monthExpenseCount_countsOnlySelectedMonth() {
        val content = ExpenseListContent(
            expenses = listOf(
                expense("a", "2025-11"),
                expense("b", "2025-11"),
                expense("c", "2025-10"),
            ),
            selectedMonthKey = "2025-11",
        )
        assertThat(content.monthExpenseCount).isEqualTo(2)
    }

    private fun expense(id: String, monthKey: String) = ExpenseSummary(
        id = id,
        title = "Item $id",
        categoryLabel = "Outros",
        amountMinor = 1_000,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = false,
        recordedOnLabel = "01 nov",
        monthKey = monthKey,
    )
}
