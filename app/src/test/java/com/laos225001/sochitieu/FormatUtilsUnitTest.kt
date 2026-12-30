package com.laos225001.sochitieu

import com.laos225001.sochitieu.data.FormatUtils
import com.laos225001.sochitieu.data.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Test

class FormatUtilsUnitTest {

    @Test
    fun formatVnd_formatsVietnameseGrouping() {
        assertEquals("150.000 ₫", FormatUtils.formatVnd(150_000L))
        assertEquals("3.500.000 ₫", FormatUtils.formatVnd(3_500_000L))
        assertEquals("0 ₫", FormatUtils.formatVnd(0L))
    }

    @Test
    fun formatSignedVnd_appliesCorrectPrefix() {
        assertEquals("+1.200.000 ₫", FormatUtils.formatSignedVnd(1_200_000L, TransactionType.INCOME))
        assertEquals("-45.000 ₫", FormatUtils.formatSignedVnd(45_000L, TransactionType.EXPENSE))
    }

    @Test
    fun formatBalanceVnd_handlesNegativeBalance() {
        assertEquals("-120.000 ₫", FormatUtils.formatBalanceVnd(-120_000L))
        assertEquals("250.000 ₫", FormatUtils.formatBalanceVnd(250_000L))
    }

    @Test
    fun parseAmountDigits_stripsNonDigits() {
        assertEquals(45000L, FormatUtils.parseAmountDigits("45.000 ₫"))
        assertEquals(0L, FormatUtils.parseAmountDigits(""))
    }

    @Test
    fun formatMonthTitle_padsSingleDigitMonth() {
        assertEquals("Tháng 05/2026", FormatUtils.formatMonthTitle(2026, 4))
        assertEquals("Tháng 12/2026", FormatUtils.formatMonthTitle(2026, 11))
    }
}
