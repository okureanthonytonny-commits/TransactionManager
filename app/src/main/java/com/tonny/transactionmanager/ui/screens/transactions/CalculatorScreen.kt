package com.tonny.transactionmanager.ui.screens.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.tonny.transactionmanager.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    viewModel: TransactionViewModel
) {
    Scaffold (
        topBar = {
            TopAppBar(title = { Text("Calculator") })
        },
        bottomBar = {
            BottomAppBar {
                Text("Bottom bar content")
            }
        }
    ) { innerPadding ->
        Column (
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Calculator content")
        }
    }
}