package com.contaconjunta.core.di

import com.contaconjunta.core.month.data.MonthCycleRepositoryImpl
import com.contaconjunta.core.month.domain.MonthCycleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class MonthCycleBindingsModule {
    @Binds
    @Singleton
    abstract fun bindMonthCycleRepository(impl: MonthCycleRepositoryImpl): MonthCycleRepository
}
