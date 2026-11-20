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
class OrganizerCloseScreenTest {

    @get:Rule
    val composeRule = createContaConjuntaComposeRule()

    @Test
    fun successState_showsHomeSummaryAndAttention() {
        composeRule.setContent {
            ContaConjuntaTheme {
                OrganizerCloseScreen(
                    uiState = OrganizerCloseUiState.Success(
                        OrganizerCloseContent(
                            splitRule = SplitRuleCatalog.equal,
                            totals = ExpenseTotals.from(emptyList()),
                            balances = emptyList(),
                            settlements = emptyList(),
                            pendingCount = 2,
                            paidCount = 1,
                        ),
                    ),
                    onRetry = {},
                    onCycleSplitRule = {},
                    onRecordSuggestedSettlement = {},
                    onUndoLastSettlement = {},
                    onRemoveExpense = {},
                    onCloseMonth = {},
                    onReopenMonth = {},
                    onSwitchProfile = {},
                )
            }
        }

        composeRule.onNodeWithText("Resumo da casa").assertIsDisplayed()
        composeRule.onNodeWithText("Atenção: ainda há despesas pendentes.").assertIsDisplayed()
        composeRule.onNodeWithText("Fechamento do mês").assertIsDisplayed()
    }

    @Test
    fun switchProfile_invokesCallback() {
        var switched = false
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
                            paidCount = 0,
                        ),
                    ),
                    onRetry = {},
                    onCycleSplitRule = {},
                    onRecordSuggestedSettlement = {},
                    onUndoLastSettlement = {},
                    onRemoveExpense = {},
                    onCloseMonth = {},
                    onReopenMonth = {},
                    onSwitchProfile = { switched = true },
                )
            }
        }

        composeRule.onNodeWithText("Trocar perfil de demonstração").performClick()
        assertThat(switched).isTrue()
    }
}
