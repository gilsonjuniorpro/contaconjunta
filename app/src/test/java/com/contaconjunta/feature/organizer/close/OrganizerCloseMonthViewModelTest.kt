package com.contaconjunta.feature.organizer.close

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.fakes.FakeExpenseRepository
import com.contaconjunta.core.month.fakes.FakeMonthCycleRepository
import com.contaconjunta.core.settlement.fakes.FakeSettlementRepository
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
class OrganizerCloseMonthViewModelTest {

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
    fun onCloseMonth_locksCycleWhenReady() = runTest(dispatcher) {
        val monthCycle = FakeMonthCycleRepository()
        val viewModel = OrganizerCloseViewModel(
            FakeExpenseRepository(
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
            ),
            FakeSplitRuleRepository(),
            FakeSettlementRepository(),
            monthCycle,
        )
        advanceUntilIdle()

        val before = viewModel.uiState.value as OrganizerCloseUiState.Success
        assertThat(before.content.canCloseMonth).isTrue()
        assertThat(before.content.isMonthClosed).isFalse()

        viewModel.onCloseMonth()
        advanceUntilIdle()

        assertThat(monthCycle.closeCalls).isEqualTo(1)
        val after = viewModel.uiState.value as OrganizerCloseUiState.Success
        assertThat(after.content.isMonthClosed).isTrue()
        assertThat(after.content.canCloseMonth).isFalse()
    }

    @Test
    fun onCloseMonth_ignoredWhenPendingExists() = runTest(dispatcher) {
        val monthCycle = FakeMonthCycleRepository()
        val viewModel = OrganizerCloseViewModel(
            FakeExpenseRepository(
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
            ),
            FakeSplitRuleRepository(),
            FakeSettlementRepository(),
            monthCycle,
        )
        advanceUntilIdle()

        viewModel.onCloseMonth()
        advanceUntilIdle()

        assertThat(monthCycle.closeCalls).isEqualTo(0)
    }
}
