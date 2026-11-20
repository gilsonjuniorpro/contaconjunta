package com.contaconjunta.feature.organizer.close

import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.fakes.FakeExpenseRepository
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.month.fakes.FakeMonthCycleRepository
import com.contaconjunta.core.settlement.fakes.FakeSettlementRepository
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
class OrganizerCloseViewModelTest {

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
    fun init_exposesCloseBlockedWhenPendingExists() = runTest(dispatcher) {
        val repository = FakeExpenseRepository(
            result = Result.success(
                listOf(
                    ExpenseSummary(
                        id = "1",
                        title = "Luz",
                        categoryLabel = "Utilidades",
                        amountMinor = 10_000,
                        paidByMemberId = HouseholdSeed.MEMBER_ANA,
                        paidByLabel = "Ana",
                        isPaid = false,
                        recordedOnLabel = "01 nov",
                    ),
                ),
            ),
        )
        val viewModel = OrganizerCloseViewModel(repository, FakeSplitRuleRepository(), FakeSettlementRepository(), FakeMonthCycleRepository())
        advanceUntilIdle()

        val state = viewModel.uiState.value as OrganizerCloseUiState.Success
        assertThat(state.content.pendingCount).isEqualTo(1)
        assertThat(state.content.canCloseMonth).isFalse()
        assertThat(state.content.splitRule.id).isEqualTo(HouseholdSeed.equalSplit.id)
    }

    @Test
    fun init_exposesCloseReadyWhenAllPaid() = runTest(dispatcher) {
        val repository = FakeExpenseRepository(
            result = Result.success(
                listOf(
                    ExpenseSummary(
                        id = "1",
                        title = "Aluguel",
                        categoryLabel = "Moradia",
                        amountMinor = 10_000,
                        paidByMemberId = HouseholdSeed.MEMBER_ANA,
                        paidByLabel = "Ana",
                        isPaid = true,
                        recordedOnLabel = "01 nov",
                    ),
                ),
            ),
        )
        val viewModel = OrganizerCloseViewModel(repository, FakeSplitRuleRepository(), FakeSettlementRepository(), FakeMonthCycleRepository())
        advanceUntilIdle()

        val state = viewModel.uiState.value as OrganizerCloseUiState.Success
        assertThat(state.content.canCloseMonth).isTrue()
        assertThat(state.content.paidCount).isEqualTo(1)
    }

    @Test
    fun refresh_exposesRetryableError() = runTest(dispatcher) {
        val viewModel = OrganizerCloseViewModel(
            FakeExpenseRepository(result = Result.failure(ExpenseError.Unavailable())),
            FakeSplitRuleRepository(), FakeSettlementRepository(), FakeMonthCycleRepository(),
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value as OrganizerCloseUiState.Error
        assertThat(state.canRetry).isTrue()
    }
}
