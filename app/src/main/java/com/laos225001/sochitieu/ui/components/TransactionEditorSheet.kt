package com.laos225001.sochitieu.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.laos225001.sochitieu.R
import com.laos225001.sochitieu.data.Categories
import com.laos225001.sochitieu.data.FormatUtils
import com.laos225001.sochitieu.data.Transaction
import com.laos225001.sochitieu.data.TransactionType
import com.laos225001.sochitieu.ui.theme.CategoryStyle
import com.laos225001.sochitieu.ui.theme.SoChiTieuTheme

private val QuickAmountPresets = listOf(20_000L, 50_000L, 100_000L, 200_000L, 500_000L)

/**
 * Form thêm mới hoặc chỉnh sửa giao dịch dạng ModalBottomSheet hiện đại.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionEditorSheet(
    editingTransaction: Transaction?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: String?,
        type: TransactionType,
        amount: Long,
        category: String,
        note: String,
        dateMillis: Long
    ) -> Unit,
    onDeleteRequest: (Transaction) -> Unit
) {
    val isEditing = editingTransaction != null
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financeColors = SoChiTieuTheme.financeColors

    var selectedType by rememberSaveable(editingTransaction?.id) {
        mutableStateOf(editingTransaction?.type ?: TransactionType.EXPENSE)
    }
    var amountText by rememberSaveable(editingTransaction?.id) {
        mutableStateOf(editingTransaction?.amount?.toString() ?: "")
    }
    var selectedCategory by rememberSaveable(editingTransaction?.id) {
        mutableStateOf(
            editingTransaction?.category ?: Categories.defaultFor(TransactionType.EXPENSE)
        )
    }
    var noteText by rememberSaveable(editingTransaction?.id) {
        mutableStateOf(editingTransaction?.note ?: "")
    }
    var dateMillis by rememberSaveable(editingTransaction?.id) {
        mutableLongStateOf(editingTransaction?.dateMillis ?: System.currentTimeMillis())
    }
    var amountError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    val invalidAmountMsg = stringResource(R.string.error_invalid_amount)
    val missingCategoryMsg = stringResource(R.string.error_missing_category)
    val availableCategories = remember(selectedType) { Categories.listFor(selectedType) }
    val parsedAmount = remember(amountText) { FormatUtils.parseAmountDigits(amountText) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Tiêu đề + nút đóng
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(
                        if (isEditing) R.string.dialog_edit_title else R.string.dialog_add_title
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_close_editor")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_cancel),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Segmented Button chọn Chi tiêu / Thu nhập
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("type_segmented_row")
            ) {
                val options = listOf(TransactionType.EXPENSE, TransactionType.INCOME)
                options.forEachIndexed { index, type ->
                    val isSelected = selectedType == type
                    val activeContainer = if (type == TransactionType.EXPENSE) {
                        financeColors.expenseContainer
                    } else {
                        financeColors.incomeContainer
                    }
                    val activeContent = if (type == TransactionType.EXPENSE) {
                        financeColors.expense
                    } else {
                        financeColors.income
                    }
                    SegmentedButton(
                        selected = isSelected,
                        onClick = {
                            if (selectedType != type) {
                                selectedType = type
                                val newList = Categories.listFor(type)
                                if (selectedCategory !in newList) {
                                    selectedCategory = newList.first()
                                }
                                categoryError = null
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = options.size
                        ),
                        colors = SegmentedButtonDefaults.colors(
                            activeContainerColor = activeContainer,
                            activeContentColor = activeContent,
                            activeBorderColor = activeContent.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("btn_type_${type.name.lowercase()}")
                    ) {
                        Text(
                            text = type.label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Ô nhập số tiền + xem trước định dạng VNĐ
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isDigit() }.take(12)
                        amountText = cleaned
                        if (amountError != null && FormatUtils.parseAmountDigits(cleaned) > 0L) {
                            amountError = null
                        }
                    },
                    label = { Text(stringResource(R.string.label_amount)) },
                    placeholder = { Text(stringResource(R.string.placeholder_amount)) },
                    suffix = {
                        Text(
                            text = "₫",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedType == TransactionType.INCOME) {
                                financeColors.income
                            } else {
                                financeColors.expense
                            }
                        )
                    },
                    isError = amountError != null,
                    supportingText = {
                        when {
                            amountError != null -> Text(amountError ?: "")
                            parsedAmount > 0L -> Text(
                                text = "= ${FormatUtils.formatVnd(parsedAmount)}",
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_amount")
                )

                // Gợi ý mệnh giá nhanh cho sinh viên
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickAmountPresets.forEach { preset ->
                        val label = "${preset / 1000}k"
                        SuggestionChip(
                            onClick = {
                                amountText = preset.toString()
                                amountError = null
                            },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("chip_amount_$label")
                        )
                    }
                }
            }

            // Chọn hạng mục dạng Chip trực quan
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.label_category),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableCategories.forEach { category ->
                        val isSelected = selectedCategory == category
                        val visual = CategoryStyle.forCategory(category, selectedType)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategory = category
                                categoryError = null
                            },
                            label = {
                                Text(
                                    text = category,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.Check else visual.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = visual.softBackground,
                                selectedLabelColor = visual.color,
                                selectedLeadingIconColor = visual.color
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                selectedBorderColor = visual.color.copy(alpha = 0.6f),
                                selectedBorderWidth = 1.2.dp
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("chip_category_$category")
                        )
                    }
                }
                if (categoryError != null) {
                    Text(
                        text = categoryError ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // Ghi chú
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(120) },
                label = { Text(stringResource(R.string.label_note)) },
                placeholder = { Text(stringResource(R.string.placeholder_note)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_note")
            )

            // Chọn ngày giao dịch
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, financeColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { showDatePicker = true }
                    .testTag("btn_pick_date")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = stringResource(R.string.action_select_date),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.label_date),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = FormatUtils.formatDayHeader(dateMillis),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = stringResource(R.string.action_edit),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Hàng nút Lưu / Xóa
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (editingTransaction != null) {
                    OutlinedButton(
                        onClick = { onDeleteRequest(editingTransaction) },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, financeColors.expense.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = financeColors.expense
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("btn_editor_delete")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.action_delete),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                Button(
                    onClick = {
                        val validAmount = FormatUtils.parseAmountDigits(amountText)
                        var hasError = false
                        if (validAmount <= 0L) {
                            amountError = invalidAmountMsg
                            hasError = true
                        }
                        if (selectedCategory.isBlank()) {
                            categoryError = missingCategoryMsg
                            hasError = true
                        }
                        if (!hasError) {
                            onSave(
                                editingTransaction?.id,
                                selectedType,
                                validAmount,
                                selectedCategory,
                                noteText,
                                dateMillis
                            )
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("btn_save_transaction")
                ) {
                    Text(
                        text = stringResource(
                            if (isEditing) R.string.action_update else R.string.action_save
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = FormatUtils.localMillisToUtcDatePickerMillis(dateMillis)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedUtc ->
                            dateMillis = FormatUtils.utcDatePickerMillisToLocalMillis(
                                utcMillis = selectedUtc,
                                timeSourceMillis = dateMillis
                            )
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("btn_confirm_date")
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm_date),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
