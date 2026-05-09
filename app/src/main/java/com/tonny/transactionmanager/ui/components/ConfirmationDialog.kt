// ui/components/ConfirmationDialog.kt
package com.tonny.transactionmanager.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tonny.transactionmanager.data.local.entities.Profile

@Composable
fun ConfirmationDialog(
    rows: List<ProductRowState>,
    amountIn: Long,
    saleTotal: Long,
    purchaseTotal: Long,
    selectedProfile: Profile?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val netOwed = saleTotal - purchaseTotal
    val diff = amountIn - netOwed

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Confirm Transaction") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Profile
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Profile", style = MaterialTheme.typography.labelMedium)
                    Text(
                        selectedProfile?.displayName ?: "Anonymous",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                HorizontalDivider()

                // Product rows
                rows.filter { it.subtotal > 0 }.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "${row.type} — ${row.product}",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                "${row.weight}kg @ UGX ${row.unitCost}/kg",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "UGX ${row.subtotal}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                HorizontalDivider()

                // Totals
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Sales", style = MaterialTheme.typography.bodySmall)
                    Text("UGX $saleTotal", style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Purchases", style = MaterialTheme.typography.bodySmall)
                    Text("UGX $purchaseTotal", style = MaterialTheme.typography.bodySmall)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Net", style = MaterialTheme.typography.titleSmall)
                    val sign = if (netOwed > 0) "+" else ""
                    Text("${sign}UGX $netOwed", style = MaterialTheme.typography.titleSmall)
                }

                HorizontalDivider()

                // Cash result
                if (amountIn > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Received", style = MaterialTheme.typography.bodySmall)
                        Text("UGX $amountIn", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            if (diff > 0) "Change" else if (diff < 0) "Still Owed" else "Settled",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            if (diff == 0L) "✓" else "UGX ${if (diff < 0) -diff else diff}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (diff < 0) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Confirm")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Go Back")
            }
        }
    )
}