package com.contaconjunta.core.expense.data

import com.contaconjunta.core.expense.data.mapper.toDomain
import com.contaconjunta.core.expense.data.mock.ExpenseSeed
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ExpenseReceiptMapperTest {

    @Test
    fun seedExpenses_preserveReceiptFileNamesThroughMapper() {
        val mapped = ExpenseSeed.expenses.map { it.toDomain() }
        assertThat(mapped.first { it.id == "exp_rent" }.receiptFileName)
            .isEqualTo("aluguel-novembro.pdf")
        assertThat(mapped.first { it.id == "exp_power" }.receiptFileName)
            .isEqualTo("luz-novembro.jpg")
        assertThat(mapped.first { it.id == "exp_groceries" }.receiptFileName).isNull()
    }
}
