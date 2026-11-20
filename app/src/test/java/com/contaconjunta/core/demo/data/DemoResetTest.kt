package com.contaconjunta.core.demo.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.demo.domain.DemoProfile
import com.contaconjunta.core.expense.data.ExpenseRepositoryImpl
import com.contaconjunta.core.expense.data.mock.MockExpenseApi
import com.contaconjunta.core.settlement.data.mock.MockSettlementApi
import com.contaconjunta.core.split.data.mock.MockSplitRuleApi
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class DemoResetTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun resetDemo_clearsProfileAndRestoresPaidState() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val expenseApi = MockExpenseApi(simulator)
        val repository = createSessionRepository(expenseApi)
        val expenses = ExpenseRepositoryImpl(expenseApi)

        repository.selectProfile(DemoProfile.MEMBER)
        expenses.markExpensePaid("exp_power").getOrThrow()
        assertThat(expenses.listExpenses().getOrThrow().first { it.id == "exp_power" }.isPaid).isTrue()

        repository.resetDemo()

        assertThat(repository.activeProfile.first()).isNull()
        assertThat(expenses.listExpenses().getOrThrow().first { it.id == "exp_power" }.isPaid).isFalse()
    }

    private fun TestScope.createSessionRepository(
        expenseApi: MockExpenseApi,
    ): DemoSessionRepositoryImpl {
        val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = {
                temporaryFolder.newFile("demo_reset_${System.nanoTime()}.preferences_pb")
            },
        )
        return DemoSessionRepositoryImpl(
            dataSource = DemoSessionPreferencesDataSource(dataStore),
            expenseApi = expenseApi,
            splitRuleApi = MockSplitRuleApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
            settlementApi = MockSettlementApi(DemoNetworkSimulator().apply { latencyMillis = 0 }),
            monthCycleApi = com.contaconjunta.core.month.data.mock.MockMonthCycleApi(
                DemoNetworkSimulator().apply { latencyMillis = 0 },
            ),
        )
    }
}
