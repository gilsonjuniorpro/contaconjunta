package com.contaconjunta.feature.member.expenses

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.contaconjunta.androidtest.createContaConjuntaComposeRule
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.contaconjunta.ui.theme.ContaConjuntaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseListMonthCountScreenTest {

    @get:Rule
    val composeRule = createContaConjuntaComposeRule()

    @Test
    fun successState_showsMonthExpenseCount() {
        composeRule.setContent {
            ContaConjuntaTheme {
                Host(
                    uiState = ExpenseListUiState.Success(
                        ExpenseListContent(
                            expenses = listOf(
                                ExpenseSummary(
                                    id = "a",
                                    title = "Aluguel",
                                    categoryLabel = "Moradia",
                                    amountMinor = 1_000,
                                    paidByMemberId = "member_ana",
                                    paidByLabel = "Ana",
                                    isPaid = false,
                                    recordedOnLabel = "01 nov",
                                    monthKey = "2025-11",
                                ),
                                ExpenseSummary(
                                    id = "b",
                                    title = "Luz",
                                    categoryLabel = "Utilidades",
                                    amountMinor = 2_000,
                                    paidByMemberId = "member_bruno",
                                    paidByLabel = "Bruno",
                                    isPaid = false,
                                    recordedOnLabel = "05 nov",
                                    monthKey = "2025-11",
                                ),
                            ),
                            splitRule = SplitRuleCatalog.equal,
                        ),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("2 despesa(s) neste mês").assertIsDisplayed()
    }
}

@Composable
private fun Host(uiState: ExpenseListUiState) {
    ExpenseListScreen(
        uiState = uiState,
        onRetry = {},
        onMarkPaid = {},
        onReopenExpense = {},
        onCycleStatusFilter = {},
        onCycleCategoryFilter = {},
        onToggleFavoriteCategory = {},
        onCyclePayerFilter = {},
        onCycleSortOrder = {},
        onCycleMonth = {},
        onDraftTitleChanged = {},
        onDraftAmountChanged = {},
        onDraftNoteChanged = {},
        onTitleQueryChanged = {},
        onAddExpense = {},
        onStartEditAmount = { _, _ -> },
        onDraftEditAmountChanged = {},
        onSaveEditAmount = {},
        onStartEditDetails = { _, _, _ -> },
        onDraftEditTitleChanged = {},
        onDraftEditNoteChanged = {},
        onSaveEditDetails = {},
        onDuplicateExpense = {},
        onCycleTemplate = {},
        onApplyTemplate = {},
        onTogglePinExpense = {},
        onToggleCompactList = {},
        onCyclePreferredCategory = {},
        onClearListFilters = {},
        onSwitchProfile = {},
    )
}
