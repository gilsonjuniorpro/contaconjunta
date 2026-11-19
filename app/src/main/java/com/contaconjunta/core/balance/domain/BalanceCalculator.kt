package com.contaconjunta.core.balance.domain

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.split.domain.HouseholdMember
import com.contaconjunta.core.split.domain.SplitCalculator
import com.contaconjunta.core.split.domain.SplitRule

/**
 * Builds per-member net balances for the current demo month.
 * Only settled (paid) expenses contribute to who owes what.
 */
object BalanceCalculator {
    fun fromPaidExpenses(
        members: List<HouseholdMember>,
        expenses: List<ExpenseSummary>,
        rule: SplitRule,
    ): List<MemberBalance> {
        val paid = expenses.filter { it.isPaid }
        return members.map { member ->
            val paidMinor = paid
                .filter { it.paidByMemberId == member.id }
                .sumOf { it.amountMinor }
            val shareMinor = paid.sumOf { expense ->
                SplitCalculator.splitAmount(expense.amountMinor, rule)
                    .getValue(member.id)
            }
            MemberBalance(
                memberId = member.id,
                displayName = member.displayName,
                paidMinor = paidMinor,
                shareMinor = shareMinor,
            )
        }
    }
}
