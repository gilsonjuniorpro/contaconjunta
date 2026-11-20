package com.contaconjunta.core.demo.data

import com.contaconjunta.core.demo.domain.DemoProfile
import com.contaconjunta.core.demo.domain.DemoSessionRepository
import com.contaconjunta.core.expense.data.mock.MockExpenseApi
import com.contaconjunta.core.month.data.mock.MockMonthCycleApi
import com.contaconjunta.core.settlement.data.mock.MockSettlementApi
import com.contaconjunta.core.split.data.mock.MockSplitRuleApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DemoSessionRepositoryImpl @Inject constructor(
    private val dataSource: DemoSessionPreferencesDataSource,
    private val expenseApi: MockExpenseApi,
    private val splitRuleApi: MockSplitRuleApi,
    private val settlementApi: MockSettlementApi,
    private val monthCycleApi: MockMonthCycleApi,
) : DemoSessionRepository {
    override val activeProfile: Flow<DemoProfile?> =
        dataSource.activeProfileKey.map(DemoProfile::fromStorageKey)

    override suspend fun selectProfile(profile: DemoProfile) {
        dataSource.setActiveProfileKey(profile.storageKey)
    }

    override suspend fun clearProfile() {
        dataSource.clearActiveProfileKey()
    }

    override suspend fun resetDemo() {
        expenseApi.resetPaidState()
        splitRuleApi.reset()
        settlementApi.reset()
        monthCycleApi.reset()
        dataSource.clearActiveProfileKey()
    }
}
