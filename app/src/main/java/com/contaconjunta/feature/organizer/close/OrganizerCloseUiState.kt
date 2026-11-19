package com.contaconjunta.feature.organizer.close

import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.split.domain.SplitRule

data class OrganizerCloseContent(
    val splitRule: SplitRule,
    val totals: ExpenseTotals,
    val balances: List<MemberBalance>,
    val pendingCount: Int,
    val paidCount: Int,
) {
    val canCloseMonth: Boolean get() = pendingCount == 0
}

sealed interface OrganizerCloseUiState {
    data object Loading : OrganizerCloseUiState
    data class Success(val content: OrganizerCloseContent) : OrganizerCloseUiState
    data class Error(val canRetry: Boolean) : OrganizerCloseUiState
}
