package com.contaconjunta.core.month.fakes

import com.contaconjunta.core.month.domain.MonthCycle
import com.contaconjunta.core.month.domain.MonthCycleRepository

class FakeMonthCycleRepository(
    private var cycle: MonthCycle = MonthCycle(
        monthKey = "2025-11",
        label = "Novembro 2025",
        isClosed = false,
    ),
    private var closeResult: Result<MonthCycle>? = null,
) : MonthCycleRepository {
    var closeCalls: Int = 0
        private set
    var reopenCalls: Int = 0
        private set

    fun setCycle(value: MonthCycle) {
        cycle = value
    }

    override suspend fun currentCycle(): Result<MonthCycle> = Result.success(cycle)

    override suspend fun closeCurrentMonth(): Result<MonthCycle> {
        closeCalls += 1
        val result = closeResult ?: Result.success(cycle.copy(isClosed = true)).also {
            cycle = it.getOrThrow()
        }
        return result
    }

    override suspend fun reopenCurrentMonth(): Result<MonthCycle> {
        reopenCalls += 1
        cycle = cycle.copy(isClosed = false)
        return Result.success(cycle)
    }
}
