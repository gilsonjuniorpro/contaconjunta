package com.contaconjunta.core.expense.data

import com.contaconjunta.core.expense.data.dto.ExpenseDto
import com.contaconjunta.core.expense.data.dto.ListExpensesResponseDto

interface ExpenseDataSource {
    suspend fun listExpenses(): ListExpensesResponseDto
    suspend fun markExpensePaid(expenseId: String): ExpenseDto
    suspend fun reopenExpense(expenseId: String): ExpenseDto
    suspend fun addExpense(expense: ExpenseDto): ExpenseDto
    suspend fun updateExpenseAmount(expenseId: String, amountMinor: Long): ExpenseDto
    suspend fun updateExpenseDetails(
        expenseId: String,
        title: String,
        note: String,
    ): ExpenseDto
    suspend fun duplicateExpense(expenseId: String): ExpenseDto
    suspend fun removeExpense(expenseId: String): ExpenseDto
}
