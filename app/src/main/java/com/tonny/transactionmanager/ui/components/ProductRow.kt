package com.tonny.transactionmanager.ui.components

// ui/components/ProductRow.kt

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private val PRODUCTS = listOf("Flour", "Bran", "Raw Grain")
private val TYPES = listOf("SALE", "PURCHASE")
data class ProductRowState(
    val type: String = "SALE",
    val product: String = "Flour",
    val weightInput: String = "",
    val unitCostInput: String = "",
    val subtotalInput: String = "",
) {
    val weight: Float get() = when {
        weightInput.isNotEmpty() -> weightInput.toFloatOrNull() ?: 0f
        subtotalInput.isNotEmpty() && unitCostInput.isNotEmpty() ->
            ((subtotalInput.toLongOrNull() ?: 0L).toFloat() /
                    (unitCostInput.toLongOrNull() ?: 1L))
        else -> 0f
    }

    val signedWeight: Float get() = if (type == "PURCHASE") -weight else weight
    val unitCost: Long get() = unitCostInput.toLongOrNull() ?: 0L
    val subtotal: Long get() = when {
        subtotalInput.isNotEmpty() -> subtotalInput.toLongOrNull() ?: 0L
        else -> (signedWeight * unitCost).toLong()
    }
}

@Composable
fun ProductRow(
    state: ProductRowState,
    onStateChange: (ProductRowState) -> Unit,
    defaultUnitCost: (String) -> Long,
    onRemove: () -> Unit
) {

    var typeExpanded by remember { mutableStateOf(false) }
    var productExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Type dropdown
            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { typeExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(state.type)
                }
                DropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    TYPES.forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                onStateChange(state.copy(type = type))
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            // Product dropdown
            Box(modifier = Modifier.weight(1.5f)) {
                OutlinedButton(
                    onClick = { productExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(state.product)
                }
                DropdownMenu(
                    expanded = productExpanded,
                    onDismissRequest = { productExpanded = false }
                ) {
                    PRODUCTS.forEach { product ->
                        DropdownMenuItem(
                            text = { Text(product) },
                            onClick = {
                                onStateChange(
                                    state.copy(
                                        product = product,
                                        unitCostInput = defaultUnitCost(product).toString(),
                                        subtotalInput = ""
                                    )
                                )
                                productExpanded = false
                            }
                        )
                    }
                }
            }

            // Remove button
            TextButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove"
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = if (state.weightInput.isEmpty() && state.subtotalInput.isNotEmpty() && state.unitCostInput.isNotEmpty()) {
                    "%.2f".format(state.weight)
                } else state.weightInput,
                onValueChange = { onStateChange(state.copy(weightInput = it, subtotalInput = "")) },
                label = { Text("Weight") },
                placeholder = { Text("kg") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            OutlinedTextField(
                value = state.unitCostInput,
                onValueChange = { onStateChange(state.copy(unitCostInput = it, subtotalInput = "")) },
                label = { Text("Unit price") },
                placeholder = { Text("UGX") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            OutlinedTextField(
                value = if (state.subtotalInput.isEmpty() && state.weightInput.isNotEmpty() && state.unitCostInput.isNotEmpty()) {
                    state.subtotal.toString()
                } else state.subtotalInput,
                onValueChange = { onStateChange(state.copy(subtotalInput = it, weightInput = ""))},
                label = { Text("Subtotal")},
                placeholder = { Text("UGX") },
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )
        }
    }
}
