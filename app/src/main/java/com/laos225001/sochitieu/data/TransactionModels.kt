package com.laos225001.sochitieu.data

import java.util.UUID

/**
 * Loại giao dịch: Thu nhập hoặc Chi tiêu.
 */
enum class TransactionType(val label: String) {
    EXPENSE("Chi tiêu"),
    INCOME("Thu nhập")
}

/**
 * Mô hình dữ liệu một giao dịch tài chính cá nhân.
 */
data class Transaction(
    val id: String = UUID.randomUUID().toString(),
    val type: TransactionType,
    val amount: Long,
    val category: String,
    val note: String,
    val dateMillis: Long
)

/**
 * Danh sách hạng mục gợi ý mặc định phù hợp với đời sống sinh viên.
 */
object Categories {
    val EXPENSE_CATEGORIES = listOf(
        "Ăn uống",
        "Tiền trọ",
        "Đi lại",
        "Học tập",
        "Giải trí",
        "Mua sắm",
        "Khác"
    )

    val INCOME_CATEGORIES = listOf(
        "Trợ cấp gia đình",
        "Làm thêm",
        "Học bổng",
        "Khác"
    )

    fun listFor(type: TransactionType): List<String> = when (type) {
        TransactionType.EXPENSE -> EXPENSE_CATEGORIES
        TransactionType.INCOME -> INCOME_CATEGORIES
    }

    fun defaultFor(type: TransactionType): String = listFor(type).first()
}

/**
 * Nhóm các giao dịch cùng ngày để hiển thị theo từng cụm rõ ràng trên màn hình Tổng quan.
 */
data class DayTransactionGroup(
    val dayKey: String,
    val dayStartMillis: Long,
    val displayTitle: String,
    val totalIncome: Long,
    val totalExpense: Long,
    val transactions: List<Transaction>
)

/**
 * Dữ liệu thống kê chi tiêu cho từng hạng mục trong tháng.
 */
data class CategoryStat(
    val category: String,
    val amount: Long,
    val count: Int,
    val percent: Double,
    val ratioToTotal: Float,
    val ratioToMax: Float
)
