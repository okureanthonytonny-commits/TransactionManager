// ui/screens/transactions/LedgerScreen_v2.kt
package com.tonny.transactionmanager.ui.screens.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tonny.transactionmanager.ui.components.ProductRow
import com.tonny.transactionmanager.ui.components.ProductRowState
import com.tonny.transactionmanager.viewmodel.TransactionViewModel

@Composable
fun LedgerScreen_v2(
    viewModel: TransactionViewModel
) {
    val unitCosts by viewModel.allUnitCosts.collectAsState(initial = emptyList())

    fun defaultUnitCost(product: String): Long =
        unitCosts.find { it.productName == product }?.unitPrice ?: 0L

    var rows by remember {
        mutableStateOf(listOf(ProductRowState()))
    }

    // Math
    val saleTotal = rows
        .filter { it.type == "SALE" }
        .sumOf { it.subtotal }

    val purchaseTotal = rows
        .filter { it.type == "PURCHASE" }
        .sumOf { it.subtotal }

    val netOwed = saleTotal - purchaseTotal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Ledger", style = MaterialTheme.typography.headlineMedium)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(rows) { index, row ->
                ProductRow(
                    state = row,
                    onStateChange = { updated ->
                        rows = rows.toMutableList().also { it[index] = updated }
                    },
                    defaultUnitCost = ::defaultUnitCost,
                    onRemove = {
                        if (rows.size > 1) {
                            rows = rows.toMutableList().also { it.removeAt(index) }
                        }
                    }
                )
                HorizontalDivider()
            }
        }

        // Add row button
        OutlinedButton(
            onClick = { rows = rows + ProductRowState() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ Add Item")
        }

        // Math summary
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Sales Total")
            Text("UGX $saleTotal")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Purchase Total")
            Text("UGX $purchaseTotal")
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Net", style = MaterialTheme.typography.titleMedium)
            Text(
                "UGX $netOwed",
                style = MaterialTheme.typography.titleMedium,
                color = if (netOwed >= 0)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error
            )
        }
    }
}