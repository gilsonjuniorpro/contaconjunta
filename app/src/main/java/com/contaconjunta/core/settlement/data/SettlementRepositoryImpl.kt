package com.contaconjunta.core.settlement.data

import com.contaconjunta.core.settlement.data.mock.MockSettlementApi
import com.contaconjunta.core.settlement.domain.SettlementRepository
import com.contaconjunta.core.settlement.domain.SettlementTransfer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettlementRepositoryImpl @Inject constructor(
    private val api: MockSettlementApi,
) : SettlementRepository {
    override suspend fun listSettlements(): Result<List<SettlementTransfer>> =
        runCatching { api.listSettlements() }

    override suspend fun recordSettlement(
        fromMemberId: String,
        fromLabel: String,
        toMemberId: String,
        toLabel: String,
        amountMinor: Long,
    ): Result<SettlementTransfer> =
        runCatching {
            api.recordSettlement(fromMemberId, fromLabel, toMemberId, toLabel, amountMinor)
        }

    override suspend fun undoLastSettlement(): Result<SettlementTransfer?> =
        runCatching { api.undoLastSettlement() }
}
