package com.contaconjunta.feature.organizer.close

import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.fakes.FakeExpenseRepository
import com.contaconjunta.core.month.domain.MonthCycle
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
class OrganizerReopenMonthViewModelTest {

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
    fun onReopenMonth_opensClosedCycle() = runTest(dispatcher) {
        val monthCycle = FakeMonthCycleRepository(
            cycle = MonthCycle(
                monthKey = "2025-11",
                label = "Novembro 2025",
                isClosed = true,
            ),
        )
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
        assertThat(before.content.isMonthClosed).isTrue()

        viewModel.onReopenMonth()
        advanceUntilIdle()

        assertThat(monthCycle.reopenCalls).isEqualTo(1)
        val after = viewModel.uiState.value as OrganizerCloseUiState.Success
        assertThat(after.content.isMonthClosed).isFalse()
        assertThat(after.content.canCloseMonth).isTrue()
    }
}
