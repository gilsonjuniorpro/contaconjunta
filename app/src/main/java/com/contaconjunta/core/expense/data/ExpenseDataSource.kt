package com.contaconjunta.core.expense.data

import com.contaconjunta.core.expense.data.dto.ListExpensesResponseDto

interface ExpenseDataSource {
    suspend fun listExpenses(): ListExpensesResponseDto
}
