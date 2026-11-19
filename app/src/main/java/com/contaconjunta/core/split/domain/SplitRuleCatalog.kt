package com.contaconjunta.core.split.domain

import com.contaconjunta.core.split.data.mock.HouseholdSeed

/**
 * Built-in split presets available to the Organizador offline demo.
 */
object SplitRuleCatalog {
    val equal = HouseholdSeed.equalSplit

    val anaHeavy = SplitRule(
        id = "split_ana_60",
        label = "Ana 60% / Bruno 40%",
        shares = listOf(
            SplitShare(HouseholdSeed.MEMBER_ANA, 6_000),
            SplitShare(HouseholdSeed.MEMBER_BRUNO, 4_000),
        ),
    )

    val all: List<SplitRule> = listOf(equal, anaHeavy)
}
