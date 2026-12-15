package com.example.cashlog.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cashlog.CashLogViewModel
import com.example.cashlog.HistoryFilterType
import com.example.cashlog.model.CashTransaction
import com.example.cashlog.model.CashWallet
import com.example.cashlog.model.Denomination
import com.example.cashlog.model.TransactionType
import com.example.cashlog.ui.theme.IncomeRed
import com.example.cashlog.ui.theme.ExpenseBlue
import java.text.SimpleDateFormat
import java.util.*
import com.example.cashlog.util.formatEuroCents

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: CashLogViewModel,
    onEditTransaction: (String) -> Unit,
    onExport: () -> Unit
) {
    val transactions by viewModel.filteredTransactions.collectAsState()
    val filterType by viewModel.historyFilterType.collectAsState()
    val dateFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    var showRangePicker by remember { mutableStateOf(false) }

    if (showRangePicker) {
        val rangeState = rememberDateRangePickerState()
        DatePickerDialog(
            onDismissRequest = { showRangePicker = false },
            confirmButton = {
                TextButton(
                    enabled = rangeState.selectedStartDateMillis != null,
                    onClick = {
                        val first = rangeState.selectedStartDateMillis!!
                        val last = rangeState.selectedEndDateMillis ?: first
                        viewModel.setManualDateRange(localDay(first, false), localDay(last, true))
                        showRangePicker = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showRangePicker = false }) { Text("Cancel") }
            }
        ) {
            DateRangePicker(state = rangeState, modifier = Modifier.weight(1f))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Transaction History") },
                actions = {
                    IconButton(onClick = onExport) {
                        Icon(Icons.Default.Share, contentDescription = "Export")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HistoryFilterType.values().filter { it != HistoryFilterType.MANUAL }.forEach { type ->
                    FilterChip(
                        selected = filterType == type,
                        onClick = { viewModel.setHistoryFilterType(type) },
                        label = {
                            Text(
                                when (type) {
                                    HistoryFilterType.TODAY -> "Today"
                                    HistoryFilterType.SINCE_ADJUSTMENT -> "Since Reconcile"
                                    HistoryFilterType.LAST_CLOSING -> "Last Closing"
                                    HistoryFilterType.ALL_TIME -> "All Time"
                                    else -> type.name
                                }
                            )
                        }
                    )
                }
                FilterChip(
                    selected = filterType == HistoryFilterType.MANUAL,
                    onClick = { showRangePicker = true },
                    label = { Text("Select") }
                )
            }

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(transactions) { tx ->
                    TransactionItem(
                        transaction = tx,
                        dateFormatter = dateFormatter,
                        onClick = { onEditTransaction(tx.id) }
                    )
                    Divider(modifier = Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}

@Composable
fun TransactionItem(
    transaction: CashTransaction,
    dateFormatter: SimpleDateFormat,
    onClick: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isAdjustment = transaction.type == TransactionType.ADJUSTMENT || transaction.type == TransactionType.INITIAL
    val wallet = transaction.counts.keys.firstOrNull()?.wallet ?: CashWallet.BILLS

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = when (transaction.type) {
                    TransactionType.INCOME -> Icons.Default.ArrowUpward
                    TransactionType.EXPENSE -> Icons.Default.ArrowDownward
                    TransactionType.INITIAL -> Icons.Default.FiberManualRecord
                    TransactionType.ADJUSTMENT -> Icons.Default.SwapHoriz
                },
                contentDescription = null,
                tint = when (transaction.type) {
                    TransactionType.INCOME -> IncomeRed
                    TransactionType.EXPENSE -> ExpenseBlue
                    TransactionType.INITIAL -> MaterialTheme.colorScheme.outline
                    TransactionType.ADJUSTMENT -> MaterialTheme.colorScheme.secondary
                }
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${wallet.label} · ${dateFormatter.format(Date(transaction.timestamp))}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = transaction.memo ?: when (transaction.type) {
                        TransactionType.INITIAL -> "Initial Balance"
                        TransactionType.ADJUSTMENT -> "Reconciliation"
                        else -> "No memo"
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = if (isAdjustment) {
                    val prefix = if (transaction.total > 0) "Net: +" else if (transaction.total < 0) "Net: " else "Net: "
                    "$prefix${formatEuroCents(transaction.total)}"
                } else {
                    formatEuroCents(transaction.total)
                },
                style = MaterialTheme.typography.titleMedium,
                color = when {
                    transaction.type == TransactionType.INCOME -> IncomeRed
                    transaction.type == TransactionType.EXPENSE -> ExpenseBlue
                    isAdjustment -> {
                        if (transaction.total > 0) IncomeRed
                        else if (transaction.total < 0) ExpenseBlue
                        else MaterialTheme.colorScheme.onSurface
                    }
                    else -> MaterialTheme.colorScheme.onSurface
                }
            )
        }

        if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            
            for (denom in Denomination.forWallet(wallet)) {
                val count = transaction.counts[denom] ?: 0
                if (count != 0) {
                    Row(modifier = Modifier.fillMaxWidth().padding(start = 32.dp)) {
                        Text(text = denom.label, modifier = Modifier.weight(1f))
                        Text(
                            text = if (isAdjustment) {
                                val sign = if (count > 0) "+" else ""
                                "($sign$count)"
                            } else {
                                "x$count"
                            },
                            color = if (isAdjustment) {
                                if (count > 0) Color(0xFF4CAF50) else Color(0xFFF44336)
                            } else Color.Unspecified
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(text = formatEuroCents(denom.faceValueCents.toLong() * count))
                    }
                }
            }

            if (transaction.lat != null && transaction.lon != null) {
                Text(
                    text = "Location: ${transaction.lat}, ${transaction.lon}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(start = 32.dp, top = 4.dp)
                )
            }

            TextButton(
                onClick = onClick,
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("Edit / Details")
            }
        }
    }
}

// The picker returns UTC midnight; convert to the phone's own start or end of that day
private fun localDay(utcMillis: Long, endOfDay: Boolean): Long {
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcMillis }
    val local = Calendar.getInstance().apply {
        clear()
        set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
    }
    if (!endOfDay) return local.timeInMillis
    local.add(Calendar.DATE, 1)
    return local.timeInMillis - 1
}
