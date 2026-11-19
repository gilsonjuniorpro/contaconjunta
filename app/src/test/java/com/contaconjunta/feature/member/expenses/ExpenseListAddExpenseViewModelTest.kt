package com.contaconjunta.feature.member.expenses

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.fakes.FakeExpenseRepository
import com.contaconjunta.core.split.fakes.FakeSplitRuleRepository
import com.contaconjunta.core.split.data.mock.HouseholdSeed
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
class ExpenseListAddExpenseViewModelTest {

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
    fun onAddExpense_withInvalidDraft_setsFormError() = runTest(dispatcher) {
        val repository = FakeExpenseRepository(
            result = Result.success(listOf(sampleExpense())),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        viewModel.onAddExpense()
        advanceUntilIdle()

        val state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.formError).isTrue()
        assertThat(repository.addCalls).isEqualTo(0)
    }

    @Test
    fun onAddExpense_withValidDraft_refreshesList() = runTest(dispatcher) {
        val created = sampleExpense(id = "new", title = "Farmácia")
        val repository = FakeExpenseRepository(
            result = Result.success(listOf(sampleExpense())),
            addResult = Result.success(created),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        viewModel.onDraftTitleChanged("Farmácia")
        viewModel.onDraftAmountChanged("45")
        repository.setResult(Result.success(listOf(sampleExpense(), created)))
        viewModel.onAddExpense()
        advanceUntilIdle()

        assertThat(repository.addCalls).isEqualTo(1)
        assertThat(repository.lastAddInput?.amountMinor).isEqualTo(4_500)
        assertThat(repository.lastAddInput?.paidByMemberId).isEqualTo(HouseholdSeed.MEMBER_BRUNO)
        val state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.expenses).hasSize(2)
        assertThat(state.content.draftTitle).isEmpty()
    }

    private fun sampleExpense(
        id: String = "1",
        title: String = "Aluguel",
    ) = ExpenseSummary(
        id = id,
        title = title,
        categoryLabel = "Moradia",
        amountMinor = 250_000,
        paidByMemberId = HouseholdSeed.MEMBER_ANA,
        paidByLabel = "Ana",
        isPaid = true,
        recordedOnLabel = "01 nov",
    )
}
