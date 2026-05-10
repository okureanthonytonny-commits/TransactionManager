package com.tonny.transactionmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tonny.transactionmanager.ui.screens.transactions.LedgerScreen_v2
import com.tonny.transactionmanager.viewmodel.TransactionViewModel

class MainActivity : ComponentActivity() {

    private lateinit var viewModel: TransactionViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = (application as TransactionApplication).database
        viewModel = ViewModelProvider(this, object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return TransactionViewModel(db) as T
            }
        })[TransactionViewModel::class.java]

        setContent {
            LedgerScreen_v2(
                viewModel = viewModel,
//                onTransactionSaved = {
//                    // Transaction saved logic here
//                }
            )
        }
    }
}
