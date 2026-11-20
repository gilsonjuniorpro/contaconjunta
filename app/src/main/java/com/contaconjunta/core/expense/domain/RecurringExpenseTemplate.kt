package com.contaconjunta.core.expense.domain

data class RecurringExpenseTemplate(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val amountMinor: Long,
)

object RecurringExpenseTemplates {
    val catalog: List<RecurringExpenseTemplate> = listOf(
        RecurringExpenseTemplate(
            id = "tpl_rent",
            title = "Aluguel",
            categoryLabel = "Moradia",
            amountMinor = 250_000,
        ),
        RecurringExpenseTemplate(
            id = "tpl_internet",
            title = "Internet fibra",
            categoryLabel = "Utilidades",
            amountMinor = 12_990,
        ),
        RecurringExpenseTemplate(
            id = "tpl_streaming",
            title = "Streaming família",
            categoryLabel = "Lazer",
            amountMinor = 5_590,
        ),
    )

    fun cycle(currentId: String?): RecurringExpenseTemplate {
        if (catalog.isEmpty()) error("empty catalog")
        if (currentId == null) return catalog.first()
        val index = catalog.indexOfFirst { it.id == currentId }
        return if (index < 0 || index >= catalog.lastIndex) catalog.first() else catalog[index + 1]
    }
}
