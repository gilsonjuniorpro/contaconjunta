package com.contaconjunta.core.expense.data

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.data.mock.MockExpenseApi
import com.contaconjunta.core.expense.domain.ExpenseError
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class MarkExpensePaidRepositoryTest {

    @Test
    fun markExpensePaid_flipsPendingExpenseAndKeepsListInSync() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val api = MockExpenseApi(simulator)
        val repository = ExpenseRepositoryImpl(api)

        val marked = repository.markExpensePaid("exp_power")
        assertThat(marked.isSuccess).isTrue()
        assertThat(marked.getOrThrow().isPaid).isTrue()

        val listed = repository.listExpenses().getOrThrow()
        assertThat(listed.first { it.id == "exp_power" }.isPaid).isTrue()
    }

    @Test
    fun markExpensePaid_unknownId_mapsToNotFound() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = ExpenseRepositoryImpl(MockExpenseApi(simulator))

        val result = repository.markExpensePaid("missing")

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(ExpenseError.NotFound::class.java)
    }
}
