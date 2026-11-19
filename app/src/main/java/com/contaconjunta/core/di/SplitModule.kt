package com.contaconjunta.core.di

import com.contaconjunta.core.split.data.SplitRuleRepositoryImpl
import com.contaconjunta.core.split.domain.SplitRuleRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SplitBindingsModule {
    @Binds
    @Singleton
    abstract fun bindSplitRuleRepository(impl: SplitRuleRepositoryImpl): SplitRuleRepository
}
