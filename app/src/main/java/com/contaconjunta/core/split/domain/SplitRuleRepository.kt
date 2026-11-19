package com.contaconjunta.core.split.domain

/**
 * Active household split rule used by balances and expense share labels.
 */
interface SplitRuleRepository {
    suspend fun currentRule(): Result<SplitRule>

    suspend fun cycleRule(): Result<SplitRule>
}
