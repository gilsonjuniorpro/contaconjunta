package com.contaconjunta.core.expense.data.mock

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.data.ExpenseDataSource
import com.contaconjunta.core.expense.data.dto.ListExpensesResponseDto
import javax.inject.Inject
import javax.inject.Singleton

/**
 * In-process expense ledger API for the demo environment.
 */
@Singleton
class MockExpenseApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) : ExpenseDataSource {
    override suspend fun listExpenses(): ListExpensesResponseDto =
        networkSimulator.run {
            ListExpensesResponseDto(expenses = ExpenseSeed.expenses)
        }
}
