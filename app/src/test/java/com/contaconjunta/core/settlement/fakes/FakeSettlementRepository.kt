package com.contaconjunta.core.settlement.fakes

import com.contaconjunta.core.settlement.domain.SettlementRepository
import com.contaconjunta.core.settlement.domain.SettlementTransfer

class FakeSettlementRepository(
    private var settlements: List<SettlementTransfer> = emptyList(),
) : SettlementRepository {
    var recordCalls: Int = 0
        private set
    var undoCalls: Int = 0
        private set

    override suspend fun listSettlements(): Result<List<SettlementTransfer>> =
        Result.success(settlements)

    override suspend fun recordSettlement(
        fromMemberId: String,
        fromLabel: String,
        toMemberId: String,
        toLabel: String,
        amountMinor: Long,
    ): Result<SettlementTransfer> {
        recordCalls += 1
        val transfer = SettlementTransfer(
            id = "stl_$recordCalls",
            fromMemberId = fromMemberId,
            fromLabel = fromLabel,
            toMemberId = toMemberId,
            toLabel = toLabel,
            amountMinor = amountMinor,
            recordedOnLabel = "hoje",
        )
        settlements = settlements + transfer
        return Result.success(transfer)
    }

    override suspend fun undoLastSettlement(): Result<SettlementTransfer?> {
        undoCalls += 1
        if (settlements.isEmpty()) return Result.success(null)
        val removed = settlements.last()
        settlements = settlements.dropLast(1)
        return Result.success(removed)
    }
}
