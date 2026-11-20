package com.contaconjunta.core.expense.data

import com.contaconjunta.core.expense.data.dto.ExpenseDto
import com.contaconjunta.core.expense.data.mapper.toDomain
import com.contaconjunta.core.expense.domain.AddExpenseInput
import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseSummary
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dataSource: ExpenseDataSource,
) : ExpenseRepository {
    override suspend fun listExpenses(): Result<List<ExpenseSummary>> =
        runCatching {
            dataSource.listExpenses().expenses.map { it.toDomain() }
        }.mapFailure()

    override suspend fun markExpensePaid(expenseId: String): Result<ExpenseSummary> =
        runCatching {
            dataSource.markExpensePaid(expenseId).toDomain()
        }.mapFailure()

    override suspend fun reopenExpense(expenseId: String): Result<ExpenseSummary> =
        runCatching {
            dataSource.reopenExpense(expenseId).toDomain()
        }.mapFailure()

    override suspend fun addExpense(input: AddExpenseInput): Result<ExpenseSummary> =
        runCatching {
            if (input.title.isBlank() || input.amountMinor <= 0L) {
                throw ExpenseError.Invalid()
            }
            dataSource.addExpense(
                ExpenseDto(
                    id = "",
                    title = input.title.trim(),
                    categoryLabel = input.categoryLabel,
                    amountMinor = input.amountMinor,
                    paidByMemberId = input.paidByMemberId,
                    paidByLabel = input.paidByLabel,
                    isPaid = false,
                    recordedOnLabel = "hoje",
                    note = input.note.trim(),
                    monthKey = "2025-11",
                ),
            ).toDomain()
        }.mapFailure()

    override suspend fun updateExpenseAmount(
        expenseId: String,
        amountMinor: Long,
    ): Result<ExpenseSummary> =
        runCatching {
            if (amountMinor <= 0L) throw ExpenseError.Invalid()
            dataSource.updateExpenseAmount(expenseId, amountMinor).toDomain()
        }.mapFailure()

    override suspend fun updateExpenseDetails(
        expenseId: String,
        title: String,
        note: String,
    ): Result<ExpenseSummary> =
        runCatching {
            if (title.isBlank()) throw ExpenseError.Invalid()
            dataSource.updateExpenseDetails(expenseId, title.trim(), note.trim()).toDomain()
        }.mapFailure()

    override suspend fun duplicateExpense(expenseId: String): Result<ExpenseSummary> =
        runCatching {
            dataSource.duplicateExpense(expenseId).toDomain()
        }.mapFailure()

    override suspend fun removeExpense(expenseId: String): Result<ExpenseSummary> =
        runCatching {
            dataSource.removeExpense(expenseId).toDomain()
        }.mapFailure()

    private fun <T> Result<T>.mapFailure(): Result<T> =
        recoverCatching { error ->
            throw when (error) {
                is ExpenseError -> error
                else -> ExpenseError.Unavailable(error.message ?: "Expense ledger unavailable")
            }
        }
}
