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
class ExpenseListFilteredEmptyTest {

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
    fun statusFilter_marksFilteredEmptyWhenNoPaidExpenses() = runTest(dispatcher) {
        val expenses = listOf(
            expense("1", isPaid = false),
            expense("2", isPaid = false),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        viewModel.onCycleStatusFilter() // ALL -> PENDING
        viewModel.onCycleStatusFilter() // PENDING -> PAID
        val state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.statusFilter).isEqualTo(ExpenseStatusFilter.PAID)
        assertThat(state.content.visibleExpenses).isEmpty()
        assertThat(state.content.isFilteredEmpty).isTrue()
        assertThat(state.content.hasActiveListFilters).isTrue()
    }

    private fun expense(id: String, isPaid: Boolean) = ExpenseSummary(
        id = id,
        title = id,
        categoryLabel = "Mercado",
        amountMinor = 1_000,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = isPaid,
        recordedOnLabel = "01 nov",
        monthKey = "2025-11",
    )
}
