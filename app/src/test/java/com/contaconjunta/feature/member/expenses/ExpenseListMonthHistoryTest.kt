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
class ExpenseListMonthHistoryTest {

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
    fun onCycleMonth_filtersExpensesAndTotalsBySelectedMonth() = runTest(dispatcher) {
        val expenses = listOf(
            expense("oct", "2025-10", 9_900),
            expense("nov-a", "2025-11", 10_000),
            expense("nov-b", "2025-11", 5_000),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.selectedMonthKey).isEqualTo("2025-11")
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("nov-a", "nov-b")
        assertThat(state.content.totals.total.amountMinor).isEqualTo(15_000)
        assertThat(state.content.selectedMonthLabel).isEqualTo("Novembro 2025")

        viewModel.onCycleMonth()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.selectedMonthKey).isEqualTo("2025-10")
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("oct")
        assertThat(state.content.totals.total.amountMinor).isEqualTo(9_900)
        assertThat(state.content.selectedMonthLabel).isEqualTo("Outubro 2025")

        viewModel.onCycleMonth()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.selectedMonthKey).isEqualTo("2025-11")
    }

    private fun expense(id: String, monthKey: String, amountMinor: Long) = ExpenseSummary(
        id = id,
        title = id,
        categoryLabel = "Utilidades",
        amountMinor = amountMinor,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = false,
        recordedOnLabel = "01",
        monthKey = monthKey,
    )
}
