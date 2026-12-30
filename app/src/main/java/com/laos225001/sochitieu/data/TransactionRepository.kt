package com.laos225001.sochitieu.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

/**
 * Kho lưu trữ giao dịch cục bộ 100% offline sử dụng SharedPreferences + org.json.
 * Không sử dụng Room, Gson, Moshi hay bất kỳ thư viện bên thứ ba nào.
 */
class TransactionRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Tải toàn bộ giao dịch. Ở lần mở ứng dụng đầu tiên (is_initialized = false),
     * tự động tạo 8 giao dịch mẫu thực tế cho sinh viên trong tháng hiện tại.
     */
    fun loadTransactions(): List<Transaction> {
        val isInitialized = prefs.getBoolean(KEY_IS_INITIALIZED, false)
        if (!isInitialized) {
            val seed = createStudentSeedTransactions()
            saveTransactions(seed)
            prefs.edit().putBoolean(KEY_IS_INITIALIZED, true).apply()
            return seed.sortedByDescending { it.dateMillis }
        }
        return readFromPrefs().sortedByDescending { it.dateMillis }
    }

    fun addTransaction(transaction: Transaction): List<Transaction> {
        val updated = readFromPrefs().toMutableList().apply {
            add(transaction)
        }.sortedByDescending { it.dateMillis }
        saveTransactions(updated)
        return updated
    }

    fun updateTransaction(transaction: Transaction): List<Transaction> {
        val updated = readFromPrefs().map { existing ->
            if (existing.id == transaction.id) transaction else existing
        }.sortedByDescending { it.dateMillis }
        saveTransactions(updated)
        return updated
    }

    fun deleteTransaction(transactionId: String): List<Transaction> {
        val updated = readFromPrefs()
            .filterNot { it.id == transactionId }
            .sortedByDescending { it.dateMillis }
        saveTransactions(updated)
        return updated
    }

    private fun readFromPrefs(): List<Transaction> {
        val jsonString = prefs.getString(KEY_TRANSACTIONS_JSON, null) ?: return emptyList()
        if (jsonString.isBlank()) return emptyList()

        return try {
            val jsonArray = JSONArray(jsonString)
            val result = mutableListOf<Transaction>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.optJSONObject(i) ?: continue
                val typeStr = obj.optString(FIELD_TYPE, TransactionType.EXPENSE.name)
                val type = runCatching { TransactionType.valueOf(typeStr) }
                    .getOrDefault(TransactionType.EXPENSE)
                val amount = obj.optLong(FIELD_AMOUNT, 0L)
                if (amount <= 0L) continue

                result.add(
                    Transaction(
                        id = obj.optString(FIELD_ID).ifBlank { UUID.randomUUID().toString() },
                        type = type,
                        amount = amount,
                        category = obj.optString(FIELD_CATEGORY, Categories.defaultFor(type)),
                        note = obj.optString(FIELD_NOTE, ""),
                        dateMillis = obj.optLong(FIELD_DATE_MILLIS, System.currentTimeMillis())
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveTransactions(transactions: List<Transaction>) {
        val jsonArray = JSONArray()
        transactions.forEach { tx ->
            val obj = JSONObject().apply {
                put(FIELD_ID, tx.id)
                put(FIELD_TYPE, tx.type.name)
                put(FIELD_AMOUNT, tx.amount)
                put(FIELD_CATEGORY, tx.category)
                put(FIELD_NOTE, tx.note)
                put(FIELD_DATE_MILLIS, tx.dateMillis)
            }
            jsonArray.put(obj)
        }
        prefs.edit()
            .putString(KEY_TRANSACTIONS_JSON, jsonArray.toString())
            .putBoolean(KEY_IS_INITIALIZED, true)
            .apply()
    }

    /**
     * Khởi tạo 8 giao dịch mẫu thực tế của sinh viên trong tháng hiện tại.
     * Tất cả ngày đều được kẹp trong khoảng [1, hôm nay] để luôn hiển thị đúng tháng hiện tại.
     */
    private fun createStudentSeedTransactions(): List<Transaction> {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH)
        val today = now.get(Calendar.DAY_OF_MONTH)

        fun millisInCurrentMonth(daysAgo: Int, hour: Int, minute: Int): Long {
            val targetDay = (today - daysAgo).coerceAtLeast(1)
            return Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, targetDay)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        fun firstDaysOfMonth(dayOfMonth: Int, hour: Int, minute: Int): Long {
            val targetDay = dayOfMonth.coerceIn(1, today)
            return Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month)
                set(Calendar.DAY_OF_MONTH, targetDay)
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        return listOf(
            Transaction(
                type = TransactionType.EXPENSE,
                amount = 45_000L,
                category = "Ăn uống",
                note = "Cơm sườn trưa căng tin trường",
                dateMillis = millisInCurrentMonth(daysAgo = 0, hour = 12, minute = 15)
            ),
            Transaction(
                type = TransactionType.EXPENSE,
                amount = 70_000L,
                category = "Đi lại",
                note = "Đổ xăng xe máy đi học",
                dateMillis = millisInCurrentMonth(daysAgo = 1, hour = 17, minute = 30)
            ),
            Transaction(
                type = TransactionType.INCOME,
                amount = 1_200_000L,
                category = "Làm thêm",
                note = "Lương gia sư Toán cuối tuần",
                dateMillis = millisInCurrentMonth(daysAgo = 2, hour = 19, minute = 0)
            ),
            Transaction(
                type = TransactionType.EXPENSE,
                amount = 185_000L,
                category = "Học tập",
                note = "Photocopy giáo trình và vở ghi chép",
                dateMillis = millisInCurrentMonth(daysAgo = 3, hour = 15, minute = 20)
            ),
            Transaction(
                type = TransactionType.EXPENSE,
                amount = 95_000L,
                category = "Giải trí",
                note = "Xem phim cuối tuần cùng bạn cùng phòng",
                dateMillis = millisInCurrentMonth(daysAgo = 4, hour = 20, minute = 10)
            ),
            Transaction(
                type = TransactionType.EXPENSE,
                amount = 240_000L,
                category = "Mua sắm",
                note = "Mua nhu yếu phẩm ở siêu thị",
                dateMillis = millisInCurrentMonth(daysAgo = 5, hour = 18, minute = 5)
            ),
            Transaction(
                type = TransactionType.EXPENSE,
                amount = 1_800_000L,
                category = "Tiền trọ",
                note = "Tiền phòng trọ tháng này (đã gồm điện nước)",
                dateMillis = firstDaysOfMonth(dayOfMonth = 2, hour = 9, minute = 30)
            ),
            Transaction(
                type = TransactionType.INCOME,
                amount = 3_500_000L,
                category = "Trợ cấp gia đình",
                note = "Bố mẹ gửi tiền sinh hoạt phí",
                dateMillis = firstDaysOfMonth(dayOfMonth = 1, hour = 8, minute = 15)
            )
        ).sortedByDescending { it.dateMillis }
    }

    companion object {
        private const val PREFS_NAME = "so_chi_tieu_prefs"
        private const val KEY_TRANSACTIONS_JSON = "transactions_json"
        private const val KEY_IS_INITIALIZED = "is_initialized"

        private const val FIELD_ID = "id"
        private const val FIELD_TYPE = "type"
        private const val FIELD_AMOUNT = "amount"
        private const val FIELD_CATEGORY = "category"
        private const val FIELD_NOTE = "note"
        private const val FIELD_DATE_MILLIS = "dateMillis"
    }
}
