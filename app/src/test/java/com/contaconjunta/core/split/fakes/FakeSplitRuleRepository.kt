package com.contaconjunta.core.split.fakes

import com.contaconjunta.core.split.domain.SplitRule
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.contaconjunta.core.split.domain.SplitRuleRepository

class FakeSplitRuleRepository(
    private var rule: SplitRule = SplitRuleCatalog.equal,
) : SplitRuleRepository {
    var cycleCalls: Int = 0
        private set

    override suspend fun currentRule(): Result<SplitRule> = Result.success(rule)

    override suspend fun cycleRule(): Result<SplitRule> {
        cycleCalls += 1
        val rules = SplitRuleCatalog.all
        val index = rules.indexOfFirst { it.id == rule.id }
        rule = rules[(index + 1) % rules.size]
        return Result.success(rule)
    }
}
