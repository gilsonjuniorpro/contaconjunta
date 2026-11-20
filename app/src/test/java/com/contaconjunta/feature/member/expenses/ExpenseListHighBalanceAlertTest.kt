package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExpenseListHighBalanceAlertTest {

    @Test
    fun highBalanceAlert_detectsLargeNetPosition() {
        val content = ExpenseListContent(
            expenses = listOf(
                ExpenseSummary(
                    id = "1",
                    title = "Aluguel",
                    categoryLabel = "Moradia",
                    amountMinor = 250_000,
                    paidByMemberId = HouseholdSeed.MEMBER_ANA,
                    paidByLabel = "Ana",
                    isPaid = true,
                    recordedOnLabel = "01 nov",
                ),
            ),
            splitRule = SplitRuleCatalog.equal,
        )
        val alert = content.highBalanceAlert
        assertThat(alert).isNotNull()
        assertThat(alert!!.displayName).isEqualTo("Ana")
        assertThat(kotlin.math.abs(alert.netMinor))
            .isAtLeast(ExpenseListContent.HIGH_BALANCE_THRESHOLD_MINOR)
    }

    @Test
    fun highBalanceAlert_nullWhenBelowThreshold() {
        val content = ExpenseListContent(
            expenses = listOf(
                ExpenseSummary(
                    id = "1",
                    title = "Cafe",
                    categoryLabel = "Mercado",
                    amountMinor = 2_000,
                    paidByMemberId = HouseholdSeed.MEMBER_ANA,
                    paidByLabel = "Ana",
                    isPaid = true,
                    recordedOnLabel = "01 nov",
                ),
            ),
            splitRule = SplitRuleCatalog.equal,
        )
        assertThat(content.highBalanceAlert).isNull()
    }
}
