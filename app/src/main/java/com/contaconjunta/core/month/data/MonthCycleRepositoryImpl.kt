package com.contaconjunta.core.month.data

import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.month.data.mock.MockMonthCycleApi
import com.contaconjunta.core.month.domain.MonthCycle
import com.contaconjunta.core.month.domain.MonthCycleRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonthCycleRepositoryImpl @Inject constructor(
    private val api: MockMonthCycleApi,
) : MonthCycleRepository {
    override suspend fun currentCycle(): Result<MonthCycle> =
        runCatching { api.currentCycle() }.mapFailure()

    override suspend fun closeCurrentMonth(): Result<MonthCycle> =
        runCatching { api.closeCurrentMonth() }.mapFailure()

    override suspend fun reopenCurrentMonth(): Result<MonthCycle> =
        runCatching { api.reopenCurrentMonth() }.mapFailure()

    private fun <T> Result<T>.mapFailure(): Result<T> =
        recoverCatching { error ->
            throw when (error) {
                is ExpenseError -> error
                else -> ExpenseError.Unavailable(error.message ?: "Month cycle unavailable")
            }
        }
}
