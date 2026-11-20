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
class ExpenseListClearFiltersTest {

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
    fun onClearListFilters_resetsStatusCategoryPayerAndQuery() = runTest(dispatcher) {
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(
                result = Result.success(
                    listOf(
                        ExpenseSummary(
                            id = "a",
                            title = "Aluguel",
                            categoryLabel = "Moradia",
                            amountMinor = 1_000,
                            paidByMemberId = "member_ana",
                            paidByLabel = "Ana",
                            isPaid = false,
                            recordedOnLabel = "01 nov",
                            monthKey = "2025-11",
                        ),
                    ),
                ),
            ),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        viewModel.onCycleStatusFilter()
        viewModel.onCycleCategoryFilter()
        viewModel.onCyclePayerFilter()
        viewModel.onTitleQueryChanged("alu")

        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.hasActiveListFilters).isTrue()

        viewModel.onClearListFilters()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.statusFilter).isEqualTo(ExpenseStatusFilter.ALL)
        assertThat(state.content.categoryFilter).isNull()
        assertThat(state.content.payerFilterId).isNull()
        assertThat(state.content.titleQuery).isEmpty()
        assertThat(state.content.hasActiveListFilters).isFalse()
    }
}
