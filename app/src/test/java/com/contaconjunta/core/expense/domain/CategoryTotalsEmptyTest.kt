package com.contaconjunta.core.expense.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CategoryTotalsEmptyTest {

    @Test
    fun from_returnsEmptyListWhenNoExpenses() {
        assertThat(CategoryTotals.from(emptyList())).isEmpty()
    }
}
