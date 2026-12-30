package com.laos225001.sochitieu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.laos225001.sochitieu.R
import com.laos225001.sochitieu.data.FormatUtils
import com.laos225001.sochitieu.data.Transaction
import com.laos225001.sochitieu.data.TransactionType
import com.laos225001.sochitieu.ui.theme.CategoryStyle
import com.laos225001.sochitieu.ui.theme.SoChiTieuTheme

/**
 * Một dòng hiển thị giao dịch trong danh sách nhóm theo ngày.
 * Chạm vào dòng để mở form sửa; chạm biểu tượng thùng rác để xóa nhanh (có xác nhận).
 */
@Composable
fun TransactionRow(
    transaction: Transaction,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val visual = CategoryStyle.forCategory(transaction.category, transaction.type)
    val financeColors = SoChiTieuTheme.financeColors
    val amountColor = if (transaction.type == TransactionType.INCOME) {
        financeColors.income
    } else {
        financeColors.expense
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
            .testTag("transaction_row_${transaction.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Biểu tượng hạng mục tròn
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(visual.softBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = visual.icon,
                contentDescription = transaction.category,
                tint = visual.color,
                modifier = Modifier.size(22.dp)
            )
        }

        // Tên hạng mục + ghi chú + giờ
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = transaction.category,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitleText = if (transaction.note.isNotBlank()) {
                "${transaction.note} · ${FormatUtils.formatTime(transaction.dateMillis)}"
            } else {
                FormatUtils.formatTime(transaction.dateMillis)
            }
            Text(
                text = subtitleText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Số tiền + nút xóa nhanh (giữ vùng chạm >= 48.dp)
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = FormatUtils.formatSignedVnd(transaction.amount, transaction.type),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                maxLines = 1
            )
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier.testTag("btn_delete_tx_${transaction.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
