package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseError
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
class ExpenseListViewModelTest {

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
    fun init_exposesSuccessWhenLedgerHasItems() = runTest(dispatcher) {
        val repository = FakeExpenseRepository(
            result = Result.success(
                listOf(
                    ExpenseSummary(
                        id = "1",
                        title = "Aluguel",
                        categoryLabel = "Moradia",
                        amountMinor = 250_000L,
                        paidByMemberId = "member_ana",
                        paidByLabel = "Ana",
                        isPaid = true,
                        recordedOnLabel = "01 nov",
                    ),
                ),
            ),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state).isInstanceOf(ExpenseListUiState.Success::class.java)
        assertThat((state as ExpenseListUiState.Success).content.expenses).hasSize(1)
    }

    @Test
    fun init_exposesEmptyWhenLedgerIsEmpty() = runTest(dispatcher) {
        val viewModel = ExpenseListViewModel(FakeExpenseRepository(), FakeSplitRuleRepository())
        advanceUntilIdle()
        assertThat(viewModel.uiState.value).isEqualTo(ExpenseListUiState.Empty)
    }

    @Test
    fun refresh_exposesUnavailableError() = runTest(dispatcher) {
        val repository = FakeExpenseRepository(
            result = Result.failure(ExpenseError.Unavailable()),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        val state = viewModel.uiState.value as ExpenseListUiState.Error
        assertThat(state.reason).isEqualTo(ExpenseListErrorReason.UNAVAILABLE)
        assertThat(state.canRetry).isTrue()
    }
}
