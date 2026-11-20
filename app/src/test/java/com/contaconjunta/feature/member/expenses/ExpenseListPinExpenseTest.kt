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
class ExpenseListPinExpenseTest {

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
    fun onTogglePinExpense_movesPinnedItemFirst() = runTest(dispatcher) {
        val expenses = listOf(
            expense("a", "Aluguel"),
            expense("b", "Luz"),
            expense("c", "Mercado"),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        viewModel.onTogglePinExpense("c")
        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.pinnedExpenseId).isEqualTo("c")
        assertThat(state.content.visibleExpenses.first().id).isEqualTo("c")

        viewModel.onTogglePinExpense("c")
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.pinnedExpenseId).isNull()
    }

    private fun expense(id: String, title: String) = ExpenseSummary(
        id = id,
        title = title,
        categoryLabel = "Outros",
        amountMinor = 1_000,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = false,
        recordedOnLabel = "01 nov",
        monthKey = "2025-11",
    )
}
