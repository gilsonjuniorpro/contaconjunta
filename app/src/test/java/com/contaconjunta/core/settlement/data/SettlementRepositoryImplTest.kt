package com.contaconjunta.core.settlement.data

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.settlement.data.mock.MockSettlementApi
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Test

class SettlementRepositoryImplTest {

    @Test
    fun recordSettlement_appendsTransfer() = runTest {
        val simulator = DemoNetworkSimulator().apply { latencyMillis = 0 }
        val repository = SettlementRepositoryImpl(MockSettlementApi(simulator))

        val transfer = repository.recordSettlement(
            fromMemberId = HouseholdSeed.MEMBER_BRUNO,
            fromLabel = "Bruno",
            toMemberId = HouseholdSeed.MEMBER_ANA,
            toLabel = "Ana",
            amountMinor = 3_000,
        ).getOrThrow()

        assertThat(transfer.amountMinor).isEqualTo(3_000)
        assertThat(repository.listSettlements().getOrThrow()).hasSize(1)
    }
}
