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
class ExpenseListNewBadgeTest {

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
    fun newExpenseCount_countsOnlyTodayLabels() = runTest(dispatcher) {
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(
                result = Result.success(
                    listOf(
                        expense("a", "hoje"),
                        expense("b", "01 nov"),
                        expense("c", "hoje"),
                    ),
                ),
            ),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.newExpenseCount).isEqualTo(2)
        assertThat(state.content.monthExpenses.first { it.id == "a" }.isNewExpense).isTrue()
        assertThat(state.content.monthExpenses.first { it.id == "b" }.isNewExpense).isFalse()
    }

    private fun expense(id: String, recordedOnLabel: String) = ExpenseSummary(
        id = id,
        title = "Item $id",
        categoryLabel = "Outros",
        amountMinor = 1_000,
        paidByMemberId = "member_ana",
        paidByLabel = "Ana",
        isPaid = false,
        recordedOnLabel = recordedOnLabel,
        monthKey = "2025-11",
    )
}
