package com.example.cashlog.model

enum class CashWallet(val label: String) {
    BILLS("BillLog"),
    COINS("CoinLog")
}

enum class Denomination(
    val faceValueCents: Int,
    val label: String,
    val wallet: CashWallet
) {
    BILL_500_EUR(50000, "€500", CashWallet.BILLS),
    BILL_200_EUR(20000, "€200", CashWallet.BILLS),
    BILL_100_EUR(10000, "€100", CashWallet.BILLS),
    BILL_50_EUR(5000, "€50", CashWallet.BILLS),
    BILL_20_EUR(2000, "€20", CashWallet.BILLS),
    BILL_10_EUR(1000, "€10", CashWallet.BILLS),
    BILL_5_EUR(500, "€5", CashWallet.BILLS),
    COIN_2_EUR(200, "€2", CashWallet.COINS),
    COIN_1_EUR(100, "€1", CashWallet.COINS),
    COIN_50_CENT(50, "50¢", CashWallet.COINS),
    COIN_20_CENT(20, "20¢", CashWallet.COINS),
    COIN_10_CENT(10, "10¢", CashWallet.COINS),
    COIN_5_CENT(5, "5¢", CashWallet.COINS),
    COIN_2_CENT(2, "2¢", CashWallet.COINS),
    COIN_1_CENT(1, "1¢", CashWallet.COINS);

    companion object {
        fun forWallet(wallet: CashWallet): List<Denomination> =
            values().filter { it.wallet == wallet }
    }
}
