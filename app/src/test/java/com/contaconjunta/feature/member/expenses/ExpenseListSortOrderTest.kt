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
class ExpenseListSortOrderTest {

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
    fun onCycleSortOrder_sortsByAmountThenTitle() = runTest(dispatcher) {
        val expenses = listOf(
            expense("a", "Zebra", 3_000),
            expense("b", "Aluguel", 9_000),
            expense("c", "Mercado", 1_000),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        viewModel.onCycleSortOrder() // AMOUNT_DESC
        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.sortOrder).isEqualTo(ExpenseSortOrder.AMOUNT_DESC)
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("b", "a", "c").inOrder()

        viewModel.onCycleSortOrder() // AMOUNT_ASC
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("c", "a", "b").inOrder()

        viewModel.onCycleSortOrder() // TITLE
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("b", "c", "a").inOrder()
    }

    private fun expense(id: String, title: String, amountMinor: Long) = ExpenseSummary(
        id = id,
        title = title,
        categoryLabel = "Outros",
        amountMinor = amountMinor,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = false,
        recordedOnLabel = "01 nov",
        monthKey = "2025-11",
    )
}
