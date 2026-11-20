package com.contaconjunta.feature.organizer.close

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.contaconjunta.androidtest.createContaConjuntaComposeRule
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.contaconjunta.ui.theme.ContaConjuntaTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrganizerCloseScreenStatesTest {

    @get:Rule
    val composeRule = createContaConjuntaComposeRule()

    @Test
    fun readyState_showsCloseMonthAction() {
        var closed = false
        composeRule.setContent {
            ContaConjuntaTheme {
                OrganizerCloseScreen(
                    uiState = OrganizerCloseUiState.Success(
                        OrganizerCloseContent(
                            splitRule = SplitRuleCatalog.equal,
                            totals = ExpenseTotals.from(emptyList()),
                            balances = emptyList(),
                            settlements = emptyList(),
                            pendingCount = 0,
                            paidCount = 3,
                            isMonthClosed = false,
                        ),
                    ),
                    onRetry = {},
                    onCycleSplitRule = {},
                    onRecordSuggestedSettlement = {},
                    onUndoLastSettlement = {},
                    onRemoveExpense = {},
                    onCloseMonth = { closed = true },
                    onReopenMonth = {},
                    onSwitchProfile = {},
                )
            }
        }

        composeRule.onNodeWithText("Casa pronta para fechar o mês.").assertIsDisplayed()
        composeRule.onNodeWithText("Fechar mês").performClick()
        assertThat(closed).isTrue()
    }

    @Test
    fun closedState_showsReopenAction() {
        var reopened = false
        composeRule.setContent {
            ContaConjuntaTheme {
                OrganizerCloseScreen(
                    uiState = OrganizerCloseUiState.Success(
                        OrganizerCloseContent(
                            splitRule = SplitRuleCatalog.equal,
                            totals = ExpenseTotals.from(emptyList()),
                            balances = emptyList(),
                            settlements = emptyList(),
                            pendingCount = 0,
                            paidCount = 3,
                            isMonthClosed = true,
                            monthLabel = "Novembro 2025",
                        ),
                    ),
                    onRetry = {},
                    onCycleSplitRule = {},
                    onRecordSuggestedSettlement = {},
                    onUndoLastSettlement = {},
                    onRemoveExpense = {},
                    onCloseMonth = {},
                    onReopenMonth = { reopened = true },
                    onSwitchProfile = {},
                )
            }
        }

        composeRule.onNodeWithText("Novembro 2025 já está fechado.").assertIsDisplayed()
        composeRule.onNodeWithText("Reabrir mês").performClick()
        assertThat(reopened).isTrue()
    }
}
