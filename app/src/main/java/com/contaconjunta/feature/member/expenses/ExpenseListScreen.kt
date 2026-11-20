package com.contaconjunta.feature.member.expenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.contaconjunta.R
import com.contaconjunta.core.balance.domain.MemberBalance
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.money.Money
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.SplitCalculator

@Composable
fun ExpenseListRoute(
    onSwitchProfile: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExpenseListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExpenseListScreen(
        uiState = uiState,
        onRetry = viewModel::refresh,
        onMarkPaid = viewModel::onMarkPaid,
        onReopenExpense = viewModel::onReopenExpense,
        onCycleStatusFilter = viewModel::onCycleStatusFilter,
        onCycleCategoryFilter = viewModel::onCycleCategoryFilter,
        onToggleFavoriteCategory = viewModel::onToggleFavoriteCategory,
        onCyclePayerFilter = viewModel::onCyclePayerFilter,
        onCycleSortOrder = viewModel::onCycleSortOrder,
        onCycleMonth = viewModel::onCycleMonth,
        onDraftTitleChanged = viewModel::onDraftTitleChanged,
        onDraftAmountChanged = viewModel::onDraftAmountChanged,
        onDraftNoteChanged = viewModel::onDraftNoteChanged,
        onTitleQueryChanged = viewModel::onTitleQueryChanged,
        onAddExpense = viewModel::onAddExpense,
        onStartEditAmount = viewModel::onStartEditAmount,
        onDraftEditAmountChanged = viewModel::onDraftEditAmountChanged,
        onSaveEditAmount = viewModel::onSaveEditAmount,
        onStartEditDetails = viewModel::onStartEditDetails,
        onDraftEditTitleChanged = viewModel::onDraftEditTitleChanged,
        onDraftEditNoteChanged = viewModel::onDraftEditNoteChanged,
        onSaveEditDetails = viewModel::onSaveEditDetails,
        onDuplicateExpense = viewModel::onDuplicateExpense,
        onCycleTemplate = viewModel::onCycleTemplate,
        onApplyTemplate = viewModel::onApplyTemplate,
        onTogglePinExpense = viewModel::onTogglePinExpense,
        onToggleCompactList = viewModel::onToggleCompactList,
        onCyclePreferredCategory = viewModel::onCyclePreferredCategory,
        onClearListFilters = viewModel::onClearListFilters,
        onSwitchProfile = onSwitchProfile,
        modifier = modifier,
    )
}

