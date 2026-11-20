package com.contaconjunta.core.expense.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RecurringExpenseTemplatesTest {

    @Test
    fun cycle_walksCatalogThenWraps() {
        val first = RecurringExpenseTemplates.cycle(null)
        assertThat(first.id).isEqualTo("tpl_rent")

        val second = RecurringExpenseTemplates.cycle(first.id)
        assertThat(second.id).isEqualTo("tpl_internet")

        val third = RecurringExpenseTemplates.cycle(second.id)
        assertThat(third.id).isEqualTo("tpl_streaming")

        val wrap = RecurringExpenseTemplates.cycle(third.id)
        assertThat(wrap.id).isEqualTo("tpl_rent")
    }
}
