package com.laos225001.sochitieu.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.laos225001.sochitieu.data.CategoryStat
import com.laos225001.sochitieu.data.DayTransactionGroup
import com.laos225001.sochitieu.data.FormatUtils
import com.laos225001.sochitieu.data.Transaction
import com.laos225001.sochitieu.data.TransactionRepository
import com.laos225001.sochitieu.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Calendar

enum class MainTab {
    OVERVIEW,
    STATISTICS
}

data class MainUiState(
    val currentTab: MainTab = MainTab.OVERVIEW,
    val selectedYear: Int,
    val selectedMonth: Int, // 0-based (Calendar.JANUARY = 0)
    val searchQuery: String = "",
    val allTransactions: List<Transaction> = emptyList(),
    val monthlyTransactions: List<Transaction> = emptyList(),
    val groupedTransactions: List<DayTransactionGroup> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val expenseCount: Int = 0,
    val expenseCategoryStats: List<CategoryStat> = emptyList(),
    val showEditorSheet: Boolean = false,
    val editingTransaction: Transaction? = null,
    val pendingDeleteTransaction: Transaction? = null
) {
    val monthTitle: String
        get() = FormatUtils.formatMonthTitle(selectedYear, selectedMonth)

    val isCurrentMonth: Boolean
        get() {
            val now = Calendar.getInstance()
            return selectedYear == now.get(Calendar.YEAR) &&
                selectedMonth == now.get(Calendar.MONTH)
        }

    val topExpenseCategory: CategoryStat?
        get() = expenseCategoryStats.firstOrNull()

    val averageExpense: Long
        get() = if (expenseCount > 0) totalExpense / expenseCount else 0L
}

class ExpenseViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    private val initialCal = Calendar.getInstance()
    private val _uiState = MutableStateFlow(
        recomputeState(
            base = MainUiState(
                selectedYear = initialCal.get(Calendar.YEAR),
                selectedMonth = initialCal.get(Calendar.MONTH)
            ),
            allTransactions = repository.loadTransactions()
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun previousMonth() {
        shiftMonth(-1)
    }

    fun nextMonth() {
        shiftMonth(1)
    }

    fun goToCurrentMonth() {
        val now = Calendar.getInstance()
        _uiState.update { current ->
            recomputeState(
                base = current.copy(
                    selectedYear = now.get(Calendar.YEAR),
                    selectedMonth = now.get(Calendar.MONTH)
                ),
                allTransactions = current.allTransactions
            )
        }
    }

    private fun shiftMonth(delta: Int) {
        _uiState.update { current ->
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, current.selectedYear)
                set(Calendar.MONTH, current.selectedMonth)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, delta)
            }
            recomputeState(
                base = current.copy(
                    selectedYear = cal.get(Calendar.YEAR),
                    selectedMonth = cal.get(Calendar.MONTH)
                ),
                allTransactions = current.allTransactions
            )
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { current ->
            recomputeState(
                base = current.copy(searchQuery = query),
                allTransactions = current.allTransactions
            )
        }
    }

    fun openAddTransaction() {
        _uiState.update {
            it.copy(
                showEditorSheet = true,
                editingTransaction = null
            )
        }
    }

    fun openEditTransaction(transaction: Transaction) {
        _uiState.update {
            it.copy(
                showEditorSheet = true,
                editingTransaction = transaction
            )
        }
    }

    fun dismissEditor() {
        _uiState.update {
            it.copy(
                showEditorSheet = false,
                editingTransaction = null
            )
        }
    }

    fun saveTransaction(
        existingId: String?,
        type: TransactionType,
        amount: Long,
        category: String,
        note: String,
        dateMillis: Long
    ) {
        val trimmedNote = note.trim()
        val updatedList = if (existingId == null) {
            repository.addTransaction(
                Transaction(
                    type = type,
                    amount = amount,
                    category = category,
                    note = trimmedNote,
                    dateMillis = dateMillis
                )
            )
        } else {
            repository.updateTransaction(
                Transaction(
                    id = existingId,
                    type = type,
                    amount = amount,
                    category = category,
                    note = trimmedNote,
                    dateMillis = dateMillis
                )
            )
        }

        // Chuyển bộ chọn tháng tới tháng của giao dịch vừa lưu để người dùng thấy ngay kết quả
        val (txYear, txMonth) = FormatUtils.yearMonthOf(dateMillis)
        _uiState.update { current ->
            recomputeState(
                base = current.copy(
                    selectedYear = txYear,
                    selectedMonth = txMonth,
                    showEditorSheet = false,
                    editingTransaction = null
                ),
                allTransactions = updatedList
            )
        }
    }

    fun requestDeleteTransaction(transaction: Transaction) {
        _uiState.update { it.copy(pendingDeleteTransaction = transaction) }
    }

    fun dismissDeleteDialog() {
        _uiState.update { it.copy(pendingDeleteTransaction = null) }
    }

    fun confirmDeleteTransaction() {
        val target = _uiState.value.pendingDeleteTransaction ?: return
        val updatedList = repository.deleteTransaction(target.id)
        _uiState.update { current ->
            recomputeState(
                base = current.copy(
                    pendingDeleteTransaction = null,
                    showEditorSheet = if (current.editingTransaction?.id == target.id) false else current.showEditorSheet,
                    editingTransaction = if (current.editingTransaction?.id == target.id) null else current.editingTransaction
                ),
                allTransactions = updatedList
            )
        }
    }

    /**
     * Tính toán lại toàn bộ chỉ số tháng, nhóm theo ngày và thống kê chi tiêu.
     */
    private fun recomputeState(
        base: MainUiState,
        allTransactions: List<Transaction>
    ): MainUiState {
        val monthly = allTransactions.filter { tx ->
            val (txYear, txMonth) = FormatUtils.yearMonthOf(tx.dateMillis)
            txYear == base.selectedYear && txMonth == base.selectedMonth
        }.sortedByDescending { it.dateMillis }

        val totalIncome = monthly
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val expenses = monthly.filter { it.type == TransactionType.EXPENSE }
        val totalExpense = expenses.sumOf { it.amount }
        val balance = totalIncome - totalExpense

        val normalizedQuery = base.searchQuery.trim()
        val filtered = if (normalizedQuery.isEmpty()) {
            monthly
        } else {
            monthly.filter { tx ->
                tx.note.contains(normalizedQuery, ignoreCase = true) ||
                    tx.category.contains(normalizedQuery, ignoreCase = true)
            }
        }

        val grouped = filtered
            .groupBy { FormatUtils.dayKey(it.dateMillis) }
            .entries
            .sortedByDescending { it.key }
            .map { (dayKey, items) ->
                val sortedItems = items.sortedByDescending { it.dateMillis }
                val firstDate = sortedItems.first().dateMillis
                DayTransactionGroup(
                    dayKey = dayKey,
                    dayStartMillis = FormatUtils.startOfDayMillis(firstDate),
                    displayTitle = FormatUtils.formatDayHeader(firstDate),
                    totalIncome = sortedItems.filter { it.type == TransactionType.INCOME }.sumOf { it.amount },
                    totalExpense = sortedItems.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
                    transactions = sortedItems
                )
            }

        val categoryTotals = expenses
            .groupBy { it.category }
            .map { (category, list) ->
                category to (list.sumOf { it.amount } to list.size)
            }
            .sortedByDescending { it.second.first }

        val maxCategoryAmount = categoryTotals.maxOfOrNull { it.second.first } ?: 1L
        val stats = categoryTotals.map { (category, pair) ->
            val (amount, count) = pair
            val ratioToTotal = if (totalExpense > 0L) amount.toFloat() / totalExpense.toFloat() else 0f
            val ratioToMax = if (maxCategoryAmount > 0L) amount.toFloat() / maxCategoryAmount.toFloat() else 0f
            CategoryStat(
                category = category,
                amount = amount,
                count = count,
                percent = if (totalExpense > 0L) amount * 100.0 / totalExpense.toDouble() else 0.0,
                ratioToTotal = ratioToTotal.coerceIn(0f, 1f),
                ratioToMax = ratioToMax.coerceIn(0f, 1f)
            )
        }

        return base.copy(
            allTransactions = allTransactions,
            monthlyTransactions = monthly,
            groupedTransactions = grouped,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = balance,
            expenseCount = expenses.size,
            expenseCategoryStats = stats
        )
    }
}

class ExpenseViewModelFactory(
    private val repository: TransactionRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            return ExpenseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
