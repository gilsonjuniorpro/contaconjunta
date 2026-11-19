package com.contaconjunta.feature.member

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.contaconjunta.R
import com.contaconjunta.core.ui.DemoHubScaffold

@Composable
fun MemberHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DemoHubScaffold(
        title = stringResource(R.string.member_hub_title),
        supporting = stringResource(R.string.member_hub_supporting),
        switchProfileLabel = stringResource(R.string.action_switch_demo_profile),
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
