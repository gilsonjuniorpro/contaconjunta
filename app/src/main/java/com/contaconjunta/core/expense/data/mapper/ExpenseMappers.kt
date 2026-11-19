package com.contaconjunta.core.expense.data.mapper

import com.contaconjunta.core.expense.data.dto.ExpenseDto
import com.contaconjunta.core.expense.domain.ExpenseSummary

fun ExpenseDto.toDomain(): ExpenseSummary =
    ExpenseSummary(
        id = id,
        title = title,
        categoryLabel = categoryLabel,
        amountMinor = amountMinor,
        paidByMemberId = paidByMemberId,
        paidByLabel = paidByLabel,
        isPaid = isPaid,
        recordedOnLabel = recordedOnLabel,
        note = note,
        monthKey = monthKey,
        receiptFileName = receiptFileName,
    )
