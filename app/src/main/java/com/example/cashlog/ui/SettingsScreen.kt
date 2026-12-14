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
import com.example.cashlog.ui.components.KeypadDenominationGrid
import com.example.cashlog.util.formatEuroCents

@Composable
fun SettingsScreen(
    viewModel: CashLogViewModel
) {
    val defaultPresets by viewModel.defaultAdjustmentPresets.collectAsState(
        initial = CashWallet.values().associateWith { emptyMap() }
    )
    var selectedWallet by remember { mutableStateOf(CashWallet.BILLS) }
    var editedPresets by remember(defaultPresets) { mutableStateOf(defaultPresets) }
    val editedPreset = editedPresets[selectedWallet] ?: emptyMap()
    val total = editedPreset.entries.sumOf { it.key.faceValueCents.toLong() * it.value }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        
        Text(
            text = "Define separate starting-cash presets for bills and coins.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CashWallet.values().forEach { wallet ->
                FilterChip(
                    selected = selectedWallet == wallet,
                    onClick = { selectedWallet = wallet },
                    label = { Text(wallet.label) }
                )
            }
        }

        KeypadDenominationGrid(
            counts = editedPreset,
            onCountChange = { denom, count ->
                editedPresets = editedPresets.toMutableMap().apply {
                    this[selectedWallet] = editedPreset.toMutableMap().apply { this[denom] = count }
                }
            },
            wallet = selectedWallet,
            modifier = Modifier.weight(1f)
        )

        Surface(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer
        ) {
            Text(
                text = "${selectedWallet.label} Preset Total: ${formatEuroCents(total)}",
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        Button(
            onClick = {
                viewModel.saveDefaultAdjustmentPreset(selectedWallet, editedPreset)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Preset")
        }
    }
}
