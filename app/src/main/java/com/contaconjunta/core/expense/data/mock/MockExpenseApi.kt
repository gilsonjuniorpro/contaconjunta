package com.contaconjunta.core.expense.data.mock

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.data.ExpenseDataSource
import com.contaconjunta.core.expense.data.dto.ExpenseDto
import com.contaconjunta.core.expense.data.dto.ListExpensesResponseDto
import com.contaconjunta.core.expense.domain.ExpenseError
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-process expense ledger API for the demo environment.
 */
@Singleton
class MockExpenseApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : ExpenseDataSource {
    private val paidOverrides = ConcurrentHashMap<String, Boolean>().apply {
        ExpenseSeed.expenses.forEach { put(it.id, it.isPaid) }
    }

    override suspend fun listExpenses(): ListExpensesResponseDto =
        networkSimulator.run {
            ListExpensesResponseDto(expenses = currentExpenses())
        }

    override suspend fun markExpensePaid(expenseId: String): ExpenseDto =
        networkSimulator.run {
            val current = currentExpenses().firstOrNull { it.id == expenseId }
                ?: throw ExpenseError.NotFound()
            paidOverrides[expenseId] = true
            current.copy(isPaid = true)
        }

    fun resetPaidState() {
        paidOverrides.clear()
        ExpenseSeed.expenses.forEach { paidOverrides[it.id] = it.isPaid }
    }

    private fun currentExpenses(): List<ExpenseDto> =
        ExpenseSeed.expenses.map { seed ->
            seed.copy(isPaid = paidOverrides[seed.id] ?: seed.isPaid)
        }
}
