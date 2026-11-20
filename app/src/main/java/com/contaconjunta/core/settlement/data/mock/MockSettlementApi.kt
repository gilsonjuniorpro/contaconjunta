package com.contaconjunta.core.settlement.data.mock

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.settlement.domain.SettlementTransfer
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockSettlementApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) {
    private val transfers = CopyOnWriteArrayList<SettlementTransfer>()
    private val nextId = AtomicLong(1)

    suspend fun listSettlements(): List<SettlementTransfer> =
        networkSimulator.run { transfers.toList() }

    suspend fun recordSettlement(
        fromMemberId: String,
        fromLabel: String,
        toMemberId: String,
        toLabel: String,
        amountMinor: Long,
    ): SettlementTransfer =
        networkSimulator.run {
            require(amountMinor > 0) { "amountMinor must be positive" }
            val transfer = SettlementTransfer(
                id = "stl_${nextId.getAndIncrement()}",
                fromMemberId = fromMemberId,
                fromLabel = fromLabel,
                toMemberId = toMemberId,
                toLabel = toLabel,
                amountMinor = amountMinor,
                recordedOnLabel = "hoje",
            )
            transfers += transfer
            transfer
        }

    suspend fun undoLastSettlement(): SettlementTransfer? =
        networkSimulator.run {
            if (transfers.isEmpty()) return@run null
            transfers.removeAt(transfers.lastIndex)
        }

    fun reset() {
        transfers.clear()
        nextId.set(1)
    }
}
