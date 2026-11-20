package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.fakes.FakeExpenseRepository
import com.contaconjunta.core.split.data.mock.HouseholdSeed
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
class ExpenseListPayerFilterTest {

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
    fun onCyclePayerFilter_filtersByPaidByMember() = runTest(dispatcher) {
        val expenses = listOf(
            expense("1", HouseholdSeed.MEMBER_ANA, "Ana"),
            expense("2", HouseholdSeed.MEMBER_BRUNO, "Bruno"),
            expense("3", HouseholdSeed.MEMBER_ANA, "Ana"),
        )
        val viewModel = ExpenseListViewModel(
            FakeExpenseRepository(result = Result.success(expenses)),
            FakeSplitRuleRepository(),
        )
        advanceUntilIdle()

        viewModel.onCyclePayerFilter()
        var state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.payerFilterId).isEqualTo(HouseholdSeed.MEMBER_ANA)
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("1", "3")

        viewModel.onCyclePayerFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.payerFilterId).isEqualTo(HouseholdSeed.MEMBER_BRUNO)
        assertThat(state.content.visibleExpenses.map { it.id }).containsExactly("2")

        viewModel.onCyclePayerFilter()
        state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.payerFilterId).isNull()
    }

    private fun expense(id: String, memberId: String, label: String) = ExpenseSummary(
        id = id,
        title = id,
        categoryLabel = "Outros",
        amountMinor = 1_000,
        paidByMemberId = memberId,
        paidByLabel = label,
        isPaid = false,
        recordedOnLabel = "01 nov",
        monthKey = "2025-11",
    )
}
