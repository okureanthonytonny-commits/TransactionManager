package com.tonny.transactionmanager.ui.screens.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.tonny.transactionmanager.data.local.entities.Profile
import com.tonny.transactionmanager.viewmodel.TransactionViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LedgerScreen(
    viewModel: TransactionViewModel,
    onTransactionSaved: () -> Unit = {}
) {
    val profiles by viewModel.allProfiles.collectAsState(initial = emptyList())
    val unitCosts by viewModel.allUnitCosts.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    // --- State ---
    var selectedProduct by remember { mutableStateOf("Flour") }
    var weightInput by remember { mutableStateOf("") }
    var unitPriceInput by remember { mutableStateOf("") }
    var amountReceivedInput by remember { mutableStateOf("") }
    var selectedProfile by remember { mutableStateOf<Profile?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    // Derived values
    val weight = weightInput.toFloatOrNull() ?: 0f
    val unitPrice = unitPriceInput.toLongOrNull() ?: 0L
    val subtotal = (weight * unitPrice).toLong()
    val amountReceived = amountReceivedInput.toLongOrNull() ?: 0L
    val balance = subtotal - amountReceived

    // Pre-fill unit price when product changes or unitCosts loaded
    LaunchedEffect(selectedProduct, unitCosts) {
        val cost = unitCosts.find { it.productName == selectedProduct }
        if (cost != null && unitPriceInput.isEmpty()) {
            unitPriceInput = cost.unitPrice.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Ledger Entry", style = MaterialTheme.typography.headlineMedium)

        // 1. ProductRow
        ProductRow(
            selectedProduct = selectedProduct,
            onProductChange = {
                selectedProduct = it
                unitPriceInput = unitCosts.find { c -> c.productName == it }?.unitPrice?.toString() ?: ""
            },
            weightInput = weightInput,
            onWeightChange = { weightInput = it },
            unitPriceInput = unitPriceInput,
            onUnitPriceChange = { unitPriceInput = it },
            subtotal = subtotal
        )

        HorizontalDivider()

        // 2. CashModule
        CashModule(
            total = subtotal,
            amountReceivedInput = amountReceivedInput,
            onAmountReceivedChange = { amountReceivedInput = it },
            balance = balance
        )

        HorizontalDivider()

        // Profile Picker (for debt rule)
        ProfilePicker(
            profiles = profiles,
            selectedProfile = selectedProfile,
            onProfileSelected = { selectedProfile = it }
        )

        Spacer(modifier = Modifier.weight(1f))

        // 3. Debt lock rule (balance != 0 requires a profile)
        val isDebt = balance != 0L
        val canSave = if (isDebt) selectedProfile != null else true

        Button(
            onClick = { showConfirmDialog = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = canSave && weight > 0 && subtotal > 0
        ) {
            Text("Save Transaction")
        }
        Spacer(modifier = Modifier.height(40.dp))
        if (isDebt && selectedProfile == null) {
            Text(
                "Select a profile to record debt/balance",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    // 4. ConfirmationDialog
    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Transaction") },
            text = {
                Column {
                    Text("Product: $selectedProduct")
                    Text("Quantity: $weight kg")
                    Text("Price: UGX $unitPrice/kg")
                    Text("Total: UGX $subtotal")
                    Text("Received: UGX $amountReceived")
                    if (balance > 0) Text("Balance Owed: UGX $balance", color = MaterialTheme.colorScheme.error)
                    if (balance < 0) Text("Change: UGX ${-balance}", color = MaterialTheme.colorScheme.primary)
                    Text("Profile: ${selectedProfile?.displayName ?: "Anonymous"}")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        viewModel.saveLedgerTransaction(
                            profileId = selectedProfile?.id,
                            productName = selectedProduct,
                            weight = weight,
                            unitPrice = unitPrice,
                            amountReceived = amountReceived,
                            recordedBy = 1
                        )

                        // Clear state
                        weightInput = ""
                        amountReceivedInput = ""
                        selectedProfile = null
                        showConfirmDialog = false
                        onTransactionSaved()
                    }
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Go Back")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductRow(
    selectedProduct: String,
    onProductChange: (String) -> Unit,
    weightInput: String,
    onWeightChange: (String) -> Unit,
    unitPriceInput: String,
    onUnitPriceChange: (String) -> Unit,
    subtotal: Long
) {
    var expanded by remember { mutableStateOf(false) }
    val products = listOf("Flour", "Bran", "Raw Grain")

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = selectedProduct,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Product") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().exposedDropdownSize(),
                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    products.forEach { product ->
                        DropdownMenuItem(
                            text = { Text(product) },
                            onClick = {
                                onProductChange(product)
                                expanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = weightInput,
                onValueChange = onWeightChange,
                label = { Text("Weight (kg)") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = unitPriceInput,
                onValueChange = onUnitPriceChange,
                label = { Text("Unit Price") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Column(modifier = Modifier.weight(1f)) {
                Text("Subtotal", style = MaterialTheme.typography.labelSmall)
                Text("UGX $subtotal", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
fun CashModule(
    total: Long,
    amountReceivedInput: String,
    onAmountReceivedChange: (String) -> Unit,
    balance: Long
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Total Amount", style = MaterialTheme.typography.titleLarge)
            Text("UGX $total", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        }

        OutlinedTextField(
            value = amountReceivedInput,
            onValueChange = onAmountReceivedChange,
            label = { Text("Amount Received") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        if (balance > 0) {
            Text("Balance Owed: UGX $balance", color = MaterialTheme.colorScheme.error)
        } else if (balance < 0) {
            Text("Change: UGX ${-balance}", color = MaterialTheme.colorScheme.primary)
        } else if (total > 0) {
            Text("Fully Paid", color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun ProfilePicker(
    profiles: List<Profile>,
    selectedProfile: Profile?,
    onProfileSelected: (Profile?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("Customer Profile", style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(selectedProfile?.displayName ?: "Anonymous")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Anonymous") },
                    onClick = {
                        onProfileSelected(null)
                        expanded = false
                    }
                )
                profiles.forEach { profile ->
                    DropdownMenuItem(
                        text = { Text(profile.displayName) },
                        onClick = {
                            onProfileSelected(profile)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
