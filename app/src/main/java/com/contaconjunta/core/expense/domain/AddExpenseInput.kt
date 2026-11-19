package com.contaconjunta.core.expense.domain

/**
 * Input for registering a new shared household expense in the offline demo.
 */
data class AddExpenseInput(
    val title: String,
    val categoryLabel: String,
    val amountMinor: Long,
    val paidByMemberId: String,
    val paidByLabel: String,
    val note: String = "",
)
