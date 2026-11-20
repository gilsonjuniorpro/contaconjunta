package com.contaconjunta.feature.profileselection

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.contaconjunta.androidtest.createContaConjuntaComposeRule
import com.contaconjunta.core.demo.domain.DemoProfile
import com.contaconjunta.ui.theme.ContaConjuntaTheme
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProfileSelectionScreenTest {

    @get:Rule
    val composeRule = createContaConjuntaComposeRule()

    @Test
    fun readyState_showsProfilesAndDemoControls() {
        composeRule.setContent {
            ContaConjuntaTheme {
                ProfileSelectionScreen(
                    uiState = ProfileSelectionUiState(isLoading = false),
                    onProfileClick = {},
                    onResetDemo = {},
                    onToggleForceFailure = {},
                    onToggleHighLatency = {},
                )
            }
        }

        composeRule.onNodeWithText("Escolha o perfil de demonstração").assertIsDisplayed()
        composeRule.onNodeWithText("Organizador").assertIsDisplayed()
        composeRule.onNodeWithText("Membro").assertIsDisplayed()
        composeRule.onNodeWithText("Resetar demonstração").assertIsDisplayed()
    }

    @Test
    fun memberClick_invokesCallback() {
        var selected: DemoProfile? = null
        composeRule.setContent {
            ContaConjuntaTheme {
                ProfileSelectionScreen(
                    uiState = ProfileSelectionUiState(isLoading = false),
                    onProfileClick = { selected = it },
                    onResetDemo = {},
                    onToggleForceFailure = {},
                    onToggleHighLatency = {},
                )
            }
        }

        composeRule.onNodeWithText("Membro").performClick()
        assertThat(selected).isEqualTo(DemoProfile.MEMBER)
    }
}
