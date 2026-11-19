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
class ExpenseListCategoryFilterTest {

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
    fun onCycleCategoryFilter_cyclesCategoriesThenClears() = runTest(dispatcher) {
        val expenses = listOf(
            expense("1", "Moradia"),
            expense("2", "Utilidades"),
            expense("3", "Moradia"),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.categoryFilter).isNull()
        assertThat(state.content.visibleExpenses).hasSize(3)

        viewModel.onCycleCategoryFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.categoryFilter).isEqualTo("Moradia")
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("1", "3")

        viewModel.onCycleCategoryFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.categoryFilter).isEqualTo("Utilidades")
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("2")

        viewModel.onCycleCategoryFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.categoryFilter).isNull()
    }

    private fun expense(id: String, category: String) = ExpenseSummary(
        id = id,
        title = id,
        categoryLabel = category,
        amountMinor = 1_000,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = false,
        recordedOnLabel = "01 nov",
    )
}
