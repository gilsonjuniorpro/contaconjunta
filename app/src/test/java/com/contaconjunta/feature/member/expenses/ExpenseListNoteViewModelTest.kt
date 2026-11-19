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
class ExpenseListNoteViewModelTest {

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
    fun onDraftNoteChanged_updatesSuccessContent() = runTest(dispatcher) {
        val repository = FakeExpenseRepository(
            result = Result.success(
                listOf(
                    ExpenseSummary(
                        id = "1",
                        title = "Aluguel",
                        categoryLabel = "Moradia",
                        amountMinor = 100,
                        paidByMemberId = "member_ana",
                        paidByLabel = "Ana",
                        isPaid = true,
                        recordedOnLabel = "01 nov",
                        note = "seed",
                    ),
                ),
            ),
        )
        val viewModel = ExpenseListViewModel(repository, FakeSplitRuleRepository())
        advanceUntilIdle()

        viewModel.onDraftNoteChanged("nova nota")
        val state = viewModel.uiState.value as ExpenseListUiState.Success
        assertThat(state.content.draftNote).isEqualTo("nova nota")
    }
}
