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
class ExpenseListPreferredCategoryTest {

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
    fun onCyclePreferredCategory_advancesThroughAvailableOptions() = runTest(dispatcher) {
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

        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.preferredCategory).isEqualTo("Outros")

        viewModel.onCyclePreferredCategory()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.preferredCategory).isEqualTo("Moradia")

        viewModel.onCyclePreferredCategory()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.preferredCategory).isEqualTo("Outros")
    }
}
