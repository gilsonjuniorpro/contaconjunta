package com.contaconjunta.core.balance.domain

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class BalanceCalculatorTest {

    @Test
    fun fromPaidExpenses_ignoresPendingAndNetsShares() {
        val balances = BalanceCalculator.fromPaidExpenses(
            members = HouseholdSeed.members,
            expenses = listOf(
                expense("paid_ana", amountMinor = 10_000, payer = HouseholdSeed.MEMBER_ANA, isPaid = true),
                expense("pending", amountMinor = 50_000, payer = HouseholdSeed.MEMBER_ANA, isPaid = false),
                expense("paid_bruno", amountMinor = 4_000, payer = HouseholdSeed.MEMBER_BRUNO, isPaid = true),
            ),
            rule = HouseholdSeed.equalSplit,
        )

        val ana = balances.first { it.memberId == HouseholdSeed.MEMBER_ANA }
        val bruno = balances.first { it.memberId == HouseholdSeed.MEMBER_BRUNO }

        assertThat(ana.paidMinor).isEqualTo(10_000)
        assertThat(ana.shareMinor).isEqualTo(7_000)
        assertThat(ana.netMinor).isEqualTo(3_000)
        assertThat(ana.isOwed).isTrue()

        assertThat(bruno.paidMinor).isEqualTo(4_000)
        assertThat(bruno.shareMinor).isEqualTo(7_000)
        assertThat(bruno.netMinor).isEqualTo(-3_000)
        assertThat(bruno.owes).isTrue()
    }

    private fun expense(
        id: String,
        amountMinor: Long,
        payer: String,
        isPaid: Boolean,
    ) = ExpenseSummary(
        id = id,
        title = id,
        categoryLabel = "Teste",
        amountMinor = amountMinor,
        paidByMemberId = payer,
        paidByLabel = payer,
        isPaid = isPaid,
        recordedOnLabel = "01 nov",
    )
}
