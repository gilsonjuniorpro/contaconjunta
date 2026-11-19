package com.contaconjunta.core.expense.data.mock

import com.contaconjunta.core.expense.data.dto.ExpenseDto
import com.contaconjunta.core.split.data.mock.HouseholdSeed

/**
 * Reproducible household seed for the Conta Conjunta offline demo.
 */
object ExpenseSeed {
    val expenses: List<ExpenseDto> = listOf(
        ExpenseDto(
            id = "exp_gas_oct",
            title = "Gás",
            categoryLabel = "Utilidades",
            amountMinor = 9_900L,
            paidByMemberId = HouseholdSeed.MEMBER_ANA,
            paidByLabel = "Ana",
            isPaid = true,
            recordedOnLabel = "20 out",
            note = "Botijão do mês passado",
            monthKey = "2025-10",
        ),
        ExpenseDto(
            id = "exp_rent",
            title = "Aluguel",
            categoryLabel = "Moradia",
            amountMinor = 250_000L,
            paidByMemberId = HouseholdSeed.MEMBER_ANA,
            paidByLabel = "Ana",
            isPaid = true,
            recordedOnLabel = "01 nov",
            note = "Contrato do apto 42",
            monthKey = "2025-11",
            receiptFileName = "aluguel-novembro.pdf",
        ),
        ExpenseDto(
            id = "exp_power",
            title = "Conta de luz",
            categoryLabel = "Utilidades",
            amountMinor = 18_990L,
            paidByMemberId = HouseholdSeed.MEMBER_BRUNO,
            paidByLabel = "Bruno",
            isPaid = false,
            recordedOnLabel = "05 nov",
            note = "Leitura do medidor em 04 nov",
            monthKey = "2025-11",
            receiptFileName = "luz-novembro.jpg",
        ),
        ExpenseDto(
            id = "exp_groceries",
            title = "Mercado semanal",
            categoryLabel = "Mercado",
            amountMinor = 35_670L,
            paidByMemberId = HouseholdSeed.MEMBER_ANA,
            paidByLabel = "Ana",
            isPaid = false,
            recordedOnLabel = "08 nov",
            monthKey = "2025-11",
        ),
        ExpenseDto(
            id = "exp_internet",
            title = "Internet fibra",
            categoryLabel = "Utilidades",
            amountMinor = 12_990L,
            paidByMemberId = HouseholdSeed.MEMBER_BRUNO,
            paidByLabel = "Bruno",
            isPaid = true,
            recordedOnLabel = "10 nov",
            monthKey = "2025-11",
        ),
        ExpenseDto(
            id = "exp_streaming",
            title = "Streaming família",
            categoryLabel = "Lazer",
            amountMinor = 5_590L,
            paidByMemberId = HouseholdSeed.MEMBER_ANA,
            paidByLabel = "Ana",
            isPaid = false,
            recordedOnLabel = "12 nov",
            note = "Plano compartilhado",
            monthKey = "2025-11",
        ),
    )
}
