package com.contaconjunta.core.split.domain

/**
 * Integer-safe split of a minor-unit amount across basis-point shares.
 * Remainder cents go to the first share so the parts always sum to the total.
 */
object SplitCalculator {
    fun splitAmount(amountMinor: Long, rule: SplitRule): Map<String, Long> {
        require(amountMinor >= 0) { "amountMinor must be non-negative" }
        if (amountMinor == 0L) {
            return rule.shares.associate { it.memberId to 0L }
        }

        val parts = linkedMapOf<String, Long>()
        var allocated = 0L
        rule.shares.forEachIndexed { index, share ->
            val part = if (index == rule.shares.lastIndex) {
                amountMinor - allocated
            } else {
                amountMinor * share.shareBps / SplitRule.TOTAL_BPS
            }
            parts[share.memberId] = part
            allocated += part
        }
        return parts
    }
}
