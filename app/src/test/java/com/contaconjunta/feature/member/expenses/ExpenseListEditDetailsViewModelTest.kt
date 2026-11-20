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
class ExpenseListEditDetailsViewModelTest {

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
    fun onSaveEditDetails_updatesTitleAndNote() = runTest(dispatcher) {
        val expense = ExpenseSummary(
            id = "exp_1",
            title = "Luz",
            categoryLabel = "Utilidades",
            amountMinor = 10_000,
            paidByMemberId = "member_ana",
            paidByLabel = "Ana",
            isPaid = false,
            recordedOnLabel = "01 nov",
            note = "antiga",
        )
        val repository = FakeExpenseRepository(
            result = Result.success(listOf(expense)),
            updateDetailsResult = Result.success(
                expense.copy(title = "Conta de luz", note = "nova"),
            ),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        viewModel.onStartEditDetails("exp_1", "Luz", "antiga")
        viewModel.onDraftEditTitleChanged("Conta de luz")
        viewModel.onDraftEditNoteChanged("nova")
        viewModel.onSaveEditDetails()
        advanceUntilIdle()

        assertThat(repository.updateDetailsCalls).isEqualTo(1)
        assertThat(repository.lastUpdatedDetailsId).isEqualTo("exp_1")
        assertThat(repository.lastUpdatedTitle).isEqualTo("Conta de luz")
        assertThat(repository.lastUpdatedNote).isEqualTo("nova")
    }
}
