package com.contaconjunta.core.split.data.mock

import com.contaconjunta.core.split.domain.HouseholdMember
import com.contaconjunta.core.split.domain.SplitRule
import com.contaconjunta.core.split.domain.SplitShare

/**
 * Reproducible household members and default equal split for the demo.
 */
object HouseholdSeed {
    const val MEMBER_ANA = "member_ana"
    const val MEMBER_BRUNO = "member_bruno"

    val members: List<HouseholdMember> = listOf(
        HouseholdMember(MEMBER_ANA, "Ana"),
        HouseholdMember(MEMBER_BRUNO, "Bruno"),
    )

    val equalSplit: SplitRule = SplitRule(
        id = "split_equal",
        label = "Metade para cada",
        shares = listOf(
            SplitShare(MEMBER_ANA, 5_000),
            SplitShare(MEMBER_BRUNO, 5_000),
        ),
    )
}
