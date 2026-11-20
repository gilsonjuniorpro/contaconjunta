package com.contaconjunta.core.settlement.domain

interface SettlementRepository {
    suspend fun listSettlements(): Result<List<SettlementTransfer>>

    suspend fun recordSettlement(
        fromMemberId: String,
        fromLabel: String,
        toMemberId: String,
        toLabel: String,
        amountMinor: Long,
    ): Result<SettlementTransfer>

    suspend fun undoLastSettlement(): Result<SettlementTransfer?>
}
