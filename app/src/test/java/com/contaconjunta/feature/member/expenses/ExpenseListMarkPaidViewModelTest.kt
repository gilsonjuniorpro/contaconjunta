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
class ExpenseListMarkPaidViewModelTest {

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
    fun onMarkPaid_refreshesListAfterSuccess() = runTest(dispatcher) {
        val pending = ExpenseSummary(
            id = "exp_power",
            title = "Conta de luz",
            categoryLabel = "Utilidades",
            amountMinor = 18_990L,
            paidByMemberId = "member_bruno",
            paidByLabel = "Bruno",
            isPaid = false,
            recordedOnLabel = "05 nov",
        )
        val paid = pending.copy(isPaid = true)
        val repository = FakeExpenseRepository(
            result = Result.success(listOf(pending)),
            markResult = Result.success(paid),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        repository.setResult(Result.success(listOf(paid)))
        viewModel.onMarkPaid("exp_power")
        advanceUntilIdle()

        assertThat(repository.markCalls).isEqualTo(1)
        assertThat(repository.lastMarkedId).isEqualTo("exp_power")
        assertThat(repository.listCalls).isEqualTo(2)
        val state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.expenses.single().isPaid).isTrue()
    }
}
