package com.contaconjunta.core.month.data.mock

import com.contaconjunta.core.demo.DemoNetworkSimulator
import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.month.domain.MonthCycle
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockMonthCycleApi @Inject constructor(
    private val networkSimulator: DemoNetworkSimulator,
) {
    private val closed = AtomicBoolean(false)

    suspend fun currentCycle(): MonthCycle =
        networkSimulator.run {
            MonthCycle(
                monthKey = CURRENT_MONTH_KEY,
                label = CURRENT_MONTH_LABEL,
                isClosed = closed.get(),
            )
        }

    suspend fun closeCurrentMonth(): MonthCycle =
        networkSimulator.run {
            if (closed.get()) {
                throw ExpenseError.Invalid()
            }
            closed.set(true)
            MonthCycle(
                monthKey = CURRENT_MONTH_KEY,
                label = CURRENT_MONTH_LABEL,
                isClosed = true,
            )
        }

    suspend fun reopenCurrentMonth(): MonthCycle =
        networkSimulator.run {
            if (!closed.get()) {
                throw ExpenseError.Invalid()
            }
            closed.set(false)
            MonthCycle(
                monthKey = CURRENT_MONTH_KEY,
                label = CURRENT_MONTH_LABEL,
                isClosed = false,
            )
        }

    fun reset() {
        closed.set(false)
    }

    companion object {
        const val CURRENT_MONTH_KEY = "2025-11"
        const val CURRENT_MONTH_LABEL = "Novembro 2025"
    }
}
