package com.example.cashlog.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DenominationTest {

    @Test
    fun euroFaceValuesAreStoredAsCents() {
        assertEquals(50000, Denomination.BILL_500_EUR.faceValueCents)
        assertEquals(20000, Denomination.BILL_200_EUR.faceValueCents)
        assertEquals(10000, Denomination.BILL_100_EUR.faceValueCents)
        assertEquals(5000, Denomination.BILL_50_EUR.faceValueCents)
        assertEquals(2000, Denomination.BILL_20_EUR.faceValueCents)
        assertEquals(1000, Denomination.BILL_10_EUR.faceValueCents)
        assertEquals(500, Denomination.BILL_5_EUR.faceValueCents)
        assertEquals(200, Denomination.COIN_2_EUR.faceValueCents)
        assertEquals(100, Denomination.COIN_1_EUR.faceValueCents)
        assertEquals(50, Denomination.COIN_50_CENT.faceValueCents)
        assertEquals(20, Denomination.COIN_20_CENT.faceValueCents)
        assertEquals(10, Denomination.COIN_10_CENT.faceValueCents)
        assertEquals(5, Denomination.COIN_5_CENT.faceValueCents)
        assertEquals(2, Denomination.COIN_2_CENT.faceValueCents)
        assertEquals(1, Denomination.COIN_1_CENT.faceValueCents)
    }

    @Test
    fun billAndCoinWalletsHaveIndependentDenominations() {
        assertEquals(7, Denomination.forWallet(CashWallet.BILLS).size)
        assertEquals(8, Denomination.forWallet(CashWallet.COINS).size)
        assertEquals(
            emptySet<Denomination>(),
            Denomination.forWallet(CashWallet.BILLS).intersect(
                Denomination.forWallet(CashWallet.COINS).toSet()
            )
        )
    }

    @Test
    fun coinDenominationsIncludeOneCentIncrements() {
        assertEquals(
            listOf(200, 100, 50, 20, 10, 5, 2, 1),
            Denomination.forWallet(CashWallet.COINS).map { it.faceValueCents }
        )
    }
}
