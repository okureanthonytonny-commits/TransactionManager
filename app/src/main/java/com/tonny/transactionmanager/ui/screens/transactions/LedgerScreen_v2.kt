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
import com.tonny.transactionmanager.data.local.entities.Profile
import com.tonny.transactionmanager.ui.components.ConfirmationDialog
import com.tonny.transactionmanager.ui.components.ProfilePickerBottomSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerScreen_v2(
    viewModel: TransactionViewModel
) {
    val scope = rememberCoroutineScope()
    val unitCosts by viewModel.allUnitCosts.collectAsState(initial = emptyList())

    fun defaultUnitCost(product: String): Long =
        unitCosts.find { it.productName == product }?.unitPrice ?: 0L

    var rows by remember { mutableStateOf(listOf(ProductRowState())) }
    var amountInInput by remember { mutableStateOf("") }

    val profiles by viewModel.allProfiles.collectAsState(initial = emptyList())
    var selectedProfile by remember { mutableStateOf<Profile?>(null) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val saleTotal by remember { derivedStateOf { rows.filter { it.type == "SALE" }.sumOf { it.subtotal } } }
    val purchaseTotal by remember { derivedStateOf { rows.filter { it.type == "PURCHASE" }.sumOf { it.subtotal } } }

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

                    Button(
                        onClick = {
                            val diff = (amountInInput.toLongOrNull() ?: 0L) - (saleTotal + purchaseTotal)
                            if (diff != 0L) showProfileSheet = true
                            else showConfirmDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Transaction")
                    }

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

    if (showProfileSheet) {
        ProfilePickerBottomSheet(
            profiles = profiles,
            onProfileSelected = { profile ->
                selectedProfile = profile
                showProfileSheet = false
                showConfirmDialog = true
            },
            onCreateProfile = { name, phone ->
                viewModel.insertProfile(name, phone)
            },
            onDismiss = { showProfileSheet = false }
        )
    }

    if (showConfirmDialog) {
        ConfirmationDialog(
            rows = rows,
            amountIn = amountInInput.toLongOrNull() ?: 0L,
            saleTotal = saleTotal,
            purchaseTotal = purchaseTotal,
            selectedProfile = selectedProfile,
            onConfirm = {
                scope.launch {
                    viewModel.saveLedgerTransaction(
                        profileId = selectedProfile?.id,
                        rows = rows,
                        amountIn = amountInInput.toLongOrNull() ?: 0L
                    )
                    rows = listOf(ProductRowState())
                    amountInInput = ""
                    selectedProfile = null
                    showConfirmDialog = false
                }
                showConfirmDialog = false
            },
            onDismiss = { showConfirmDialog = false }
        )
    }
}
