package com.contaconjunta.core.expense.domain

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.data.ExpenseRepositoryImpl
import com.contaconjunta.core.expense.data.mock.MockExpenseApi
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ExpenseNoteTest {

    @Test
    fun seedExpenses_includeNotesWhereConfigured() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = ExpenseRepositoryImpl(MockExpenseApi(simulator))

        val rent = repository.listExpenses().getOrThrow().first { it.id == "exp_rent" }
        assertThat(rent.note).isEqualTo("Contrato do apto 42")
    }

    @Test
    fun addExpense_persistsOptionalNote() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = ExpenseRepositoryImpl(MockExpenseApi(simulator))

        val added = repository.addExpense(
            AddExpenseInput(
                title = "Farmácia",
                categoryLabel = "Saúde",
                amountMinor = 2_000,
                paidByMemberId = HouseholdSeed.MEMBER_BRUNO,
                paidByLabel = "Bruno",
                note = "Remédio da gripe",
            ),
        ).getOrThrow()

        assertThat(added.note).isEqualTo("Remédio da gripe")
    }
}
