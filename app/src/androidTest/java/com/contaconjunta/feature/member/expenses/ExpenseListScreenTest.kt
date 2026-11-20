package com.contaconjunta.feature.member.expenses

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.contaconjunta.androidtest.createContaConjuntaComposeRule
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.contaconjunta.ui.theme.ContaConjuntaTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseListScreenTest {

    @get:Rule
    val composeRule = createContaConjuntaComposeRule()

    @Test
    fun successState_showsTitleTotalsAndExpense() {
        composeRule.setContent {
            ContaConjuntaTheme {
                ExpenseListScreenUnderTest(
                    uiState = ExpenseListUiState.Success(
                        ExpenseListContent(
                            expenses = listOf(
                                ExpenseSummary(
                                    id = "exp_rent",
                                    title = "Aluguel",
                                    categoryLabel = "Moradia",
                                    amountMinor = 250_000,
                                    paidByMemberId = "member_ana",
                                    paidByLabel = "Ana",
                                    isPaid = true,
                                    recordedOnLabel = "01 nov",
                                    monthKey = "2025-11",
                                ),
                            ),
                            splitRule = SplitRuleCatalog.equal,
                        ),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Despesas da casa").assertIsDisplayed()
        composeRule.onNodeWithText("Aluguel").assertIsDisplayed()
        composeRule.onNodeWithText("Adicionar despesa").assertIsDisplayed()
    }

    @Test
    fun switchProfile_invokesCallback() {
        var switched = false
        composeRule.setContent {
            ContaConjuntaTheme {
                ExpenseListScreenUnderTest(
                    uiState = ExpenseListUiState.Success(
                        ExpenseListContent(
                            expenses = listOf(
                                ExpenseSummary(
                                    id = "exp_rent",
                                    title = "Aluguel",
                                    categoryLabel = "Moradia",
                                    amountMinor = 250_000,
                                    paidByMemberId = "member_ana",
                                    paidByLabel = "Ana",
                                    isPaid = true,
                                    recordedOnLabel = "01 nov",
                                    monthKey = "2025-11",
                                ),
                            ),
                            splitRule = SplitRuleCatalog.equal,
                        ),
                    ),
                    onSwitchProfile = { switched = true },
                )
            }
        }

        composeRule.onNodeWithText("Trocar perfil de demonstração").performClick()
        assertThat(switched).isTrue()
    }
}

@Composable
private fun ExpenseListScreenUnderTest(
    uiState: ExpenseListUiState,
    onSwitchProfile: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    ExpenseListScreen(
        uiState = uiState,
        onRetry = onRetry,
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
        onSwitchProfile = onSwitchProfile,
    )
}
