package com.example.cashlog.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import com.example.cashlog.model.CashWallet
import com.example.cashlog.model.Denomination
import com.example.cashlog.util.formatEuroCents

@Composable
fun KeypadDenominationGrid(
    counts: Map<Denomination, Int>,
    onCountChange: (Denomination, Int) -> Unit,
    wallet: CashWallet = CashWallet.BILLS,
    modifier: Modifier = Modifier,
    diffs: Map<Denomination, Int>? = null
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(Denomination.forWallet(wallet)) { denom ->
            val count = counts[denom] ?: 0
            val diff = diffs?.get(denom)
            KeypadDenominationCard(
                denomination = denom,
                count = count,
                onCountChange = { onCountChange(denom, it) },
                diff = diff
            )
        }
    }
}

@Composable
fun KeypadDenominationCard(
    denomination: Denomination,
    count: Int,
    onCountChange: (Int) -> Unit,
    diff: Int? = null
) {
    var field by remember { mutableStateOf(TextFieldValue(count.toString())) }
    val interactionSource = remember { MutableInteractionSource() }

    // Outside changes (Load Preset, wallet switch) replace the text. An empty box already means 0.
    LaunchedEffect(count) {
        if ((field.text.toIntOrNull() ?: 0) != count) {
            field = TextFieldValue(count.toString(), TextRange(count.toString().length))
        }
    }
    // Every tap selects the whole number so typing replaces it
    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collectLatest {
            if (it is PressInteraction.Release) {
                delay(50) // let the tap place its cursor first
                field = field.copy(selection = TextRange(0, field.text.length))
            }
        }
    }

    Card(
        modifier = Modifier.aspectRatio(1f),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = denomination.label,
                    style = MaterialTheme.typography.labelMedium
                )
                if (diff != null && diff != 0) {
                    Text(
                        text = if (diff > 0) " (+$diff)" else " ($diff)",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (diff > 0) Color(0xFF4CAF50) else Color(0xFFF44336),
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedTextField(
                value = field,
                onValueChange = { newValue ->
                    val text = newValue.text
                    if (text == field.text) {
                        field = newValue // cursor or selection moved only
                    } else if (text.length <= 6 && text.all { it.isDigit() }) {
                        field = newValue
                        onCountChange(text.toIntOrNull() ?: 0)
                    }
                },
                modifier = Modifier
                    .width(80.dp)
                    .onFocusChanged {
                        if (!it.isFocused) field = TextFieldValue(count.toString())
                    },
                interactionSource = interactionSource,
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true
            )

            Text(
                text = formatEuroCents(denomination.faceValueCents.toLong() * count),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}
