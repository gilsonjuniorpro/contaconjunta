package com.contaconjunta.core.split.domain

import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class SplitCalculatorTest {

    @Test
    fun splitAmount_equalRule_halvesEvenAmount() {
        val parts = SplitCalculator.splitAmount(10_000L, HouseholdSeed.equalSplit)

        assertThat(parts[HouseholdSeed.MEMBER_ANA]).isEqualTo(5_000L)
        assertThat(parts[HouseholdSeed.MEMBER_BRUNO]).isEqualTo(5_000L)
        assertThat(parts.values.sum()).isEqualTo(10_000L)
    }

    @Test
    fun splitAmount_assignsRemainderToLastShare() {
        val parts = SplitCalculator.splitAmount(101L, HouseholdSeed.equalSplit)

        assertThat(parts[HouseholdSeed.MEMBER_ANA]).isEqualTo(50L)
        assertThat(parts[HouseholdSeed.MEMBER_BRUNO]).isEqualTo(51L)
        assertThat(parts.values.sum()).isEqualTo(101L)
    }

    @Test
    fun splitAmount_zero_returnsZeroParts() {
        val parts = SplitCalculator.splitAmount(0L, HouseholdSeed.equalSplit)
        assertThat(parts.values).containsExactly(0L, 0L)
    }
}
