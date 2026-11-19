package com.contaconjunta.core.expense.data

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.data.mock.MockExpenseApi
import com.contaconjunta.core.expense.domain.AddExpenseInput
import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AddExpenseRepositoryTest {

    @Test
    fun addExpense_appendsPendingItemToLedger() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = ExpenseRepositoryImpl(MockExpenseApi(simulator))

        val added = repository.addExpense(
            AddExpenseInput(
                title = "Farmácia",
                categoryLabel = "Saúde",
                amountMinor = 4_500,
                paidByMemberId = HouseholdSeed.MEMBER_BRUNO,
                paidByLabel = "Bruno",
            ),
        )

        assertThat(added.isSuccess).isTrue()
        assertThat(added.getOrThrow().isPaid).isFalse()
        assertThat(added.getOrThrow().amountMinor).isEqualTo(4_500)
        assertThat(repository.listExpenses().getOrThrow().map { it.title }).contains("Farmácia")
    }

    @Test
    fun addExpense_blankTitle_mapsToInvalid() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = ExpenseRepositoryImpl(MockExpenseApi(simulator))

        val result = repository.addExpense(
            AddExpenseInput(
                title = "  ",
                categoryLabel = "Outros",
                amountMinor = 1_000,
                paidByMemberId = HouseholdSeed.MEMBER_BRUNO,
                paidByLabel = "Bruno",
            ),
        )

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(ExpenseError.Invalid::class.java)
    }
}
