package com.contaconjunta.core.money

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MoneyTest {

    @Test
    fun formatBrl_formatsMinorUnitsAsCurrency() {
        assertThat(Money.brl(18_000).formatBrl()).isEqualTo("R$ 180,00")
        assertThat(Money.brl(18_990).formatBrl()).isEqualTo("R$ 189,90")
        assertThat(Money.brl(5).formatBrl()).isEqualTo("R$ 0,05")
    }

    @Test
    fun plus_addsSameCurrencyAmounts() {
        val sum = Money.brl(100) + Money.brl(250)
        assertThat(sum.amountMinor).isEqualTo(350)
        assertThat(sum.currencyCode).isEqualTo("BRL")
    }

    @Test
    fun sumMoney_aggregatesMinorUnits() {
        val total = listOf(Money.brl(100), Money.brl(200), Money.brl(50)).sumMoney()
        assertThat(total.amountMinor).isEqualTo(350)
    }
}
