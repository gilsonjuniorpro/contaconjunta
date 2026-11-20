package com.contaconjunta.feature.organizer.close

import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.expense.domain.MonthSummaryExporter
import com.contaconjunta.core.settlement.domain.SettlementTransfer
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.HouseholdMember
import com.contaconjunta.core.split.domain.SplitRule

data class SuggestedSettlement(
    val fromMemberId: String,
    val fromLabel: String,
    val toMemberId: String,
    val toLabel: String,
    val amountMinor: Long,
)

data class OrganizerCloseContent(
    val splitRule: SplitRule,
    val totals: ExpenseTotals,
    val balances: List<MemberBalance>,
    val settlements: List<SettlementTransfer>,
    val expenses: List<ExpenseSummary> = emptyList(),
    val members: List<HouseholdMember> = HouseholdSeed.members,
    val pendingCount: Int,
    val paidCount: Int,
    val isMonthClosed: Boolean = false,
    val monthLabel: String = "Novembro 2025",
) {
    val canCloseMonth: Boolean get() = pendingCount == 0 && !isMonthClosed
    val homeStatus: OrganizerHomeStatus
        get() = when {
            isMonthClosed -> OrganizerHomeStatus.CLOSED
            canCloseMonth -> OrganizerHomeStatus.READY
            else -> OrganizerHomeStatus.NEEDS_ATTENTION
        }
    val monthSummaryText: String
        get() = MonthSummaryExporter.export(
            monthLabel = monthLabel,
            expenses = expenses,
            totals = totals,
            balances = balances,
        )
    val suggestedSettlement: SuggestedSettlement?
        get() {
            val debtor = balances.firstOrNull { it.owes } ?: return null
            val creditor = balances.firstOrNull { it.isOwed } ?: return null
            val amount = minOf(kotlin.math.abs(debtor.netMinor), creditor.netMinor)
            if (amount <= 0L) return null
            return SuggestedSettlement(
                fromMemberId = debtor.memberId,
                fromLabel = debtor.displayName,
                toMemberId = creditor.memberId,
                toLabel = creditor.displayName,
                amountMinor = amount,
            )
        }
}

enum class OrganizerHomeStatus {
    NEEDS_ATTENTION,
    READY,
    CLOSED,
}

sealed interface OrganizerCloseUiState {
    data object Loading : OrganizerCloseUiState
    data class Success(val content: OrganizerCloseContent) : OrganizerCloseUiState
    data class Error(val canRetry: Boolean) : OrganizerCloseUiState
}
