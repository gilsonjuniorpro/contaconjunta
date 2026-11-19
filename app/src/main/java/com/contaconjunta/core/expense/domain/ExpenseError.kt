package com.contaconjunta.core.expense.domain

sealed class ExpenseError : Exception() {
    class Unavailable(override val message: String = "Expense ledger unavailable") : ExpenseError()
    class NotFound(override val message: String = "Expense not found") : ExpenseError()
    class Invalid(override val message: String = "Expense input is invalid") : ExpenseError()
}
