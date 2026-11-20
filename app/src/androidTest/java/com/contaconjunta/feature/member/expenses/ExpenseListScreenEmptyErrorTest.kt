package com.contaconjunta.feature.member.expenses

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.contaconjunta.androidtest.createContaConjuntaComposeRule
import com.contaconjunta.ui.theme.ContaConjuntaTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExpenseListScreenEmptyErrorTest {

    @get:Rule
    val composeRule = createContaConjuntaComposeRule()

    @Test
    fun emptyState_showsEmptyMessage() {
        composeRule.setContent {
            ContaConjuntaTheme {
                ExpenseListEmptyErrorHost(uiState = ExpenseListUiState.Empty)
            }
        }
        composeRule.onNodeWithText("Nenhuma despesa compartilhada neste mês.").assertIsDisplayed()
    }

    @Test
    fun errorState_retryInvokesCallback() {
        var retried = false
        composeRule.setContent {
            ContaConjuntaTheme {
                ExpenseListEmptyErrorHost(
                    uiState = ExpenseListUiState.Error(
                        reason = ExpenseListErrorReason.UNAVAILABLE,
                        canRetry = true,
                    ),
                    onRetry = { retried = true },
                )
            }
        }
        composeRule.onNodeWithText("Não foi possível carregar as despesas. Tente de novo.").assertIsDisplayed()
        composeRule.onNodeWithText("Tentar de novo").performClick()
        assertThat(retried).isTrue()
    }
}

@Composable
private fun ExpenseListEmptyErrorHost(
    uiState: ExpenseListUiState,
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
        onSwitchProfile = {},
    )
}
