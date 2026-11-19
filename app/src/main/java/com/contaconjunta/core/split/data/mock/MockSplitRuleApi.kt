package com.contaconjunta.core.split.data.mock

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.split.domain.SplitRule
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockSplitRuleApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) {
    @Volatile
    private var activeRuleId: String = SplitRuleCatalog.equal.id

    suspend fun currentRule(): SplitRule =
        networkSimulator.run {
            SplitRuleCatalog.all.first { it.id == activeRuleId }
        }

    suspend fun cycleRule(): SplitRule =
        networkSimulator.run {
            val rules = SplitRuleCatalog.all
            val index = rules.indexOfFirst { it.id == activeRuleId }
            val next = rules[(index + 1) % rules.size]
            activeRuleId = next.id
            next
        }

    fun reset() {
        activeRuleId = SplitRuleCatalog.equal.id
    }
}
