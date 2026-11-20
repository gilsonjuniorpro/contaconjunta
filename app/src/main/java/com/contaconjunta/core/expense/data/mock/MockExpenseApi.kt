package com.contaconjunta.core.expense.data.mock

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.data.ExpenseDataSource
import com.contaconjunta.core.expense.data.dto.ExpenseDto
import com.contaconjunta.core.expense.data.dto.ListExpensesResponseDto
import com.contaconjunta.core.expense.domain.ExpenseError
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-process expense ledger API for the demo environment.
 */
@Singleton
class MockExpenseApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : ExpenseDataSource {
    private val expenses = ConcurrentHashMap<String, ExpenseDto>()
    private val nextCustomId = AtomicLong(1)

    init {
        seedFromExpenseSeed()
    }

    override suspend fun listExpenses(): ListExpensesResponseDto =
        networkSimulator.run {
            ListExpensesResponseDto(expenses = currentExpenses())
        }

    override suspend fun markExpensePaid(expenseId: String): ExpenseDto =
        networkSimulator.run {
            val current = expenses[expenseId] ?: throw ExpenseError.NotFound()
            val updated = current.copy(isPaid = true)
            expenses[expenseId] = updated
            updated
        }

    override suspend fun reopenExpense(expenseId: String): ExpenseDto =
        networkSimulator.run {
            val current = expenses[expenseId] ?: throw ExpenseError.NotFound()
            val updated = current.copy(isPaid = false)
            expenses[expenseId] = updated
            updated
        }

    override suspend fun addExpense(expense: ExpenseDto): ExpenseDto =
        networkSimulator.run {
            if (expense.title.isBlank() || expense.amountMinor <= 0L) {
                throw ExpenseError.Invalid()
            }
            val id = expense.id.ifBlank { "exp_custom_${nextCustomId.getAndIncrement()}" }
            val stored = expense.copy(id = id)
            expenses[id] = stored
            stored
        }

    override suspend fun updateExpenseAmount(expenseId: String, amountMinor: Long): ExpenseDto =
        networkSimulator.run {
            if (amountMinor <= 0L) throw ExpenseError.Invalid()
            val current = expenses[expenseId] ?: throw ExpenseError.NotFound()
            val updated = current.copy(amountMinor = amountMinor)
            expenses[expenseId] = updated
            updated
        }

    override suspend fun updateExpenseDetails(
        expenseId: String,
        title: String,
        note: String,
    ): ExpenseDto =
        networkSimulator.run {
            if (title.isBlank()) throw ExpenseError.Invalid()
            val current = expenses[expenseId] ?: throw ExpenseError.NotFound()
            val updated = current.copy(title = title.trim(), note = note.trim())
            expenses[expenseId] = updated
            updated
        }

    override suspend fun duplicateExpense(expenseId: String): ExpenseDto =
        networkSimulator.run {
            val current = expenses[expenseId] ?: throw ExpenseError.NotFound()
            val id = "exp_custom_${nextCustomId.getAndIncrement()}"
            val copy = current.copy(
                id = id,
                title = "${current.title} (cópia)",
                isPaid = false,
                recordedOnLabel = "hoje",
            )
            expenses[id] = copy
            copy
        }

    override suspend fun removeExpense(expenseId: String): ExpenseDto =
        networkSimulator.run {
            expenses.remove(expenseId) ?: throw ExpenseError.NotFound()
        }

    fun resetPaidState() {
        seedFromExpenseSeed()
        nextCustomId.set(1)
    }

    private fun seedFromExpenseSeed() {
        expenses.clear()
        ExpenseSeed.expenses.forEach { expenses[it.id] = it }
    }

    private fun currentExpenses(): List<ExpenseDto> =
        expenses.values.sortedBy { it.recordedOnLabel }
}
