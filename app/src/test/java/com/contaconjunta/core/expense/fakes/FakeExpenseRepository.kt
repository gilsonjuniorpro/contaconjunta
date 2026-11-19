package com.contaconjunta.core.expense.fakes

import com.contaconjunta.core.expense.domain.AddExpenseInput
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseSummary

class FakeExpenseRepository(
    private var result: Result<List<ExpenseSummary>> = Result.success(emptyList()),
    private var markResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var reopenResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var addResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var removeResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
) : ExpenseRepository {
    var listCalls: Int = 0
        private set
    var markCalls: Int = 0
        private set
    var reopenCalls: Int = 0
        private set
    var addCalls: Int = 0
        private set
    var removeCalls: Int = 0
        private set
    var lastMarkedId: String? = null
        private set
    var lastReopenedId: String? = null
        private set
    var lastAddInput: AddExpenseInput? = null
        private set
    var lastRemovedId: String? = null
        private set

    fun setResult(value: Result<List<ExpenseSummary>>) {
        result = value
    }

    fun setMarkResult(value: Result<ExpenseSummary>) {
        markResult = value
    }

    fun setReopenResult(value: Result<ExpenseSummary>) {
        reopenResult = value
    }

    fun setAddResult(value: Result<ExpenseSummary>) {
        addResult = value
    }

    fun setRemoveResult(value: Result<ExpenseSummary>) {
        removeResult = value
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

    override suspend fun reopenExpense(expenseId: String): Result<ExpenseSummary> {
        reopenCalls += 1
        lastReopenedId = expenseId
        return reopenResult
    }

    override suspend fun addExpense(input: AddExpenseInput): Result<ExpenseSummary> {
        addCalls += 1
        lastAddInput = input
        return addResult
    }

    override suspend fun removeExpense(expenseId: String): Result<ExpenseSummary> {
        removeCalls += 1
        lastRemovedId = expenseId
        return removeResult
    }
}
