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
import com.tonny.transactionmanager.ui.components.CashModule
import com.tonny.transactionmanager.viewmodel.TransactionViewModel
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerScreen_v2(
    viewModel: TransactionViewModel
) {
    val unitCosts by viewModel.allUnitCosts.collectAsState(initial = emptyList())

    fun defaultUnitCost(product: String): Long =
        unitCosts.find { it.productName == product }?.unitPrice ?: 0L

    var rows by remember { mutableStateOf(listOf(ProductRowState())) }
    var amountInInput by remember { mutableStateOf("") }

    val saleTotal = rows.filter { it.type == "SALE" }.sumOf { it.subtotal }
    val purchaseTotal = rows.filter { it.type == "PURCHASE" }.sumOf { it.subtotal }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Ledger") })
        },
        bottomBar = {
            Surface(tonalElevation = 2.dp) {
                Column (
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ){
                    CashModule(
                        saleTotal = saleTotal,
                        purchaseTotal = purchaseTotal,
                        amountInInput = amountInInput,
                        onAmountInChange = { amountInInput = it }
                    )
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = { rows = rows + ProductRowState() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .padding(bottom = 25.dp)
                            .height(50.dp)
                    ) {
                        Text("+ Add Item")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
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
            }
        }
    }
}