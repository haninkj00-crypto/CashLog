package com.example.cashlog.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cashlog.CashLogViewModel
import com.example.cashlog.model.CashWallet
import com.example.cashlog.model.Denomination
import com.example.cashlog.model.TransactionType
import com.example.cashlog.ui.components.KeypadDenominationGrid
import com.example.cashlog.util.formatEuroCents

@Composable
fun AdjustmentScreen(
    viewModel: CashLogViewModel,
    onAdjustmentComplete: (CashWallet) -> Unit,
    initialWallet: CashWallet = CashWallet.BILLS
) {
    var selectedWallet by remember { mutableStateOf(initialWallet) }
    var countsByWallet by remember {
        mutableStateOf(
            CashWallet.values().associateWith { wallet ->
                Denomination.forWallet(wallet).associateWith { 0 }
            }
        )
    }
    val counts = countsByWallet[selectedWallet] ?: emptyMap()
    val transactions by viewModel.allTransactions.collectAsState()
    val isAdjustment = transactions.any { transaction ->
        transaction.type == TransactionType.INITIAL &&
            transaction.counts.keys.any { it.wallet == selectedWallet }
    }
    val defaultPresets by viewModel.defaultAdjustmentPresets.collectAsState(
        initial = CashWallet.values().associateWith { emptyMap() }
    )
    val defaultPreset = defaultPresets[selectedWallet] ?: emptyMap()
    val walletState by viewModel.walletState.collectAsState()
    
    // Calculate Diffs: Input Value - Current Local Count
    val diffs = remember(counts, walletState, selectedWallet) {
        Denomination.forWallet(selectedWallet).associateWith { denom ->
            (counts[denom] ?: 0) - (walletState[denom] ?: 0)
        }
    }

    var targetTotal = 0L
    var deltaTotal = 0L
    for (denom in Denomination.forWallet(selectedWallet)) {
        targetTotal += denom.faceValueCents.toLong() * (counts[denom] ?: 0)
        deltaTotal += denom.faceValueCents.toLong() * (diffs[denom] ?: 0)
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAdjustment) "${selectedWallet.label} Reconcile" else "${selectedWallet.label} Setup",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            
            if (defaultPreset.values.any { it != 0 }) {
                TextButton(onClick = {
                    countsByWallet = countsByWallet.toMutableMap().apply {
                        this[selectedWallet] = defaultPreset
                    }
                }) {
                    Text("Load Preset")
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CashWallet.values().forEach { wallet ->
                FilterChip(
                    selected = selectedWallet == wallet,
                    onClick = { selectedWallet = wallet },
                    label = { Text(wallet.label) }
                )
            }
        }
        
        Text(
            text = if (isAdjustment) 
                "Enter target cash amounts. Diffs (+/-) show changes needed." 
                else "Enter your starting on-hand cash.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        KeypadDenominationGrid(
            counts = counts,
            onCountChange = { denom, count ->
                countsByWallet = countsByWallet.toMutableMap().apply {
                    this[selectedWallet] = counts.toMutableMap().apply { this[denom] = count }
                }
            },
            wallet = selectedWallet,
            modifier = Modifier.weight(1f),
            diffs = if (isAdjustment) diffs else null
        )

        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Target Total: ${formatEuroCents(targetTotal)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (isAdjustment) {
                    Text(
                        text = "Net Change (Delta): ${if (deltaTotal >= 0) "+" else ""}${formatEuroCents(deltaTotal)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (deltaTotal >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Button(
            onClick = {
                // CRITICAL FIX: Pass 'diffs' (Delta) for saving, not absolute target 'counts'
                viewModel.setPendingCounts(if (isAdjustment) diffs else counts, selectedWallet)
                viewModel.saveTransaction(
                    type = if (isAdjustment) TransactionType.ADJUSTMENT else TransactionType.INITIAL,
                    wallet = selectedWallet,
                    onSaved = { onAdjustmentComplete(selectedWallet) }
                )
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isAdjustment || targetTotal > 0 || deltaTotal != 0L
        ) {
            Text(if (isAdjustment) "Save Reconciliation" else "Finish Setup")
        }
    }
}
