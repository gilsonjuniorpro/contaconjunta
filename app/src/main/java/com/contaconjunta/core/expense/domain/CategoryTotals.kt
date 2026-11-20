package com.contaconjunta.core.expense.domain

import com.contaconjunta.core.money.Money

data class CategoryTotal(
    val categoryLabel: String,
    val amountMinor: Long,
) {
    val amount: Money get() = Money.brl(amountMinor)
}

object CategoryTotals {
    fun from(expenses: List<ExpenseSummary>): List<CategoryTotal> =
        expenses
            .groupBy { it.categoryLabel }
            .map { (category, items) ->
                CategoryTotal(
                    categoryLabel = category,
                    amountMinor = items.sumOf { it.amountMinor },
                )
            }
            .sortedByDescending { it.amountMinor }
}
