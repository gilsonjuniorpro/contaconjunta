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
class OrganizerRemoveExpenseViewModelTest {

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
    fun onRemoveExpense_callsRepositoryAndRefreshes() = runTest(dispatcher) {
        val expense = ExpenseSummary(
            id = "exp_stream",
            title = "Streaming",
            categoryLabel = "Lazer",
            amountMinor = 5_590,
            paidByMemberId = HouseholdSeed.MEMBER_ANA,
            paidByLabel = "Ana",
            isPaid = false,
            recordedOnLabel = "12 nov",
        )
        val repository = FakeExpenseRepository(
            result = Result.success(listOf(expense)),
            removeResult = Result.success(expense),
        )
        val viewModel = OrganizerCloseViewModel(
            repository,
            FakeSplitRuleRepository(),
            FakeSettlementRepository(),
            FakeMonthCycleRepository(),
        )
        advanceUntilIdle()

        viewModel.onRemoveExpense("exp_stream")
        advanceUntilIdle()

        assertThat(repository.removeCalls).isEqualTo(1)
        assertThat(repository.lastRemovedId).isEqualTo("exp_stream")
        assertThat(repository.listCalls).isAtLeast(2)
    }
}
