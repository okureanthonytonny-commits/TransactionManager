package com.tonny.transactionmanager

import android.app.Application
import com.tonny.transactionmanager.data.local.AppDatabase

class TransactionApplication : Application() {
    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }
}