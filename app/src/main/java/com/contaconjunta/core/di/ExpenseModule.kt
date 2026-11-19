package com.contaconjunta.core.di

import com.contaconjunta.core.expense.data.ExpenseDataSource
import com.contaconjunta.core.expense.data.ExpenseRepositoryImpl
import com.contaconjunta.core.expense.data.mock.MockExpenseApi
import com.contaconjunta.core.expense.domain.ExpenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ExpenseBindingsModule {
    @Binds
    @Singleton
    abstract fun bindExpenseDataSource(impl: MockExpenseApi): ExpenseDataSource

    @Binds
    @Singleton
    abstract fun bindExpenseRepository(impl: ExpenseRepositoryImpl): ExpenseRepository
}
