package com.contaconjunta.core.expense.domain

/**
 * Member-facing shared expense summary for the offline household ledger.
 * Amounts are stored in BRL minor units (cents).
 */
data class ExpenseSummary(
    val id: String,
    val title: String,
    val categoryLabel: String,
    val amountMinor: Long,
    val paidByMemberId: String,
    val paidByLabel: String,
    val isPaid: Boolean,
    val recordedOnLabel: String,
    val note: String = "",
    val monthKey: String = "2025-11",
    val receiptFileName: String? = null,
)
