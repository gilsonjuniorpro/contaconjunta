package com.contaconjunta.core.expense.domain

import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.money.Money
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MonthSummaryExporterTest {

    @Test
    fun export_includesTotalsExpensesAndBalances() {
        val expenses = listOf(
            ExpenseSummary(
                id = "1",
                title = "Luz",
                categoryLabel = "Utilidades",
                amountMinor = 10_000,
                paidByMemberId = HouseholdSeed.MEMBER_ANA,
                paidByLabel = "Ana",
                isPaid = true,
                recordedOnLabel = "01 nov",
            ),
        )
        val totals = ExpenseTotals.from(expenses)
        val balances = listOf(
            MemberBalance(
                memberId = HouseholdSeed.MEMBER_ANA,
                displayName = "Ana",
                paidMinor = 10_000,
                shareMinor = 5_000,
            ),
            MemberBalance(
                memberId = HouseholdSeed.MEMBER_BRUNO,
                displayName = "Bruno",
                paidMinor = 0,
                shareMinor = 5_000,
            ),
        )

        val text = MonthSummaryExporter.export(
            monthLabel = "Novembro 2025",
            expenses = expenses,
            totals = totals,
            balances = balances,
        )

        assertThat(text).contains("Conta Conjunta — Novembro 2025")
        assertThat(text).contains("Total: ${Money.brl(10_000).formatBrl()}")
        assertThat(text).contains("- Luz:")
        assertThat(text).contains("Ana: a receber")
        assertThat(text).contains("Bruno: deve")
    }
}
