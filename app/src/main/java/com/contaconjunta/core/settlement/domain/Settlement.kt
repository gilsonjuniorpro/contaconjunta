package com.contaconjunta.core.settlement.domain

/**
 * A recorded household settlement transfer between two members.
 */
data class SettlementTransfer(
    val id: String,
    val fromMemberId: String,
    val fromLabel: String,
    val toMemberId: String,
    val toLabel: String,
    val amountMinor: Long,
    val recordedOnLabel: String,
)
