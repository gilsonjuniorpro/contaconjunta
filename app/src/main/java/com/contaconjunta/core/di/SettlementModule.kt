package com.contaconjunta.core.di

import com.contaconjunta.core.settlement.data.SettlementRepositoryImpl
import com.contaconjunta.core.settlement.domain.SettlementRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SettlementBindingsModule {
    @Binds
    @Singleton
    abstract fun bindSettlementRepository(impl: SettlementRepositoryImpl): SettlementRepository
}
