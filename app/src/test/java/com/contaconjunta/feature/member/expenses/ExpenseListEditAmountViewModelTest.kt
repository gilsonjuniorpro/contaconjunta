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
class ExpenseListEditAmountViewModelTest {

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
    fun onSaveEditAmount_updatesRepositoryWithMinorUnits() = runTest(dispatcher) {
        val expense = ExpenseSummary(
            id = "exp_power",
            title = "Luz",
            categoryLabel = "Utilidades",
            amountMinor = 18_990,
            paidByMemberId = "member_bruno",
            paidByLabel = "Bruno",
            isPaid = false,
            recordedOnLabel = "05 nov",
        )
        val repository = FakeExpenseRepository(
            result = Result.success(listOf(expense)),
            updateAmountResult = Result.success(expense.copy(amountMinor = 20_000)),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        viewModel.onStartEditAmount("exp_power", 18_990)
        viewModel.onDraftEditAmountChanged("200")
        viewModel.onSaveEditAmount()
        advanceUntilIdle()

        assertThat(repository.updateAmountCalls).isEqualTo(1)
        assertThat(repository.lastUpdatedAmountId).isEqualTo("exp_power")
        assertThat(repository.lastUpdatedAmountMinor).isEqualTo(20_000)
        assertThat(repository.listCalls).isAtLeast(2)
    }
}
