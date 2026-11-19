package com.contaconjunta.feature.profileselection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contaconjunta.R
import com.contaconjunta.core.demo.domain.DemoProfile

@Composable
fun ProfileSelectionRoute(
    onProfileChosen: (DemoProfile) -> Unit,
    viewModel: ProfileSelectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ProfileSelectionScreen(
        uiState = uiState,
        onProfileClick = { profile ->
            viewModel.onProfileSelected(profile)
            onProfileChosen(profile)
        },
        onResetDemo = viewModel::onResetDemo,
        onToggleForceFailure = viewModel::onToggleForceFailure,
        onToggleHighLatency = viewModel::onToggleHighLatency,
    )
}

@Composable
fun ProfileSelectionScreen(
    uiState: ProfileSelectionUiState,
    onProfileClick: (DemoProfile) -> Unit,
    onResetDemo: () -> Unit,
    onToggleForceFailure: () -> Unit,
    onToggleHighLatency: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = stringResource(R.string.demo_profile_headline),
            style = MaterialTheme.typography.headlineSmall,
        )
        Text(
            text = stringResource(R.string.demo_profile_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(
            onClick = onResetDemo,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_reset_demo))
        }
        OutlinedButton(
            onClick = onToggleForceFailure,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (uiState.forceFailure) {
                    stringResource(R.string.action_disable_forced_failure)
                } else {
                    stringResource(R.string.action_enable_forced_failure)
                },
            )
        }
        OutlinedButton(
            onClick = onToggleHighLatency,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(
                    R.string.action_toggle_latency,
                    uiState.latencyMillis.toInt(),
                ),
            )
        }

        if (uiState.isLoading) {
            val loadingDescription = stringResource(R.string.demo_profile_loading)
            CircularProgressIndicator(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .semantics { contentDescription = loadingDescription },
            )
        } else {
            uiState.availableProfiles.forEach { profile ->
                val label = stringResource(profile.labelRes())
                val isSelected = uiState.selectedProfile == profile
                if (isSelected) {
                    Button(
                        onClick = { onProfileClick(profile) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = label },
                    ) {
                        Text(text = label)
                    }
                } else {
                    OutlinedButton(
                        onClick = { onProfileClick(profile) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = label },
                    ) {
                        Text(text = label)
                    }
                }
            }
        }
    }
}

private fun DemoProfile.labelRes(): Int = when (this) {
    DemoProfile.ORGANIZER -> R.string.demo_profile_organizer
    DemoProfile.MEMBER -> R.string.demo_profile_member
}
