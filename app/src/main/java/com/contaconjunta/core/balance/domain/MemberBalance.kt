package com.contaconjunta.core.balance.domain

import com.contaconjunta.core.money.Money

/**
 * Net position for a household member in the current demo month.
 * Positive netMeansOwed means others owe this member; negative means this member owes.
 */
data class MemberBalance(
    val memberId: String,
    val displayName: String,
    val paidMinor: Long,
    val shareMinor: Long,
) {
    val netMinor: Long get() = paidMinor - shareMinor
    val net: Money get() = Money.brl(kotlin.math.abs(netMinor))
    val isOwed: Boolean get() = netMinor > 0
    val owes: Boolean get() = netMinor < 0
}
