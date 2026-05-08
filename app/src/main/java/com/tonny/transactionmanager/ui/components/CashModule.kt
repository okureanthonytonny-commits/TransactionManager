// ui/components/CashModule.kt
package com.tonny.transactionmanager.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun CashModule(
    saleTotal: Long,
    purchaseTotal: Long,
    amountInInput: String,
    onAmountInChange: (String) -> Unit
) {
    val netOwed: Long = saleTotal - purchaseTotal
    val amountIn: Long = amountInInput.toLongOrNull() ?: 0L
    val diff: Long = amountIn - netOwed

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Summary row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Sales", style = MaterialTheme.typography.bodyMedium)
            Text("UGX $saleTotal", style = MaterialTheme.typography.bodyMedium)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Purchases", style = MaterialTheme.typography.bodyMedium)
            Text("UGX $purchaseTotal", style = MaterialTheme.typography.bodyMedium)
        }

        HorizontalDivider()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Net Owed", style = MaterialTheme.typography.titleMedium)
            Text("UGX $netOwed", style = MaterialTheme.typography.titleMedium)
        }

        HorizontalDivider()

        // Cash input
        OutlinedTextField(
            value = amountInInput,
            onValueChange = onAmountInChange,
            label = { Text("Amount Received") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )

        // Result
        when {
            amountIn == 0L -> Unit
            diff > 0L -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Change", style = MaterialTheme.typography.titleMedium)
                Text(
                    "UGX $diff",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            diff < 0L -> Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Still Owed", style = MaterialTheme.typography.titleMedium)
                Text(
                    "UGX ${-diff}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }
            else -> Text(
                "Settled",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}