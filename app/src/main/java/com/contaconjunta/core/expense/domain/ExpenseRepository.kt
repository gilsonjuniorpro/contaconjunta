package com.contaconjunta.core.expense.domain

/**
 * Shared household expense ledger used by the Membro experience.
 * Independent of Android, Retrofit and JSON serialization.
 */
interface ExpenseRepository {
    suspend fun listExpenses(): Result<List<ExpenseSummary>>

    suspend fun markExpensePaid(expenseId: String): Result<ExpenseSummary>

    suspend fun reopenExpense(expenseId: String): Result<ExpenseSummary>

    suspend fun addExpense(input: AddExpenseInput): Result<ExpenseSummary>

    suspend fun updateExpenseAmount(expenseId: String, amountMinor: Long): Result<ExpenseSummary>

    suspend fun updateExpenseDetails(
        expenseId: String,
        title: String,
        note: String,
    ): Result<ExpenseSummary>

    suspend fun duplicateExpense(expenseId: String): Result<ExpenseSummary>

    suspend fun removeExpense(expenseId: String): Result<ExpenseSummary>
}
