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
class OrganizerSettlementViewModelTest {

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
    fun onRecordSuggestedSettlement_persistsTransfer() = runTest(dispatcher) {
        val settlements = FakeSettlementRepository()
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
            settlements,
            FakeMonthCycleRepository(),
        )
        advanceUntilIdle()

        val before = viewModel.uiState.value as OrganizerCloseUiState.Success
        assertThat(before.content.suggestedSettlement).isNotNull()

        viewModel.onRecordSuggestedSettlement()
        advanceUntilIdle()

        assertThat(settlements.recordCalls).isEqualTo(1)
        val after = viewModel.uiState.value as OrganizerCloseUiState.Success
        assertThat(after.content.settlements).hasSize(1)
    }
}
