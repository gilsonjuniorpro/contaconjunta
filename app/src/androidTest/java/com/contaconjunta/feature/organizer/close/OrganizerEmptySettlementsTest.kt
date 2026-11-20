package com.contaconjunta.feature.organizer.close

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.contaconjunta.androidtest.createContaConjuntaComposeRule
import com.contaconjunta.core.expense.domain.ExpenseTotals
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.contaconjunta.ui.theme.ContaConjuntaTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OrganizerEmptySettlementsTest {

    @get:Rule
    val composeRule = createContaConjuntaComposeRule()

    @Test
    fun emptySettlements_showsEmptyMessage() {
        composeRule.setContent {
            ContaConjuntaTheme {
                OrganizerCloseScreen(
                    uiState = OrganizerCloseUiState.Success(
                        OrganizerCloseContent(
                            splitRule = SplitRuleCatalog.equal,
                            totals = ExpenseTotals.from(emptyList()),
                            balances = emptyList(),
                            settlements = emptyList(),
                            pendingCount = 1,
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
                    onSwitchProfile = {},
                )
            }
        }

        composeRule.onNodeWithText("Acertos registrados").assertIsDisplayed()
        composeRule.onNodeWithText("Nenhum acerto registrado neste mês.").assertIsDisplayed()
    }
}
