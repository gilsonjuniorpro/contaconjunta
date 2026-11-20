package com.contaconjunta.feature.member.expenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contaconjunta.core.expense.domain.AddExpenseInput
import com.contaconjunta.core.expense.domain.ExpenseError
import com.contaconjunta.core.expense.domain.ExpenseRepository
import com.contaconjunta.core.expense.domain.ExpenseSummary
import com.contaconjunta.core.expense.domain.RecurringExpenseTemplate
import com.contaconjunta.core.expense.domain.RecurringExpenseTemplates
import com.contaconjunta.core.split.data.mock.HouseholdSeed
import com.contaconjunta.core.split.domain.SplitRule
import com.contaconjunta.core.split.domain.SplitRuleCatalog
import com.contaconjunta.core.split.domain.SplitRuleRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ExpenseListViewModel @Inject constructor(
    private val expenseRepository: ExpenseRepository,
    private val splitRuleRepository: SplitRuleRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExpenseListUiState>(ExpenseListUiState.Loading)
    val uiState: StateFlow<ExpenseListUiState> = _uiState.asStateFlow()

    private var statusFilter: ExpenseStatusFilter = ExpenseStatusFilter.ALL
    private var categoryFilter: String? = null
    private var favoriteCategory: String? = null
    private var payerFilterId: String? = null
    private var sortOrder: ExpenseSortOrder = ExpenseSortOrder.DATE_LABEL
    private var selectedMonthKey: String = "2025-11"
    private var cached: List<ExpenseSummary> = emptyList()
    private var activeSplitRule: SplitRule = SplitRuleCatalog.equal
    private var draftTitle: String = ""
    private var draftAmountReais: String = ""
    private var draftNote: String = ""
    private var titleQuery: String = ""
    private var editingAmountExpenseId: String? = null
    private var draftEditAmountReais: String = ""
    private var editingDetailsExpenseId: String? = null
    private var draftEditTitle: String = ""
    private var draftEditNote: String = ""
    private var selectedTemplate: RecurringExpenseTemplate? = null
    private var pinnedExpenseId: String? = null
    private var compactList: Boolean = false
    private var preferredCategory: String = DEFAULT_CATEGORY

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.value = ExpenseListUiState.Loading
            activeSplitRule = splitRuleRepository.currentRule().getOrDefault(SplitRuleCatalog.equal)
            val result = expenseRepository.listExpenses()
            _uiState.value = result.fold(
                onSuccess = { expenses ->
                    cached = expenses
                    if (expenses.isEmpty()) {
                        ExpenseListUiState.Empty
                    } else {
                        ExpenseListUiState.Success(currentContent(expenses))
                    }
                },
                onFailure = { error ->
                    ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                },
            )
        }
    }

    fun onDraftTitleChanged(value: String) {
        draftTitle = value
        patchSuccess { it.copy(draftTitle = value, formError = false) }
    }

    fun onDraftAmountChanged(value: String) {
        draftAmountReais = value.filter { it.isDigit() }
        patchSuccess { it.copy(draftAmountReais = draftAmountReais, formError = false) }
    }

    fun onDraftNoteChanged(value: String) {
        draftNote = value
        patchSuccess { it.copy(draftNote = value) }
    }

    fun onTitleQueryChanged(value: String) {
        titleQuery = value
        patchSuccess { it.copy(titleQuery = value) }
    }

    fun onAddExpense() {
        val amountMinor = draftAmountReais.toLongOrNull()?.times(100) ?: 0L
        if (draftTitle.isBlank() || amountMinor <= 0L) {
            patchSuccess { it.copy(formError = true) }
            return
        }
        viewModelScope.launch {
            val result = expenseRepository.addExpense(
                AddExpenseInput(
                    title = draftTitle.trim(),
                    categoryLabel = preferredCategory,
                    amountMinor = amountMinor,
                    paidByMemberId = HouseholdSeed.MEMBER_BRUNO,
                    paidByLabel = "Bruno",
                    note = draftNote,
                ),
            )
            result.onSuccess {
                draftTitle = ""
                draftAmountReais = ""
                draftNote = ""
                refresh()
            }.onFailure { error ->
                _uiState.value = ExpenseListUiState.Error(
                    reason = error.toReason(),
                    canRetry = true,
                )
            }
        }
    }

    fun onCycleStatusFilter() {
        statusFilter = when (statusFilter) {
            ExpenseStatusFilter.ALL -> ExpenseStatusFilter.PENDING
            ExpenseStatusFilter.PENDING -> ExpenseStatusFilter.PAID
            ExpenseStatusFilter.PAID -> ExpenseStatusFilter.ALL
        }
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(
                current.content.copy(statusFilter = statusFilter),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = ExpenseListUiState.Success(currentContent(cached))
        }
    }

    fun onCycleCategoryFilter() {
        val categories = currentContent(cached).availableCategories
        categoryFilter = when {
            categories.isEmpty() -> null
            categoryFilter == null -> categories.first()
            else -> {
                val index = categories.indexOf(categoryFilter)
                if (index < 0 || index >= categories.lastIndex) null else categories[index + 1]
            }
        }
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(
                current.content.copy(categoryFilter = categoryFilter),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = ExpenseListUiState.Success(currentContent(cached))
        }
    }

    fun onCycleMonth() {
        val months = cached.map { it.monthKey }.distinct().sortedDescending()
        if (months.isEmpty()) return
        val index = months.indexOf(selectedMonthKey)
        selectedMonthKey = if (index < 0 || index >= months.lastIndex) {
            months.first()
        } else {
            months[index + 1]
        }
        categoryFilter = null
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(
                current.content.copy(
                    selectedMonthKey = selectedMonthKey,
                    categoryFilter = null,
                ),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = ExpenseListUiState.Success(currentContent(cached))
        }
    }

    fun onCyclePayerFilter() {
        val payers = currentContent(cached).availablePayers.map { it.first }
        payerFilterId = when {
            payers.isEmpty() -> null
            payerFilterId == null -> payers.first()
            else -> {
                val index = payers.indexOf(payerFilterId)
                if (index < 0 || index >= payers.lastIndex) null else payers[index + 1]
            }
        }
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(
                current.content.copy(payerFilterId = payerFilterId),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = ExpenseListUiState.Success(currentContent(cached))
        }
    }

    fun onToggleFavoriteCategory() {
        val currentFilter = categoryFilter
        favoriteCategory = when {
            currentFilter == null -> favoriteCategory
            favoriteCategory == currentFilter -> null
            else -> currentFilter
        }
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(
                current.content.copy(favoriteCategory = favoriteCategory),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = ExpenseListUiState.Success(currentContent(cached))
        }
    }

    fun onCycleSortOrder() {
        sortOrder = when (sortOrder) {
            ExpenseSortOrder.DATE_LABEL -> ExpenseSortOrder.AMOUNT_DESC
            ExpenseSortOrder.AMOUNT_DESC -> ExpenseSortOrder.AMOUNT_ASC
            ExpenseSortOrder.AMOUNT_ASC -> ExpenseSortOrder.TITLE
            ExpenseSortOrder.TITLE -> ExpenseSortOrder.DATE_LABEL
        }
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(
                current.content.copy(sortOrder = sortOrder),
            )
        } else if (cached.isNotEmpty()) {
            _uiState.value = ExpenseListUiState.Success(currentContent(cached))
        }
    }

    fun onMarkPaid(expenseId: String) {
        viewModelScope.launch {
            val result = expenseRepository.markExpensePaid(expenseId)
            result.onSuccess { refresh() }
                .onFailure { error ->
                    _uiState.value = ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    fun onReopenExpense(expenseId: String) {
        viewModelScope.launch {
            val result = expenseRepository.reopenExpense(expenseId)
            result.onSuccess { refresh() }
                .onFailure { error ->
                    _uiState.value = ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    fun onStartEditAmount(expenseId: String, currentAmountMinor: Long) {
        editingAmountExpenseId = expenseId
        draftEditAmountReais = (currentAmountMinor / 100).toString()
        patchSuccess {
            it.copy(
                editingAmountExpenseId = expenseId,
                draftEditAmountReais = draftEditAmountReais,
            )
        }
    }

    fun onDraftEditAmountChanged(value: String) {
        draftEditAmountReais = value.filter { it.isDigit() }
        patchSuccess { it.copy(draftEditAmountReais = draftEditAmountReais) }
    }

    fun onSaveEditAmount() {
        val expenseId = editingAmountExpenseId ?: return
        val amountMinor = draftEditAmountReais.toLongOrNull()?.times(100) ?: 0L
        if (amountMinor <= 0L) return
        viewModelScope.launch {
            expenseRepository.updateExpenseAmount(expenseId, amountMinor)
                .onSuccess {
                    editingAmountExpenseId = null
                    draftEditAmountReais = ""
                    refresh()
                }
                .onFailure { error ->
                    _uiState.value = ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    fun onStartEditDetails(expenseId: String, title: String, note: String) {
        editingDetailsExpenseId = expenseId
        draftEditTitle = title
        draftEditNote = note
        patchSuccess {
            it.copy(
                editingDetailsExpenseId = expenseId,
                draftEditTitle = title,
                draftEditNote = note,
            )
        }
    }

    fun onDraftEditTitleChanged(value: String) {
        draftEditTitle = value
        patchSuccess { it.copy(draftEditTitle = value) }
    }

    fun onDraftEditNoteChanged(value: String) {
        draftEditNote = value
        patchSuccess { it.copy(draftEditNote = value) }
    }

    fun onTogglePinExpense(expenseId: String) {
        pinnedExpenseId = if (pinnedExpenseId == expenseId) null else expenseId
        patchSuccess { it.copy(pinnedExpenseId = pinnedExpenseId) }
    }

    fun onToggleCompactList() {
        compactList = !compactList
        patchSuccess { it.copy(compactList = compactList) }
    }

    fun onCyclePreferredCategory() {
        val options = (listOf(DEFAULT_CATEGORY) + currentContent(cached).availableCategories)
            .distinct()
        if (options.isEmpty()) return
        val index = options.indexOf(preferredCategory)
        preferredCategory = if (index < 0 || index >= options.lastIndex) {
            options.first()
        } else {
            options[index + 1]
        }
        patchSuccess { it.copy(preferredCategory = preferredCategory) }
    }

    fun onClearListFilters() {
        statusFilter = ExpenseStatusFilter.ALL
        categoryFilter = null
        payerFilterId = null
        titleQuery = ""
        patchSuccess {
            it.copy(
                statusFilter = statusFilter,
                categoryFilter = null,
                payerFilterId = null,
                titleQuery = "",
            )
        }
    }

    fun onCycleTemplate() {
        selectedTemplate = RecurringExpenseTemplates.cycle(selectedTemplate?.id)
        patchSuccess { it.copy(selectedTemplate = selectedTemplate) }
    }

    fun onApplyTemplate() {
        val template = selectedTemplate ?: return
        draftTitle = template.title
        draftAmountReais = (template.amountMinor / 100).toString()
        draftNote = "Template ${template.id}"
        patchSuccess {
            it.copy(
                draftTitle = draftTitle,
                draftAmountReais = draftAmountReais,
                draftNote = draftNote,
                formError = false,
            )
        }
    }

    fun onDuplicateExpense(expenseId: String) {
        viewModelScope.launch {
            expenseRepository.duplicateExpense(expenseId)
                .onSuccess { refresh() }
                .onFailure { error ->
                    _uiState.value = ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    fun onSaveEditDetails() {
        val expenseId = editingDetailsExpenseId ?: return
        if (draftEditTitle.isBlank()) return
        viewModelScope.launch {
            expenseRepository.updateExpenseDetails(expenseId, draftEditTitle, draftEditNote)
                .onSuccess {
                    editingDetailsExpenseId = null
                    draftEditTitle = ""
                    draftEditNote = ""
                    refresh()
                }
                .onFailure { error ->
                    _uiState.value = ExpenseListUiState.Error(
                        reason = error.toReason(),
                        canRetry = true,
                    )
                }
        }
    }

    private fun currentContent(expenses: List<ExpenseSummary>) =
        ExpenseListContent(
            expenses = expenses,
            selectedMonthKey = selectedMonthKey,
            statusFilter = statusFilter,
            categoryFilter = categoryFilter,
            favoriteCategory = favoriteCategory,
            payerFilterId = payerFilterId,
            sortOrder = sortOrder,
            splitRule = activeSplitRule,
            draftTitle = draftTitle,
            draftAmountReais = draftAmountReais,
            draftNote = draftNote,
            titleQuery = titleQuery,
            editingAmountExpenseId = editingAmountExpenseId,
            draftEditAmountReais = draftEditAmountReais,
            editingDetailsExpenseId = editingDetailsExpenseId,
            draftEditTitle = draftEditTitle,
            draftEditNote = draftEditNote,
            selectedTemplate = selectedTemplate,
            pinnedExpenseId = pinnedExpenseId,
            compactList = compactList,
            preferredCategory = preferredCategory,
        )

    private fun patchSuccess(transform: (ExpenseListContent) -> ExpenseListContent) {
        val current = _uiState.value
        if (current is ExpenseListUiState.Success) {
            _uiState.value = ExpenseListUiState.Success(transform(current.content))
        }
    }

    companion object {
        const val DEFAULT_CATEGORY = "Outros"
    }
}

private fun Throwable.toReason(): ExpenseListErrorReason =
    when (this) {
        is ExpenseError.Unavailable -> ExpenseListErrorReason.UNAVAILABLE
        is ExpenseError.NotFound -> ExpenseListErrorReason.NOT_FOUND
        is ExpenseError.Invalid -> ExpenseListErrorReason.INVALID
        else -> ExpenseListErrorReason.UNKNOWN
    }
