package com.contaconjunta.core.expense.domain

import com.contaconjunta.core.money.Money

/**
 * Aggregates expense amounts in BRL minor units for list headers and settlement.
 */
data class ExpenseTotals(
    val total: Money,
    val pending: Money,
    val paid: Money,
) {
    companion object {
        fun from(expenses: List<ExpenseSummary>): ExpenseTotals {
            var totalMinor = 0L
            var pendingMinor = 0L
            var paidMinor = 0L
            expenses.forEach { expense ->
                totalMinor += expense.amountMinor
                if (expense.isPaid) {
                    paidMinor += expense.amountMinor
                } else {
                    pendingMinor += expense.amountMinor
                }
            }
            return ExpenseTotals(
                total = Money.brl(totalMinor),
                pending = Money.brl(pendingMinor),
                paid = Money.brl(paidMinor),
            )
        }
    }
}
