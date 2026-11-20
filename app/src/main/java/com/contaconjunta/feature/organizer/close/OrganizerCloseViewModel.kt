package com.contaconjunta.feature.organizer.close

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contaconjunta.core.balance.domain.BalanceCalculator
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.month.domain.MonthCycleRepository
import com.contaconjunta.core.settlement.domain.SettlementRepository
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.SplitRuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizerCloseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val splitRuleRepository: SplitRuleRepository,
    private val settlementRepository: SettlementRepository,
    private val monthCycleRepository: MonthCycleRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrganizerCloseUiState>(OrganizerCloseUiState.Loading)
    val uiState: StateFlow<OrganizerCloseUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = OrganizerCloseUiState.Loading
            val ruleResult = splitRuleRepository.currentRule()
            val expensesResult = expenseRepository.listExpenses()
            val settlementsResult = settlementRepository.listSettlements()
            val monthResult = monthCycleRepository.currentCycle()
            _uiState.value = if (
                ruleResult.isFailure ||
                expensesResult.isFailure ||
                settlementsResult.isFailure ||
                monthResult.isFailure
            ) {
                OrganizerCloseUiState.Error(canRetry = true)
            } else {
                val rule = ruleResult.getOrThrow()
                val expenses = expensesResult.getOrThrow()
                val month = monthResult.getOrThrow()
                OrganizerCloseUiState.Success(
                    OrganizerCloseContent(
                        splitRule = rule,
                        totals = ExpenseTotals.from(expenses),
                        balances = BalanceCalculator.fromPaidExpenses(
                            members = HouseholdSeed.members,
                            expenses = expenses,
                            rule = rule,
                        ),
                        settlements = settlementsResult.getOrThrow(),
                        expenses = expenses,
                        members = HouseholdSeed.members,
                        pendingCount = expenses.count { !it.isPaid },
                        paidCount = expenses.count { it.isPaid },
                        isMonthClosed = month.isClosed,
                        monthLabel = month.label,
                    ),
                )
            }
        }
    }

    fun onCycleSplitRule() {
        viewModelScope.launch {
            splitRuleRepository.cycleRule()
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = OrganizerCloseUiState.Error(canRetry = true)
                }
        }
    }

    fun onRecordSuggestedSettlement() {
        val current = _uiState.value as? OrganizerCloseUiState.Success ?: return
        val suggested = current.content.suggestedSettlement ?: return
        viewModelScope.launch {
            settlementRepository.recordSettlement(
                fromMemberId = suggested.fromMemberId,
                fromLabel = suggested.fromLabel,
                toMemberId = suggested.toMemberId,
                toLabel = suggested.toLabel,
                amountMinor = suggested.amountMinor,
            ).onSuccess { refresh() }
                .onFailure {
                    _uiState.value = OrganizerCloseUiState.Error(canRetry = true)
                }
        }
    }

    fun onUndoLastSettlement() {
        viewModelScope.launch {
            settlementRepository.undoLastSettlement()
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = OrganizerCloseUiState.Error(canRetry = true)
                }
        }
    }

    fun onRemoveExpense(expenseId: String) {
        viewModelScope.launch {
            expenseRepository.removeExpense(expenseId)
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = OrganizerCloseUiState.Error(canRetry = true)
                }
        }
    }

    fun onCloseMonth() {
        val current = _uiState.value as? OrganizerCloseUiState.Success ?: return
        if (!current.content.canCloseMonth) return
        viewModelScope.launch {
            monthCycleRepository.closeCurrentMonth()
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = OrganizerCloseUiState.Error(canRetry = true)
                }
        }
    }

    fun onReopenMonth() {
        val current = _uiState.value as? OrganizerCloseUiState.Success ?: return
        if (!current.content.isMonthClosed) return
        viewModelScope.launch {
            monthCycleRepository.reopenCurrentMonth()
                .onSuccess { refresh() }
                .onFailure {
                    _uiState.value = OrganizerCloseUiState.Error(canRetry = true)
                }
        }
    }
}
