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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.laos225001.sochitieu.R
import com.laos225001.sochitieu.data.CategoryStat
import com.laos225001.sochitieu.data.FormatUtils
import com.laos225001.sochitieu.data.TransactionType
import com.laos225001.sochitieu.ui.components.EmptyStateView
import com.laos225001.sochitieu.ui.components.MonthSelectorBar
import com.laos225001.sochitieu.ui.theme.CategoryStyle
import com.laos225001.sochitieu.ui.theme.SoChiTieuTheme
import com.laos225001.sochitieu.viewmodel.MainUiState

/**
 * Màn hình Thống kê chi tiêu theo tháng với biểu đồ thanh ngang tự vẽ bằng Jetpack Compose.
 */
@Composable
fun StatisticsScreen(
    uiState: MainUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToCurrentMonth: () -> Unit,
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
                .testTag("statistics_list"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "stats_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.stats_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.stats_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item(key = "stats_month_selector") {
                MonthSelectorBar(
                    monthTitle = uiState.monthTitle,
                    isCurrentMonth = uiState.isCurrentMonth,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onJumpToCurrentMonth = onJumpToCurrentMonth
                )
            }

            // So sánh nhanh Thu - Chi trong tháng
            if (uiState.totalIncome > 0L || uiState.totalExpense > 0L) {
                item(key = "stats_income_expense_compare") {
                    IncomeExpenseComparisonCard(
                        totalIncome = uiState.totalIncome,
                        totalExpense = uiState.totalExpense
                    )
                }
            }

            if (uiState.expenseCategoryStats.isEmpty()) {
                item(key = "stats_empty") {
                    EmptyStateView(
                        icon = Icons.Rounded.BarChart,
                        title = stringResource(R.string.empty_stats_title),
                        description = stringResource(R.string.empty_stats_desc)
                    )
                }
            } else {
                // Thẻ tổng chi tiêu & chỉ số nổi bật
                item(key = "stats_expense_summary") {
                    ExpenseSummaryHighlightCard(
                        totalExpense = uiState.totalExpense,
                        expenseCount = uiState.expenseCount,
                        averageExpense = uiState.averageExpense,
                        topCategory = uiState.topExpenseCategory
                    )
                }

                // Biểu đồ thanh ngang theo hạng mục
                item(key = "stats_bar_chart") {
                    CategoryHorizontalBarChartCard(
                        stats = uiState.expenseCategoryStats
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseSummaryHighlightCard(
    totalExpense: Long,
    expenseCount: Int,
    averageExpense: Long,
    topCategory: CategoryStat?
) {
    val financeColors = SoChiTieuTheme.financeColors

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_summary_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, financeColors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.stats_total_expense),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FormatUtils.formatVnd(totalExpense),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = financeColors.expense
                    )
                }

                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = financeColors.expenseContainer
                ) {
                    Text(
                        text = stringResource(R.string.stats_transaction_count, expenseCount),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = financeColors.expense,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }

            HorizontalDivider(color = financeColors.cardBorder.copy(alpha = 0.7f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.stats_average_per_tx),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = FormatUtils.formatVnd(averageExpense),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (topCategory != null) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TrendingUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.stats_top_category),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "${topCategory.category} (${FormatUtils.formatPercent(topCategory.percent)})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IncomeExpenseComparisonCard(
    totalIncome: Long,
    totalExpense: Long
) {
    val financeColors = SoChiTieuTheme.financeColors
    val maxValue = maxOf(totalIncome, totalExpense, 1L).toFloat()
    val incomeRatio by animateFloatAsState(
        targetValue = (totalIncome.toFloat() / maxValue).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "compare_income_ratio"
    )
    val expenseRatio by animateFloatAsState(
        targetValue = (totalExpense.toFloat() / maxValue).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "compare_expense_ratio"
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, financeColors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.stats_income_vs_expense),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            ComparisonBarRow(
                label = stringResource(R.string.type_income),
                amountText = FormatUtils.formatVnd(totalIncome),
                ratio = incomeRatio,
                barColor = financeColors.income,
                trackColor = financeColors.incomeContainer
            )
            ComparisonBarRow(
                label = stringResource(R.string.type_expense),
                amountText = FormatUtils.formatVnd(totalExpense),
                ratio = expenseRatio,
                barColor = financeColors.expense,
                trackColor = financeColors.expenseContainer
            )
        }
    }
}

@Composable
private fun ComparisonBarRow(
    label: String,
    amountText: String,
    ratio: Float,
    barColor: androidx.compose.ui.graphics.Color,
    trackColor: androidx.compose.ui.graphics.Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = amountText,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = barColor
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(trackColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceAtLeast(if (ratio > 0f) 0.03f else 0f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(barColor)
            )
        }
    }
}

@Composable
private fun CategoryHorizontalBarChartCard(
    stats: List<CategoryStat>
) {
    val financeColors = SoChiTieuTheme.financeColors

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_bar_chart_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, financeColors.cardBorder)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.stats_chart_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            stats.forEachIndexed { index, stat ->
                CategoryBarChartItem(stat = stat)
                if (index < stats.lastIndex) {
                    HorizontalDivider(color = financeColors.cardBorder.copy(alpha = 0.5f))
                }
            }
        }
    }
}

@Composable
private fun CategoryBarChartItem(stat: CategoryStat) {
    val visual = CategoryStyle.forCategory(stat.category, TransactionType.EXPENSE)
    val animatedRatio by animateFloatAsState(
        targetValue = stat.ratioToTotal,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "bar_chart_${stat.category}"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stat_item_${stat.category}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(visual.softBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = visual.icon,
                    contentDescription = stat.category,
                    tint = visual.color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = stat.category,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.stats_transaction_count, stat.count),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = FormatUtils.formatVnd(stat.amount),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = visual.softBackground
                ) {
                    Text(
                        text = FormatUtils.formatPercent(stat.percent),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = visual.color,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // Thanh tiến trình ngang tùy biến (tỷ lệ so với tổng chi tiêu tháng)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(visual.softBackground)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio.coerceAtLeast(if (stat.amount > 0L) 0.03f else 0f))
                    .height(11.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(visual.color)
            )
        }
    }
}
