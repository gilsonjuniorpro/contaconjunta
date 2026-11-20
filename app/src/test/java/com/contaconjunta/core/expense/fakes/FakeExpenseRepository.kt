package com.contaconjunta.core.expense.fakes

import com.contaconjunta.core.expense.domain.AddExpenseInput
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseSummary

class FakeExpenseRepository(
    private var result: Result<List<ExpenseSummary>> = Result.success(emptyList()),
    private var markResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var reopenResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var addResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var updateAmountResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var updateDetailsResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
    private var duplicateResult: Result<ExpenseSummary> = Result.failure(IllegalStateException("unset")),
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
    var updateAmountCalls: Int = 0
        private set
    var updateDetailsCalls: Int = 0
        private set
    var duplicateCalls: Int = 0
        private set
    var removeCalls: Int = 0
        private set
    var lastMarkedId: String? = null
        private set
    var lastReopenedId: String? = null
        private set
    var lastAddInput: AddExpenseInput? = null
        private set
    var lastUpdatedAmountId: String? = null
        private set
    var lastUpdatedAmountMinor: Long? = null
        private set
    var lastUpdatedDetailsId: String? = null
        private set
    var lastUpdatedTitle: String? = null
        private set
    var lastUpdatedNote: String? = null
        private set
    var lastDuplicatedId: String? = null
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

    fun setUpdateAmountResult(value: Result<ExpenseSummary>) {
        updateAmountResult = value
    }

    fun setUpdateDetailsResult(value: Result<ExpenseSummary>) {
        updateDetailsResult = value
    }

    fun setDuplicateResult(value: Result<ExpenseSummary>) {
        duplicateResult = value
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

    override suspend fun updateExpenseAmount(
        expenseId: String,
        amountMinor: Long,
    ): Result<ExpenseSummary> {
        updateAmountCalls += 1
        lastUpdatedAmountId = expenseId
        lastUpdatedAmountMinor = amountMinor
        return updateAmountResult
    }

    override suspend fun updateExpenseDetails(
        expenseId: String,
        title: String,
        note: String,
    ): Result<ExpenseSummary> {
        updateDetailsCalls += 1
        lastUpdatedDetailsId = expenseId
        lastUpdatedTitle = title
        lastUpdatedNote = note
        return updateDetailsResult
    }

    override suspend fun duplicateExpense(expenseId: String): Result<ExpenseSummary> {
        duplicateCalls += 1
        lastDuplicatedId = expenseId
        return duplicateResult
    }

    override suspend fun removeExpense(expenseId: String): Result<ExpenseSummary> {
        removeCalls += 1
        lastRemovedId = expenseId
        return removeResult
    }
}
