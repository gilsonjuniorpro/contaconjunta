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
class ExpenseListFavoriteCategoryTest {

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
    fun toggleFavorite_pinsCategoryFirstInCycle() = runTest(dispatcher) {
        val expenses = listOf(
            expense("1", "Lazer"),
            expense("2", "Mercado"),
            expense("3", "Utilidades"),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        viewModel.onCycleCategoryFilter() // Lazer
        viewModel.onCycleCategoryFilter() // Mercado
        viewModel.onToggleFavoriteCategory()
        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.favoriteCategory).isEqualTo("Mercado")
        assertThat(state.content.availableCategories)
            .containsExactly("Mercado", "Lazer", "Utilidades")
            .inOrder()

        // Mercado (0) -> Lazer -> Utilidades -> null -> Mercado
        viewModel.onCycleCategoryFilter()
        viewModel.onCycleCategoryFilter()
        viewModel.onCycleCategoryFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.categoryFilter).isNull()

        viewModel.onCycleCategoryFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.categoryFilter).isEqualTo("Mercado")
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
        monthKey = "2025-11",
    )
}
