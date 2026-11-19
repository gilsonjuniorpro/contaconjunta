package com.contaconjunta.core.expense.data.dto

data class ListExpensesResponseDto(
    val expenses: List<ExpenseDto>,
)

data class ExpenseDto(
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
