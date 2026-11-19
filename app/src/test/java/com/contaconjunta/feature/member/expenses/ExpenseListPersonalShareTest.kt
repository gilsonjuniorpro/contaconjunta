package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.SplitCalculator
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExpenseListPersonalShareTest {

    @Test
    fun content_defaultsViewerToBrunoAndSharesMatchSplit() {
        val expense = ExpenseSummary(
            id = "1",
            title = "Luz",
            categoryLabel = "Utilidades",
            amountMinor = 10_000,
            paidByMemberId = HouseholdSeed.MEMBER_ANA,
            paidByLabel = "Ana",
            isPaid = false,
            recordedOnLabel = "01 nov",
        )
        val content = ExpenseListContent(
            expenses = listOf(expense),
            splitRule = SplitRuleCatalog.equal,
        )
        assertThat(content.viewerMemberId).isEqualTo(HouseholdSeed.MEMBER_BRUNO)
        val parts = SplitCalculator.splitAmount(expense.amountMinor, content.splitRule)
        assertThat(parts[content.viewerMemberId]).isEqualTo(5_000L)
    }
}
