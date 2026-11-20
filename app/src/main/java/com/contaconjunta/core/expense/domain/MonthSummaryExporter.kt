package com.contaconjunta.core.expense.domain

import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.money.Money

/**
 * Builds a plain-text month summary for sharing outside the app during demos.
 */
object MonthSummaryExporter {
    fun export(
        monthLabel: String,
        expenses: List<ExpenseSummary>,
        totals: ExpenseTotals,
        balances: List<MemberBalance>,
    ): String {
        val lines = buildList {
            add("Conta Conjunta — $monthLabel")
            add("Total: ${totals.total.formatBrl()} · Pendente: ${totals.pending.formatBrl()} · Pago: ${totals.paid.formatBrl()}")
            add("Despesas (${expenses.size}):")
            expenses.forEach { expense ->
                val status = if (expense.isPaid) "paga" else "pendente"
                add(
                    "- ${expense.title}: ${Money.brl(expense.amountMinor).formatBrl()} " +
                        "(${expense.paidByLabel}, $status)",
                )
            }
            add("Saldos:")
            balances.forEach { balance ->
                when {
                    balance.netMinor == 0L -> add("- ${balance.displayName}: quite")
                    balance.isOwed -> add(
                        "- ${balance.displayName}: a receber ${balance.net.formatBrl()}",
                    )
                    else -> add("- ${balance.displayName}: deve ${balance.net.formatBrl()}")
                }
            }
        }
        return lines.joinToString(separator = "\n")
    }
}
