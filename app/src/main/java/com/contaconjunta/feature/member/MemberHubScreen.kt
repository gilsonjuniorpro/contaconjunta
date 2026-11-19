package com.contaconjunta.feature.member

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.contaconjunta.feature.member.expenses.ExpenseListRoute

@Composable
fun MemberHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ExpenseListRoute(
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
