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
class ExpenseListFilterTest {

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
    fun onCycleStatusFilter_cyclesAllPendingPaid() = runTest(dispatcher) {
        val expenses = listOf(
            summary("pending", isPaid = false),
            summary("paid", isPaid = true),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.statusFilter).isEqualTo(ExpenseStatusFilter.ALL)
        assertThat(state.content.visibleExpenses).hasSize(2)

        viewModel.onCycleStatusFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.statusFilter).isEqualTo(ExpenseStatusFilter.PENDING)
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("pending")

        viewModel.onCycleStatusFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.statusFilter).isEqualTo(ExpenseStatusFilter.PAID)
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("paid")

        viewModel.onCycleStatusFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.statusFilter).isEqualTo(ExpenseStatusFilter.ALL)
    }

    private fun summary(id: String, isPaid: Boolean) = ExpenseSummary(
        id = id,
        title = id,
        categoryLabel = "Teste",
        amountMinor = 1_000,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = isPaid,
        recordedOnLabel = "01 nov",
    )
}
