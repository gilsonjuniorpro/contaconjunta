package com.contaconjunta.core.split.data

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.split.data.mock.MockSplitRuleApi
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SplitRuleRepositoryImplTest {

    @Test
    fun cycleRule_movesBetweenEqualAndAnaHeavy() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = SplitRuleRepositoryImpl(MockSplitRuleApi(simulator))

        assertThat(repository.currentRule().getOrThrow().id).isEqualTo(SplitRuleCatalog.equal.id)

        val next = repository.cycleRule().getOrThrow()
        assertThat(next.id).isEqualTo(SplitRuleCatalog.anaHeavy.id)
        assertThat(next.shares[0].shareBps).isEqualTo(6_000)

        val back = repository.cycleRule().getOrThrow()
        assertThat(back.id).isEqualTo(SplitRuleCatalog.equal.id)
    }
}
