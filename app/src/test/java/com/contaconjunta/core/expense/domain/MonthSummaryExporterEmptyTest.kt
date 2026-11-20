package com.contaconjunta.core.expense.domain

import com.contaconjunta.core.money.Money
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MonthSummaryExporterEmptyTest {

    @Test
    fun export_handlesEmptyMonth() {
        val totals = ExpenseTotals(
            total = Money.brl(0),
            pending = Money.brl(0),
            paid = Money.brl(0),
        )
        val text = MonthSummaryExporter.export(
            monthLabel = "Outubro 2025",
            expenses = emptyList(),
            totals = totals,
            balances = emptyList(),
        )
        assertThat(text).contains("Conta Conjunta — Outubro 2025")
        assertThat(text).contains("Despesas (0):")
        assertThat(text).contains("Saldos:")
    }
}
