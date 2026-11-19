package com.contaconjunta.feature.organizer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.contaconjunta.feature.organizer.close.OrganizerCloseRoute

@Composable
fun OrganizerHubRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OrganizerCloseRoute(
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}
