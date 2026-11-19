package com.contaconjunta.core.expense.fakes

import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseSummary

class FakeExpenseRepository(
    private var result: Result<List<ExpenseSummary>> = Result.success(emptyList()),
    private var markResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
) : ExpenseRepository {
    var listCalls: Int = 0
        private set
    var markCalls: Int = 0
        private set
    var lastMarkedId: String? = null
        private set

    fun setResult(value: Result<List<ExpenseSummary>>) {
        result = value
    }

    fun setMarkResult(value: Result<ExpenseSummary>) {
        markResult = value
    }

    override suspend fun listExpenses(): Result<List<ExpenseSummary>> {
        listCalls += 1
        return result
    }

    override suspend fun markExpensePaid(expenseId: String): Result<ExpenseSummary> {
        markCalls += 1
        lastMarkedId = expenseId
        return markResult
    }
}
