package com.contaconjunta.core.money

import kotlin.math.abs

/**
 * Monetary amount in minor units (cents) with an ISO 4217 currency code.
 * Keeps household totals integer-safe across the offline ledger.
 */
data class Money(
    val amountMinor: Long,
    val currencyCode: String = DEFAULT_CURRENCY_CODE,
) {
    init {
        require(currencyCode.length == 3) {
            "currencyCode must be a 3-letter ISO 4217 code"
        }
    }

    fun formatBrl(): String {
        val reais = amountMinor / 100
        val cents = abs(amountMinor % 100)
        return "R$ %d,%02d".format(reais, cents)
    }

    operator fun plus(other: Money): Money {
        require(currencyCode == other.currencyCode) { "currency mismatch" }
        return copy(amountMinor = amountMinor + other.amountMinor)
    }

    companion object {
        const val DEFAULT_CURRENCY_CODE = "BRL"

        fun brl(amountMinor: Long): Money =
            Money(amountMinor = amountMinor, currencyCode = DEFAULT_CURRENCY_CODE)
    }
}

fun Iterable<Money>.sumMoney(currencyCode: String = Money.DEFAULT_CURRENCY_CODE): Money =
    Money(
        amountMinor = sumOf { it.amountMinor },
        currencyCode = currencyCode,
    )
