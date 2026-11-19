package com.contaconjunta.core.expense.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExpenseTotalsTest {

    @Test
    fun from_splitsPaidAndPendingTotals() {
        val totals = ExpenseTotals.from(
            listOf(
                expense("1", 10_000, isPaid = true),
                expense("2", 5_000, isPaid = false),
                expense("3", 2_500, isPaid = false),
            ),
        )

        assertThat(totals.total.amountMinor).isEqualTo(17_500)
        assertThat(totals.paid.amountMinor).isEqualTo(10_000)
        assertThat(totals.pending.amountMinor).isEqualTo(7_500)
    }

    @Test
    fun from_emptyList_returnsZeroTotals() {
        val totals = ExpenseTotals.from(emptyList())
        assertThat(totals.total.amountMinor).isEqualTo(0)
        assertThat(totals.paid.amountMinor).isEqualTo(0)
        assertThat(totals.pending.amountMinor).isEqualTo(0)
    }

    private fun expense(id: String, amountMinor: Long, isPaid: Boolean) =
        ExpenseSummary(
            id = id,
            title = id,
            categoryLabel = "Teste",
            amountMinor = amountMinor,
            paidByMemberId = "member_ana",
            paidByLabel = "Ana",
            isPaid = isPaid,
            recordedOnLabel = "01 nov",
        )
}
