package com.contaconjunta.feature.organizer.close

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contaconjunta.core.balance.domain.BalanceCalculator
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseTotals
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
            _uiState.value = if (ruleResult.isFailure || expensesResult.isFailure) {
                OrganizerCloseUiState.Error(canRetry = true)
            } else {
                val rule = ruleResult.getOrThrow()
                val expenses = expensesResult.getOrThrow()
                OrganizerCloseUiState.Success(
                    OrganizerCloseContent(
                        splitRule = rule,
                        totals = ExpenseTotals.from(expenses),
                        balances = BalanceCalculator.fromPaidExpenses(
                            members = HouseholdSeed.members,
                            expenses = expenses,
                            rule = rule,
                        ),
                        pendingCount = expenses.count { !it.isPaid },
                        paidCount = expenses.count { it.isPaid },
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
}
