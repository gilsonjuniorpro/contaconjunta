package com.contaconjunta.core.split.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SplitRuleTest {

    @Test
    fun equalShares_sumToTotalBps() {
        val rule = SplitRule(
            id = "custom",
            label = "Custom",
            shares = listOf(
                SplitShare("a", 6_000),
                SplitShare("b", 4_000),
            ),
        )
        assertThat(rule.shares.sumOf { it.shareBps }).isEqualTo(SplitRule.TOTAL_BPS)
    }

    @Test(expected = IllegalArgumentException::class)
    fun invalidShares_throwWhenNotSummingToTotal() {
        SplitRule(
            id = "bad",
            label = "Bad",
            shares = listOf(SplitShare("a", 3_000), SplitShare("b", 3_000)),
        )
    }
}
