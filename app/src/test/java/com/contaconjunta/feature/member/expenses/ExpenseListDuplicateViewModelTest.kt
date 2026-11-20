package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.fakes.FakeExpenseRepository
import com.contaconjunta.core.split.fakes.FakeSplitRuleRepository
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseListDuplicateViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun onDuplicateExpense_callsRepositoryAndRefreshes() = runTest(dispatcher) {
        val expense = ExpenseSummary(
            id = "exp_1",
            title = "Internet",
            categoryLabel = "Utilidades",
            amountMinor = 12_990,
            paidByMemberId = "member_bruno",
            paidByLabel = "Bruno",
            isPaid = true,
            recordedOnLabel = "10 nov",
        )
        val repository = FakeExpenseRepository(
            result = Result.success(listOf(expense)),
            duplicateResult = Result.success(expense.copy(id = "exp_2", isPaid = false)),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        viewModel.onDuplicateExpense("exp_1")
        advanceUntilIdle()

        assertThat(repository.duplicateCalls).isEqualTo(1)
        assertThat(repository.lastDuplicatedId).isEqualTo("exp_1")
        assertThat(repository.listCalls).isAtLeast(2)
    }
}
