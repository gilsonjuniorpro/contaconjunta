package com.contaconjunta.core.month.domain

interface MonthCycleRepository {
    suspend fun currentCycle(): Result<MonthCycle>

    suspend fun closeCurrentMonth(): Result<MonthCycle>

    suspend fun reopenCurrentMonth(): Result<MonthCycle>
}
