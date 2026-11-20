package com.contaconjunta.feature.organizer.close

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.money.Money
import com.contaconjunta.core.split.data.mock.HouseholdSeed

@Composable
fun OrganizerCloseRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrganizerCloseViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    OrganizerCloseScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onCycleSplitRule = viewModel::onCycleSplitRule,
        onRecordSuggestedSettlement = viewModel::onRecordSuggestedSettlement,
        onUndoLastSettlement = viewModel::onUndoLastSettlement,
        onRemoveExpense = viewModel::onRemoveExpense,
        onCloseMonth = viewModel::onCloseMonth,
        onReopenMonth = viewModel::onReopenMonth,
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}

@Composable
fun OrganizerCloseScreen(
    uiState: OrganizerCloseUiState,
    onRetry: () -> Unit,
    onCycleSplitRule: () -> Unit,
    onRecordSuggestedSettlement: () -> Unit,
    onUndoLastSettlement: () -> Unit,
    onRemoveExpense: (String) -> Unit,
    onCloseMonth: () -> Unit,
    onReopenMonth: () -> Unit,
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = stringResource(R.string.organizer_close_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.organizer_close_supporting),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
            onClick = onSwitchProfile,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_switch_demo_profile))
        }

        when (uiState) {
            OrganizerCloseUiState.Loading -> {
                val loading = stringResource(R.string.organizer_close_loading)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loading },
                )
            }
            is OrganizerCloseUiState.Error -> {
                Text(
                    text = stringResource(R.string.organizer_close_error),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
                if (uiState.canRetry) {
                    Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }
            is OrganizerCloseUiState.Success -> {
                val content = uiState.content
                Text(
                    text = stringResource(R.string.organizer_home_summary_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(
                        R.string.organizer_home_summary,
                        content.monthLabel,
                        content.paidCount,
                        content.pendingCount,
                        content.totals.total.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = when (content.homeStatus) {
                        OrganizerHomeStatus.NEEDS_ATTENTION ->
                            stringResource(R.string.organizer_home_status_attention)
                        OrganizerHomeStatus.READY ->
                            stringResource(R.string.organizer_home_status_ready)
                        OrganizerHomeStatus.CLOSED ->
                            stringResource(R.string.organizer_home_status_closed)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = when (content.homeStatus) {
                        OrganizerHomeStatus.NEEDS_ATTENTION -> MaterialTheme.colorScheme.error
                        OrganizerHomeStatus.READY -> MaterialTheme.colorScheme.secondary
                        OrganizerHomeStatus.CLOSED -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
                Text(
                    text = stringResource(
                        R.string.organizer_split_rule,
                        content.splitRule.label,
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.organizer_split_shares,
                        HouseholdSeed.members[0].displayName,
                        formatSharePercent(content.splitRule.shares[0].shareBps),
                        HouseholdSeed.members[1].displayName,
                        formatSharePercent(content.splitRule.shares[1].shareBps),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onCycleSplitRule,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_cycle_split_rule))
                }
                Text(
                    text = stringResource(R.string.organizer_members_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                content.members.forEach { member ->
                    Text(
                        text = stringResource(
                            R.string.organizer_member_row,
                            member.displayName,
                            member.id,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = stringResource(
                        R.string.organizer_month_counts,
                        content.paidCount,
                        content.pendingCount,
                        content.totals.total.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                )
                if (content.expenses.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.organizer_manage_expenses_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    content.expenses.forEach { expense ->
                        Text(
                            text = stringResource(
                                R.string.organizer_expense_row,
                                expense.title,
                                Money.brl(expense.amountMinor).formatBrl(),
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        OutlinedButton(
                            onClick = { onRemoveExpense(expense.id) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.action_remove_expense,
                                    expense.title,
                                ),
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.member_balances_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                content.balances.forEach { balance ->
                    OrganizerBalanceRow(balance = balance)
                }
                content.suggestedSettlement?.let { suggested ->
                    Text(
                        text = stringResource(
                            R.string.organizer_suggested_settlement,
                            suggested.fromLabel,
                            Money.brl(suggested.amountMinor).formatBrl(),
                            suggested.toLabel,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = onRecordSuggestedSettlement,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.action_record_settlement))
                    }
                }
                Text(
                    text = stringResource(R.string.organizer_settlements_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                if (content.settlements.isEmpty()) {
                    Text(
                        text = stringResource(R.string.organizer_settlements_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    content.settlements.forEach { transfer ->
                        Text(
                            text = stringResource(
                                R.string.organizer_settlement_row,
                                transfer.fromLabel,
                                Money.brl(transfer.amountMinor).formatBrl(),
                                transfer.toLabel,
                                transfer.recordedOnLabel,
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = onUndoLastSettlement,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = stringResource(R.string.action_undo_last_settlement))
                    }
                }
                Text(
                    text = stringResource(R.string.organizer_export_summary_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    text = content.monthSummaryText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                when {
                    content.isMonthClosed -> {
                        Text(
                            text = stringResource(
                                R.string.organizer_month_closed,
                                content.monthLabel,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        OutlinedButton(
                            onClick = onReopenMonth,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_reopen_month))
                        }
                    }
                    content.canCloseMonth -> {
                        Text(
                            text = stringResource(R.string.organizer_close_ready),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Button(
                            onClick = onCloseMonth,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_close_month))
                        }
                    }
                    else -> {
                        Text(
                            text = stringResource(
                                R.string.organizer_close_blocked,
                                content.pendingCount,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            }
        }
    }
}

private fun formatSharePercent(shareBps: Int): String = "${shareBps / 100}%"

@Composable
private fun OrganizerBalanceRow(
    balance: MemberBalance,
    modifier: Modifier = Modifier,
) {
    val label = when {
        balance.netMinor == 0L -> stringResource(
            R.string.member_balance_settled,
            balance.displayName,
        )
        balance.isOwed -> stringResource(
            R.string.member_balance_owed,
            balance.displayName,
            balance.net.formatBrl(),
        )
        else -> stringResource(
            R.string.member_balance_owes,
            balance.displayName,
            balance.net.formatBrl(),
        )
    }
    Text(
        text = label,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
