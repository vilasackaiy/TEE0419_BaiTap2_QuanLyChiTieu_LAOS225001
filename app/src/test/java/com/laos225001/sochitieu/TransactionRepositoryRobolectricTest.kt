package com.laos225001.sochitieu

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.laos225001.sochitieu.data.Transaction
import com.laos225001.sochitieu.data.TransactionRepository
import com.laos225001.sochitieu.data.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class TransactionRepositoryRobolectricTest {

    @Test
    fun appName_matchesVietnameseBranding() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("Sổ Chi Tiêu", context.getString(R.string.app_name))
    }

    @Test
    fun loadTransactions_seedsOnceAndDoesNotReseedAfterDeleteAll() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = TransactionRepository(context)

        val initial = repo.loadTransactions()
        assertEquals(8, initial.size)

        // Xóa toàn bộ giao dịch
        initial.forEach { repo.deleteTransaction(it.id) }
        assertTrue(repo.loadTransactions().isEmpty())

        // Thêm và cập nhật giao dịch mới
        val created = Transaction(
            type = TransactionType.EXPENSE,
            amount = 55_000L,
            category = "Ăn uống",
            note = "Bún chả",
            dateMillis = System.currentTimeMillis()
        )
        repo.addTransaction(created)
        val afterAdd = repo.loadTransactions()
        assertEquals(1, afterAdd.size)
        assertEquals(55_000L, afterAdd.first().amount)
    }
}
