package com.contaconjunta.core.demo.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.demo.domain.DemoProfile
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
class DemoSessionRepositoryImplTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    @Test
    fun selectProfile_persistsAndExposesActiveProfile() = runTest {
        val repository = createRepository()

        assertThat(repository.activeProfile.first()).isNull()

        repository.selectProfile(DemoProfile.MEMBER)

        assertThat(repository.activeProfile.first()).isEqualTo(DemoProfile.MEMBER)
    }

    @Test
    fun clearProfile_removesPersistedSelection() = runTest {
        val repository = createRepository()
        repository.selectProfile(DemoProfile.ORGANIZER)

        repository.clearProfile()

        assertThat(repository.activeProfile.first()).isNull()
    }

    @Test
    fun selectProfile_replacesPreviousSelection() = runTest {
        val repository = createRepository()
        repository.selectProfile(DemoProfile.ORGANIZER)
        repository.selectProfile(DemoProfile.MEMBER)

        assertThat(repository.activeProfile.first()).isEqualTo(DemoProfile.MEMBER)
    }

    private fun TestScope.createRepository(): DemoSessionRepositoryImpl {
        val dataStore: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            scope = backgroundScope,
            produceFile = {
                temporaryFolder.newFile("demo_session_${System.nanoTime()}.preferences_pb")
            },
        )
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        return DemoSessionRepositoryImpl(
            dataSource = DemoSessionPreferencesDataSource(dataStore),
            expenseApi = MockExpenseApi(simulator),
            splitRuleApi = MockSplitRuleApi(simulator),
            settlementApi = MockSettlementApi(simulator),
            monthCycleApi = com.contaconjunta.core.month.data.mock.MockMonthCycleApi(simulator),
        )
    }
}
