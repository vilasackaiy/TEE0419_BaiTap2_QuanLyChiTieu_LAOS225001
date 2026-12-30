package com.laos225001.sochitieu.data

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Tiện ích định dạng tiền tệ VNĐ và ngày tháng tương thích hoàn toàn minSdk 24
 * (chỉ sử dụng java.util.Calendar, java.text.SimpleDateFormat và java.text.DecimalFormat).
 */
object FormatUtils {
    private val viLocale: Locale = Locale.forLanguageTag("vi-VN")

    private fun vndFormatter(): DecimalFormat {
        val symbols = DecimalFormatSymbols(viLocale).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        return DecimalFormat("#,##0", symbols)
    }

    private fun percentFormatter(): DecimalFormat {
        val symbols = DecimalFormatSymbols(viLocale).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        return DecimalFormat("0.#", symbols)
    }

    /**
     * Định dạng tiền tệ VNĐ, ví dụ: 150.000 ₫
     */
    fun formatVnd(amount: Long): String {
        return "${vndFormatter().format(amount)} ₫"
    }

    /**
     * Định dạng tiền tệ kèm dấu + / - theo loại giao dịch.
     */
    fun formatSignedVnd(amount: Long, type: TransactionType): String {
        val sign = if (type == TransactionType.INCOME) "+" else "-"
        return "$sign${formatVnd(amount)}"
    }

    /**
     * Định dạng số dư có thể âm hoặc dương.
     */
    fun formatBalanceVnd(balance: Long): String {
        return if (balance < 0) {
            "-${formatVnd(kotlin.math.abs(balance))}"
        } else {
            formatVnd(balance)
        }
    }

    /**
     * Định dạng ngắn gọn dùng trong phần header từng ngày.
     */
    fun formatCompactVnd(amount: Long): String {
        return vndFormatter().format(amount)
    }

    /**
     * Định dạng phần trăm chuẩn tiếng Việt, ví dụ: 45,2% hoặc 20%.
     */
    fun formatPercent(percent: Double): String {
        return "${percentFormatter().format(percent)}%"
    }

    /**
     * Định dạng nhãn tháng dạng "Tháng MM/yyyy".
     */
    fun formatMonthTitle(year: Int, monthZeroBased: Int): String {
        val monthNumber = monthZeroBased + 1
        return String.format(viLocale, "Tháng %02d/%d", monthNumber, year)
    }

    /**
     * Định dạng ngày ngắn gọn dd/MM/yyyy.
     */
    fun formatDateShort(dateMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", viLocale)
        return sdf.format(Date(dateMillis))
    }

    /**
     * Định dạng giờ phút HH:mm.
     */
    fun formatTime(dateMillis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", viLocale)
        return sdf.format(Date(dateMillis))
    }

    /**
     * Tạo khóa nhóm theo ngày yyyyMMdd để gom nhóm chính xác theo múi giờ máy.
     */
    fun dayKey(dateMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d%02d%02d", year, month, day)
    }

    /**
     * Lấy mốc 00:00:00.000 của ngày tương ứng.
     */
    fun startOfDayMillis(dateMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = dateMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    /**
     * Định dạng tiêu đề nhóm ngày thân thiện:
     * "Hôm nay, 30/12/2026", "Hôm qua, 29/12/2026" hoặc "Thứ Tư, 28/12/2026".
     */
    fun formatDayHeader(dateMillis: Long): String {
        val targetCal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        val todayCal = Calendar.getInstance()
        val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        val shortDate = formatDateShort(dateMillis)

        return when {
            isSameDay(targetCal, todayCal) -> "Hôm nay, $shortDate"
            isSameDay(targetCal, yesterdayCal) -> "Hôm qua, $shortDate"
            else -> "${vietnameseWeekday(targetCal.get(Calendar.DAY_OF_WEEK))}, $shortDate"
        }
    }

    private fun isSameDay(a: Calendar, b: Calendar): Boolean {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)
    }

    private fun vietnameseWeekday(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.MONDAY -> "Thứ Hai"
        Calendar.TUESDAY -> "Thứ Ba"
        Calendar.WEDNESDAY -> "Thứ Tư"
        Calendar.THURSDAY -> "Thứ Năm"
        Calendar.FRIDAY -> "Thứ Sáu"
        Calendar.SATURDAY -> "Thứ Bảy"
        Calendar.SUNDAY -> "Chủ Nhật"
        else -> ""
    }

    /**
     * Lấy cặp (year, monthZeroBased) từ timestamp cục bộ.
     */
    fun yearMonthOf(dateMillis: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = dateMillis }
        return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    /**
     * Chuyển đổi ngày cục bộ sang mốc 00:00 UTC để truyền vào Material 3 DatePicker.
     */
    fun localMillisToUtcDatePickerMillis(localMillis: Long): Long {
        val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                0,
                0,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }
        return utcCal.timeInMillis
    }

    /**
     * Chuyển đổi giá trị ngày 00:00 UTC từ Material 3 DatePicker về timestamp cục bộ,
     * đồng thời giữ lại giờ/phút từ thời điểm gốc để thứ tự giao dịch trong ngày luôn tự nhiên.
     */
    fun utcDatePickerMillisToLocalMillis(utcMillis: Long, timeSourceMillis: Long): Long {
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        val timeCal = Calendar.getInstance().apply { timeInMillis = timeSourceMillis }
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
            set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
            set(Calendar.SECOND, timeCal.get(Calendar.SECOND))
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /**
     * Lọc chỉ giữ chữ số khi người dùng nhập tiền, tránh crash NumberFormatException.
     */
    fun parseAmountDigits(rawInput: String): Long {
        val digits = rawInput.filter { it.isDigit() }
        if (digits.isEmpty()) return 0L
        return digits.take(12).toLongOrNull() ?: 0L
    }
}
