package com.contaconjunta.core.split.domain

/**
 * How a shared expense is divided across household members.
 * Shares use basis points (10_000 = 100%).
 */
data class SplitShare(
    val memberId: String,
    val shareBps: Int,
)

data class SplitRule(
    val id: String,
    val label: String,
    val shares: List<SplitShare>,
) {
    init {
        require(shares.isNotEmpty()) { "split rule needs at least one share" }
        require(shares.sumOf { it.shareBps } == TOTAL_BPS) {
            "shares must sum to $TOTAL_BPS basis points"
        }
    }

    companion object {
        const val TOTAL_BPS = 10_000
    }
}
