package com.contaconjunta.feature.organizer.close

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contaconjunta.core.balance.domain.BalanceCalculator
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrganizerCloseViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<OrganizerCloseUiState>(OrganizerCloseUiState.Loading)
    val uiState: StateFlow<OrganizerCloseUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = OrganizerCloseUiState.Loading
            _uiState.value = expenseRepository.listExpenses().fold(
                onSuccess = { expenses ->
                    OrganizerCloseUiState.Success(
                        OrganizerCloseContent(
                            splitRule = HouseholdSeed.equalSplit,
                            totals = ExpenseTotals.from(expenses),
                            balances = BalanceCalculator.fromPaidExpenses(
                                members = HouseholdSeed.members,
                                expenses = expenses,
                                rule = HouseholdSeed.equalSplit,
                            ),
                            pendingCount = expenses.count { !it.isPaid },
                            paidCount = expenses.count { it.isPaid },
                        ),
                    )
                },
                onFailure = {
                    OrganizerCloseUiState.Error(canRetry = true)
                },
            )
        }
    }
}
