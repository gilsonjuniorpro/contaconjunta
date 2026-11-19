package com.contaconjunta.core.split.data

import com.contaconjunta.core.split.data.mock.MockSplitRuleApi
import com.contaconjunta.core.split.domain.SplitRule
import com.contaconjunta.core.split.domain.SplitRuleRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SplitRuleRepositoryImpl @Inject constructor(
    private val api: MockSplitRuleApi,
) : SplitRuleRepository {
    override suspend fun currentRule(): Result<SplitRule> =
        runCatching { api.currentRule() }

    override suspend fun cycleRule(): Result<SplitRule> =
        runCatching { api.cycleRule() }
}
