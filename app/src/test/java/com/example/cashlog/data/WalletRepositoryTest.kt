package com.example.cashlog.data

import com.example.cashlog.model.CashTransaction
import com.example.cashlog.model.CashWallet
import com.example.cashlog.model.Denomination
import com.example.cashlog.model.TransactionType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class WalletRepositoryTest {

    private fun createTx(
        type: TransactionType,
        counts: Map<Denomination, Int>,
        timestamp: Long
    ): CashTransaction {
        var total = 0L
        for (entry in counts.entries) {
            total += entry.key.faceValueCents.toLong() * entry.value
        }
        return CashTransaction(
            id = UUID.randomUUID().toString(),
            timestamp = timestamp,
            type = type,
            counts = counts,
            total = total
        )
    }

    @Test
    fun testWalletReplayLogic() {
        val repo = WalletRepository(FakeTransactionDao())

        val transactions = listOf(
            createTx(TransactionType.INITIAL, mapOf(Denomination.BILL_50_EUR to 2), 1000),
            createTx(TransactionType.INCOME, mapOf(Denomination.BILL_20_EUR to 1), 2000),
            createTx(TransactionType.EXPENSE, mapOf(Denomination.BILL_5_EUR to 1), 3000),
            createTx(TransactionType.ADJUSTMENT, mapOf(Denomination.BILL_50_EUR to -1), 4000)
        )

        val finalState = repo.calculateWalletState(transactions)

        assertEquals(1, finalState[Denomination.BILL_50_EUR] ?: 0)
        assertEquals(1, finalState[Denomination.BILL_20_EUR] ?: 0)
        assertEquals(-1, finalState[Denomination.BILL_5_EUR] ?: 0)
    }

    @Test
    fun testMixedIncomeExpense() {
        val repo = WalletRepository(FakeTransactionDao())

        val transactions = listOf(
            createTx(TransactionType.INITIAL, mapOf(Denomination.COIN_50_CENT to 10), 1000),
            createTx(TransactionType.EXPENSE, mapOf(Denomination.COIN_50_CENT to 3), 2000),
            createTx(TransactionType.INCOME, mapOf(Denomination.COIN_50_CENT to 5), 3000)
        )

        val finalState = repo.calculateWalletState(transactions)
        assertEquals(12, finalState[Denomination.COIN_50_CENT] ?: 0)
    }

    @Test
    fun billAndCoinInventoryRemainIndependent() {
        val repo = WalletRepository(FakeTransactionDao())
        val transactions = listOf(
            createTx(TransactionType.INITIAL, mapOf(Denomination.BILL_10_EUR to 1), 1000),
            createTx(TransactionType.INITIAL, mapOf(Denomination.COIN_1_EUR to 2), 2000),
            createTx(TransactionType.EXPENSE, mapOf(Denomination.BILL_10_EUR to 1), 3000)
        )

        val finalState = repo.calculateWalletState(transactions)
        assertEquals(0, finalState[Denomination.BILL_10_EUR] ?: 0)
        assertEquals(2, finalState[Denomination.COIN_1_EUR] ?: 0)
    }

    class FakeTransactionDao : TransactionDao {
        override fun getAllTransactions(): Flow<List<CashTransaction>> = flowOf(emptyList())
        override suspend fun getAllTransactionsSnapshot(): List<CashTransaction> = emptyList()
        override suspend fun getTransactionById(id: String) = throw UnsupportedOperationException()
        override suspend fun insertTransaction(transaction: CashTransaction) {}
        override suspend fun updateTransaction(transaction: CashTransaction) {}
        override suspend fun deleteTransaction(transaction: CashTransaction) {}
        override suspend fun deleteTransactionById(id: String) {}
        override suspend fun hasInitialTransaction() = false
        override suspend fun getLatestResetTimestamp(): Long? = null
    }
}
