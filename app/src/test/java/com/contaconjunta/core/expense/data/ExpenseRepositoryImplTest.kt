package com.contaconjunta.core.expense.data

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.data.mock.MockExpenseApi
import com.contaconjunta.core.expense.domain.ExpenseError
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class ExpenseRepositoryImplTest {

    @Test
    fun listExpenses_returnsSeededSummaries() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = ExpenseRepositoryImpl(MockExpenseApi(simulator))

        val result = repository.listExpenses()

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrThrow()).isNotEmpty()
        assertThat(result.getOrThrow().map { it.id }).contains("exp_rent")
        assertThat(result.getOrThrow().first { it.id == "exp_rent" }.amountMinor).isEqualTo(250_000L)
    }

    @Test
    fun listExpenses_mapsForcedFailureToUnavailable() = runTest {
        val simulator = DemoNetworkSimulator().apply {
            latencyMillis = 0
            forceFailure = true
        }
        val repository = ExpenseRepositoryImpl(MockExpenseApi(simulator))

        val result = repository.listExpenses()

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(ExpenseError.Unavailable::class.java)
    }
}