@Composable
fun ExpenseListScreen(
    uiState: ExpenseListUiState,
    onRetry: () -> Unit,
    onMarkPaid: (String) -> Unit,
    onReopenExpense: (String) -> Unit,
    onCycleStatusFilter: () -> Unit,
    onCycleCategoryFilter: () -> Unit,
    onToggleFavoriteCategory: () -> Unit,
    onCyclePayerFilter: () -> Unit,
    onCycleSortOrder: () -> Unit,
    onCycleMonth: () -> Unit,
    onDraftTitleChanged: (String) -> Unit,
    onDraftAmountChanged: (String) -> Unit,
    onDraftNoteChanged: (String) -> Unit,
    onTitleQueryChanged: (String) -> Unit,
    onAddExpense: () -> Unit,
    onStartEditAmount: (String, Long) -> Unit,
    onDraftEditAmountChanged: (String) -> Unit,
    onSaveEditAmount: () -> Unit,
    onStartEditDetails: (String, String, String) -> Unit,
    onDraftEditTitleChanged: (String) -> Unit,
    onDraftEditNoteChanged: (String) -> Unit,
    onSaveEditDetails: () -> Unit,
    onDuplicateExpense: (String) -> Unit,
    onCycleTemplate: () -> Unit,
    onApplyTemplate: () -> Unit,
    onTogglePinExpense: (String) -> Unit,
    onToggleCompactList: () -> Unit,
    onCyclePreferredCategory: () -> Unit,
    onClearListFilters: () -> Unit,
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
            text = stringResource(R.string.member_expenses_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.member_expenses_supporting),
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
            ExpenseListUiState.Loading -> {
                val loading = stringResource(R.string.member_expenses_loading)
                CircularProgressIndicator(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .semantics { contentDescription = loading },
                )
            }
            ExpenseListUiState.Empty -> {
                Text(
                    text = stringResource(R.string.member_expenses_empty),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            is ExpenseListUiState.Error -> {
                Text(
                    text = stringResource(R.string.member_expenses_error),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                )
                if (uiState.canRetry) {
                    Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }
            is ExpenseListUiState.Success -> {
                AddExpenseForm(
                    content = uiState.content,
                    onDraftTitleChanged = onDraftTitleChanged,
                    onDraftAmountChanged = onDraftAmountChanged,
                    onDraftNoteChanged = onDraftNoteChanged,
                    onAddExpense = onAddExpense,
                    onCycleTemplate = onCycleTemplate,
                    onApplyTemplate = onApplyTemplate,
                    onCyclePreferredCategory = onCyclePreferredCategory,
                )
                val monthA11y = stringResource(R.string.a11y_cycle_month)
                OutlinedButton(
                    onClick = onCycleMonth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = monthA11y },
                ) {
                    Text(
                        text = stringResource(
                            R.string.action_cycle_month,
                            uiState.content.selectedMonthLabel,
                        ),
                    )
                }
                Text(
                    text = stringResource(
                        R.string.member_expenses_total,
                        uiState.content.totals.total.formatBrl(),
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(
                        R.string.member_expenses_count,
                        uiState.content.monthExpenseCount,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(
                        R.string.member_expenses_totals_breakdown,
                        uiState.content.totals.pending.formatBrl(),
                        uiState.content.totals.paid.formatBrl(),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (uiState.content.categoryTotals.isNotEmpty()) {
                    Text(
                        text = stringResource(R.string.member_category_totals_title),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    uiState.content.categoryTotals.forEach { categoryTotal ->
                        Text(
                            text = stringResource(
                                R.string.member_category_total_row,
                                categoryTotal.categoryLabel,
                                categoryTotal.amount.formatBrl(),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                uiState.content.highBalanceAlert?.let { alert ->
                    Text(
                        text = stringResource(
                            R.string.member_high_balance_alert,
                            alert.displayName,
                            alert.net.formatBrl(),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (uiState.content.newExpenseCount > 0) {
                    Text(
                        text = stringResource(
                            R.string.member_new_expenses_badge,
                            uiState.content.newExpenseCount,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                }
                Text(
                    text = stringResource(R.string.member_balances_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                uiState.content.balances.forEach { balance ->
                    BalanceRow(balance = balance)
                }
                OutlinedTextField(
                    value = uiState.content.titleQuery,
                    onValueChange = onTitleQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.member_search_title_label)) },
                    singleLine = true,
                )
                val statusA11y = stringResource(R.string.a11y_filter_status)
                OutlinedButton(
                    onClick = onCycleStatusFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = statusA11y },
                ) {
                    Text(
                        text = when (uiState.content.statusFilter) {
                            ExpenseStatusFilter.ALL ->
                                stringResource(R.string.action_filter_show_pending)
                            ExpenseStatusFilter.PENDING ->
                                stringResource(R.string.action_filter_show_paid)
                            ExpenseStatusFilter.PAID ->
                                stringResource(R.string.action_filter_show_all)
                        },
                    )
                }
                val categoryA11y = stringResource(R.string.a11y_filter_category)
                OutlinedButton(
                    onClick = onCycleCategoryFilter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = categoryA11y },
                ) {
                    Text(
                        text = uiState.content.categoryFilter?.let { category ->
                            stringResource(R.string.action_filter_category_selected, category)
                        } ?: stringResource(R.string.action_filter_category_all),
                    )
                }
                if (uiState.content.categoryFilter != null) {
                    OutlinedButton(
                        onClick = onToggleFavoriteCategory,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = if (uiState.content.favoriteCategory == uiState.content.categoryFilter) {
                                stringResource(R.string.action_unfavorite_category)
                            } else {
                                stringResource(
                                    R.string.action_favorite_category,
                                    uiState.content.categoryFilter.orEmpty(),
                                )
                            },
                        )
                    }
                }
                uiState.content.favoriteCategory?.let { favorite ->
                    Text(
                        text = stringResource(R.string.member_favorite_category, favorite),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                val compactA11y = stringResource(R.string.a11y_compact_list)
                OutlinedButton(
                    onClick = onToggleCompactList,
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentDescription = compactA11y },
                ) {
                    Text(
                        text = if (uiState.content.compactList) {
                            stringResource(R.string.action_compact_list_on)
                        } else {
                            stringResource(R.string.action_compact_list_off)
                        },
                    )
                }
                OutlinedButton(
                    onClick = onCyclePayerFilter,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    val payerLabel = uiState.content.availablePayers
                        .firstOrNull { it.first == uiState.content.payerFilterId }
                        ?.second
                    Text(
                        text = payerLabel?.let {
                            stringResource(R.string.action_filter_payer_selected, it)
                        } ?: stringResource(R.string.action_filter_payer_all),
                    )
                }
                OutlinedButton(
                    onClick = onCycleSortOrder,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = when (uiState.content.sortOrder) {
                            ExpenseSortOrder.DATE_LABEL ->
                                stringResource(R.string.action_sort_by_date)
                            ExpenseSortOrder.AMOUNT_DESC ->
                                stringResource(R.string.action_sort_by_amount_desc)
                            ExpenseSortOrder.AMOUNT_ASC ->
                                stringResource(R.string.action_sort_by_amount_asc)
                            ExpenseSortOrder.TITLE ->
                                stringResource(R.string.action_sort_by_title)
                        },
                    )
                }
                if (uiState.content.hasActiveListFilters) {
                    Text(
                        text = stringResource(
                            R.string.member_active_filters_summary,
                            uiState.content.activeFilterCount,
                            uiState.content.visibleExpenses.size,
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    val clearFiltersA11y = stringResource(R.string.a11y_clear_list_filters)
                    OutlinedButton(
                        onClick = onClearListFilters,
                        modifier = Modifier
                            .fillMaxWidth()
                            .semantics { contentDescription = clearFiltersA11y },
                    ) {
                        Text(text = stringResource(R.string.action_clear_list_filters))
                    }
                }
                when {
                    uiState.content.isFilteredEmpty -> {
                        Text(
                            text = stringResource(R.string.member_expenses_filtered_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    uiState.content.visibleExpenses.isEmpty() -> {
                        Text(
                            text = stringResource(R.string.member_expenses_month_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            uiState.content.visibleExpenses.forEach { expense ->
                                ExpenseRow(
                                    expense = expense,
                                    splitRule = uiState.content.splitRule,
                                    viewerMemberId = uiState.content.viewerMemberId,
                                    isEditingAmount = uiState.content.editingAmountExpenseId == expense.id,
                                    draftEditAmountReais = uiState.content.draftEditAmountReais,
                                    isEditingDetails = uiState.content.editingDetailsExpenseId == expense.id,
                                    draftEditTitle = uiState.content.draftEditTitle,
                                    draftEditNote = uiState.content.draftEditNote,
                                    onMarkPaid = onMarkPaid,
                                    onReopenExpense = onReopenExpense,
                                    onStartEditAmount = onStartEditAmount,
                                    onDraftEditAmountChanged = onDraftEditAmountChanged,
                                    onSaveEditAmount = onSaveEditAmount,
                                    onStartEditDetails = onStartEditDetails,
                                    onDraftEditTitleChanged = onDraftEditTitleChanged,
                                    onDraftEditNoteChanged = onDraftEditNoteChanged,
                                    onSaveEditDetails = onSaveEditDetails,
                                    pinnedExpenseId = uiState.content.pinnedExpenseId,
                                    compactList = uiState.content.compactList,
                                    onDuplicateExpense = onDuplicateExpense,
                                    onTogglePinExpense = onTogglePinExpense,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddExpenseForm(
    content: ExpenseListContent,
    onDraftTitleChanged: (String) -> Unit,
    onDraftAmountChanged: (String) -> Unit,
    onDraftNoteChanged: (String) -> Unit,
    onAddExpense: () -> Unit,
    onCycleTemplate: () -> Unit,
    onApplyTemplate: () -> Unit,
    onCyclePreferredCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.member_add_expense_title),
            style = MaterialTheme.typography.titleSmall,
        )
        OutlinedButton(
            onClick = onCycleTemplate,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = content.selectedTemplate?.let { template ->
                    stringResource(
                        R.string.action_cycle_template_selected,
                        template.title,
                        Money.brl(template.amountMinor).formatBrl(),
                    )
                } ?: stringResource(R.string.action_cycle_template),
            )
        }
        if (content.selectedTemplate != null) {
            OutlinedButton(
                onClick = onApplyTemplate,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.action_apply_template))
            }
        }
        val preferredCategoryA11y = stringResource(R.string.a11y_preferred_category)
        OutlinedButton(
            onClick = onCyclePreferredCategory,
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = preferredCategoryA11y },
        ) {
            Text(
                text = stringResource(
                    R.string.action_preferred_category,
                    content.preferredCategory,
                ),
            )
        }
        OutlinedTextField(
            value = content.draftTitle,
            onValueChange = onDraftTitleChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.member_add_expense_name_label)) },
            singleLine = true,
            isError = content.formError && content.draftTitle.isBlank(),
        )
        OutlinedTextField(
            value = content.draftAmountReais,
            onValueChange = onDraftAmountChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.member_add_expense_amount_label)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            isError = content.formError && content.draftAmountReais.toLongOrNull().orZero() <= 0L,
        )
        OutlinedTextField(
            value = content.draftNote,
            onValueChange = onDraftNoteChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.member_add_expense_note_label)) },
            singleLine = true,
        )
        if (content.formError) {
            Text(
                text = stringResource(R.string.member_add_expense_error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Button(
            onClick = onAddExpense,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = stringResource(R.string.action_add_expense))
        }
    }
}

@Composable
private fun BalanceRow(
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

@Composable
private fun ExpenseRow(
    expense: ExpenseSummary,
    splitRule: com.contaconjunta.core.split.domain.SplitRule,
    viewerMemberId: String,
    isEditingAmount: Boolean,
    draftEditAmountReais: String,
    isEditingDetails: Boolean,
    draftEditTitle: String,
    draftEditNote: String,
    onMarkPaid: (String) -> Unit,
    onReopenExpense: (String) -> Unit,
    onStartEditAmount: (String, Long) -> Unit,
    onDraftEditAmountChanged: (String) -> Unit,
    onSaveEditAmount: () -> Unit,
    onStartEditDetails: (String, String, String) -> Unit,
    onDraftEditTitleChanged: (String) -> Unit,
    onDraftEditNoteChanged: (String) -> Unit,
    onSaveEditDetails: () -> Unit,
    onDuplicateExpense: (String) -> Unit,
    pinnedExpenseId: String?,
    compactList: Boolean,
    onTogglePinExpense: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val amountLabel = Money.brl(expense.amountMinor).formatBrl()
    val statusLabel = if (expense.isPaid) {
        stringResource(R.string.expense_status_paid)
    } else {
        stringResource(R.string.expense_status_pending)
    }
    val parts = SplitCalculator.splitAmount(expense.amountMinor, splitRule)
    val personalShare = Money.brl(parts.getValue(viewerMemberId)).formatBrl()
    val description = stringResource(
        R.string.member_expense_row_a11y,
        expense.title,
        amountLabel,
        expense.paidByLabel,
        statusLabel,
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = expense.title,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = amountLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        if (pinnedExpenseId == expense.id) {
            Text(
                text = stringResource(R.string.member_expense_pinned),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        if (expense.isNewExpense) {
            Text(
                text = stringResource(R.string.member_expense_new_badge),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
        }
        if (!compactList) {
            Text(
                text = stringResource(R.string.member_expense_your_share, personalShare),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = stringResource(
                    R.string.member_expense_meta,
                    expense.categoryLabel,
                    expense.paidByLabel,
                    expense.recordedOnLabel,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (expense.note.isNotBlank()) {
                Text(
                    text = stringResource(R.string.member_expense_note, expense.note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            expense.receiptFileName?.takeIf { it.isNotBlank() }?.let { fileName ->
                Text(
                    text = stringResource(R.string.member_expense_receipt, fileName),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            }
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.bodySmall,
                color = if (expense.isPaid) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
            val anaShare = Money.brl(parts.getValue(HouseholdSeed.MEMBER_ANA)).formatBrl()
            val brunoShare = Money.brl(parts.getValue(HouseholdSeed.MEMBER_BRUNO)).formatBrl()
            Text(
                text = stringResource(
                    R.string.member_expense_split,
                    splitRule.label,
                    anaShare,
                    brunoShare,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Text(
                text = stringResource(
                    R.string.member_expense_meta,
                    expense.categoryLabel,
                    expense.paidByLabel,
                    statusLabel,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!expense.isPaid) {
            if (isEditingDetails) {
                OutlinedTextField(
                    value = draftEditTitle,
                    onValueChange = onDraftEditTitleChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.member_edit_title_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = draftEditNote,
                    onValueChange = onDraftEditNoteChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.member_edit_note_label)) },
                    singleLine = true,
                )
                Button(
                    onClick = onSaveEditDetails,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_save_details))
                }
            } else {
                OutlinedButton(
                    onClick = { onStartEditDetails(expense.id, expense.title, expense.note) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_edit_details))
                }
            }
            if (isEditingAmount) {
                OutlinedTextField(
                    value = draftEditAmountReais,
                    onValueChange = onDraftEditAmountChanged,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.member_edit_amount_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                Button(
                    onClick = onSaveEditAmount,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_save_amount))
                }
            } else {
                OutlinedButton(
                    onClick = { onStartEditAmount(expense.id, expense.amountMinor) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_edit_amount))
                }
            }
            OutlinedButton(
                onClick = { onTogglePinExpense(expense.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (pinnedExpenseId == expense.id) {
                        stringResource(R.string.action_unpin_expense)
                    } else {
                        stringResource(R.string.action_pin_expense)
                    },
                )
            }
            OutlinedButton(
                onClick = { onDuplicateExpense(expense.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.action_duplicate_expense))
            }
            Button(
                onClick = { onMarkPaid(expense.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.action_mark_expense_paid))
            }
        } else {
            OutlinedButton(
                onClick = { onTogglePinExpense(expense.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = if (pinnedExpenseId == expense.id) {
                        stringResource(R.string.action_unpin_expense)
                    } else {
                        stringResource(R.string.action_pin_expense)
                    },
                )
            }
            OutlinedButton(
                onClick = { onDuplicateExpense(expense.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.action_duplicate_expense))
            }
            OutlinedButton(
                onClick = { onReopenExpense(expense.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.action_reopen_expense))
            }
        }
    }
}

private fun Long?.orZero(): Long = this ?: 0L
