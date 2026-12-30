package com.laos225001.sochitieu.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.laos225001.sochitieu.R
import com.laos225001.sochitieu.data.DayTransactionGroup
import com.laos225001.sochitieu.data.FormatUtils
import com.laos225001.sochitieu.data.Transaction
import com.laos225001.sochitieu.ui.components.EmptyStateView
import com.laos225001.sochitieu.ui.components.MonthSelectorBar
import com.laos225001.sochitieu.ui.components.TransactionRow
import com.laos225001.sochitieu.ui.theme.SoChiTieuTheme
import com.laos225001.sochitieu.viewmodel.MainUiState

/**
 * Màn hình Tổng quan (Sổ thu chi theo tháng).
 */
@Composable
fun OverviewScreen(
    uiState: MainUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("overview_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Tiêu đề + nhãn Offline
            item(key = "header") {
                OverviewHeader()
            }

            // Thanh chọn tháng
            item(key = "month_selector") {
                MonthSelectorBar(
                    monthTitle = uiState.monthTitle,
                    isCurrentMonth = uiState.isCurrentMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onJumpToCurrentMonth = onJumpToCurrentMonth
                )
            }

            // Thẻ tóm tắt tài chính tháng
            item(key = "summary_card") {
                MonthlySummaryCard(
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                    balance = uiState.balance
                )
            }

            // Thanh tìm kiếm
            item(key = "search_bar") {
                TransactionSearchBar(
                    query = uiState.searchQuery,
                    onQueryChanged = onSearchQueryChanged
                )
            }

            // Danh sách nhóm theo ngày hoặc Empty State
            if (uiState.groupedTransactions.isEmpty()) {
                item(key = "empty_state") {
                    if (uiState.searchQuery.isNotBlank()) {
                        EmptyStateView(
                            icon = Icons.Rounded.SearchOff,
                            title = stringResource(R.string.empty_search_title),
                            description = stringResource(
                                R.string.empty_search_desc,
                                uiState.searchQuery.trim()
                            )
                        )
                    } else {
                        EmptyStateView(
                            icon = Icons.Rounded.ReceiptLong,
                            title = stringResource(R.string.empty_month_title),
                            description = stringResource(R.string.empty_month_desc)
                        )
                    }
                }
            } else {
                items(
                    items = uiState.groupedTransactions,
                    key = { it.dayKey }
                ) { group ->
                    DayTransactionGroupCard(
                        group = group,
                        onEditTransaction = onEditTransaction,
                        onDeleteTransaction = onDeleteTransaction
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Surface(
            shape = RoundedCornerShape(99.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.badge_offline),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun MonthlySummaryCard(
    totalIncome: Long,
    totalExpense: Long,
    balance: Long
) {
    val financeColors = SoChiTieuTheme.financeColors
    val spentRatioTarget = if (totalIncome > 0L) {
        (totalExpense.toFloat() / totalIncome.toFloat()).coerceIn(0f, 1f)
    } else if (totalExpense > 0L) {
        1f
    } else {
        0f
    }
    val animatedSpentRatio by animateFloatAsState(
        targetValue = spentRatioTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "summary_spent_ratio"
    )

    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            financeColors.heroStart,
            financeColors.heroMid,
            financeColors.heroEnd
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradientBrush)
            .drawBehind {
                // Họa tiết vòng tròn mờ tạo chiều sâu tinh tế cho thẻ số dư
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.05f),
                    radius = size.height * 0.45f,
                    center = Offset(size.width * 0.08f, size.height * 0.95f)
                )
            }
            .padding(20.dp)
            .testTag("summary_card")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.summary_balance),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Text(
                    text = FormatUtils.formatBalanceVnd(balance),
                    style = MaterialTheme.typography.displaySmall,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("text_balance")
                )
            }

            // Thanh tiến độ tỷ lệ chi tiêu so với thu nhập
            if (totalIncome > 0L || totalExpense > 0L) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedSpentRatio)
                                .height(7.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    if (totalExpense > totalIncome && totalIncome > 0L) {
                                        Color(0xFFFFB4AB)
                                    } else {
                                        Color(0xFFFFD180)
                                    }
                                )
                        )
                    }
                    if (totalIncome > 0L) {
                        val pct = (totalExpense * 100.0 / totalIncome.toDouble())
                        Text(
                            text = stringResource(
                                R.string.summary_spent_ratio,
                                FormatUtils.formatPercent(pct)
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.86f)
                        )
                    }
                }
            }

            // 2 thẻ nhỏ Thu nhập / Chi tiêu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryMiniMetric(
                    label = stringResource(R.string.summary_income),
                    amountText = FormatUtils.formatVnd(totalIncome),
                    icon = Icons.Rounded.ArrowDownward,
                    accentColor = Color(0xFF8EF0C4),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("text_total_income")
                )
                SummaryMiniMetric(
                    label = stringResource(R.string.summary_expense),
                    amountText = FormatUtils.formatVnd(totalExpense),
                    icon = Icons.Rounded.ArrowUpward,
                    accentColor = Color(0xFFFFB4A8),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("text_total_expense")
                )
            }
        }
    }
}

@Composable
private fun SummaryMiniMetric(
    label: String,
    amountText: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.14f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TransactionSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChanged,
        placeholder = {
            Text(
                text = stringResource(R.string.search_placeholder),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChanged("") },
                    modifier = Modifier.testTag("btn_clear_search")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_clear_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            unfocusedBorderColor = SoChiTieuTheme.financeColors.cardBorder,
            focusedBorderColor = MaterialTheme.colorScheme.primary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("input_search")
    )
}

@Composable
private fun DayTransactionGroupCard(
    group: DayTransactionGroup,
    onEditTransaction: (Transaction) -> Unit,
    onDeleteTransaction: (Transaction) -> Unit
) {
    val financeColors = SoChiTieuTheme.financeColors

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Header ngày + tổng thu/chi trong ngày
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = group.displayTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (group.totalIncome > 0L) {
                    Text(
                        text = "+${FormatUtils.formatCompactVnd(group.totalIncome)} ₫",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = financeColors.income
                    )
                }
                if (group.totalExpense > 0L) {
                    Text(
                        text = "-${FormatUtils.formatCompactVnd(group.totalExpense)} ₫",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = financeColors.expense
                    )
                }
            }
        }

        // Khối danh sách giao dịch trong ngày
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, financeColors.cardBorder)
        ) {
            Column {
                group.transactions.forEachIndexed { index, tx ->
                    TransactionRow(
                        transaction = tx,
                        onClick = { onEditTransaction(tx) },
                        onDeleteClick = { onDeleteTransaction(tx) }
                    )
                    if (index < group.transactions.lastIndex) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 70.dp, end = 14.dp),
                            color = financeColors.cardBorder.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
    }
}
