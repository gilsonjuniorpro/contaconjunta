package com.contaconjunta.core.expense.fakes

import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseSummary

class FakeExpenseRepository(
    private var result: Result<List<ExpenseSummary>> = Result.success(emptyList()),
) : ExpenseRepository {
    var listCalls: Int = 0
        private set

    fun setResult(value: Result<List<ExpenseSummary>>) {
        result = value
    }

    override suspend fun listExpenses(): Result<List<ExpenseSummary>> {
        listCalls += 1
        return result
    }
}
