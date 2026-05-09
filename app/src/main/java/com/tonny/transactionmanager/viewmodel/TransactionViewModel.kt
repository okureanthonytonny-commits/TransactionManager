package com.tonny.transactionmanager.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tonny.transactionmanager.data.local.AppDatabase
import com.tonny.transactionmanager.data.local.entities.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import androidx.room.withTransaction
import kotlinx.coroutines.flow.first

class TransactionViewModel(private val db: AppDatabase) : ViewModel() {

    // --- Profiles ---
    val allProfiles: Flow<List<Profile>> = db.profileDao().getAll()

    fun insertProfile(displayName: String, phoneNumber: String?) {
        viewModelScope.launch {
            db.profileDao().insert(Profile(displayName = displayName, phoneNumber = phoneNumber))
        }
    }

    fun deleteProfile(id: Int) {
        viewModelScope.launch { db.profileDao().softDelete(id) }
    }

    // --- Sessions ---
    val allSessions: Flow<List<TransactionSession>> = db.transactionSessionDao().getAll()

    suspend fun insertSession(type: String, profileId: Int?, recordedBy: Int): Long {
        return db.transactionSessionDao().insert(
            TransactionSession(type = type, profileId = profileId, recordedBy = recordedBy)
        )
    }

    fun deleteSession(id: Int) {
        viewModelScope.launch { db.transactionSessionDao().softDelete(id) }
    }

    // --- Product Logs ---
    fun getProductLogs(sessionId: Int): Flow<List<ProductLog>> =
        db.productLogDao().getBySession(sessionId)

    suspend fun insertProductLog(
        sessionId: Int,
        productName: String,
        quantityKg: Float,
        unitPrice: Long,
        recordedBy: Int
    ): Long {
        return db.productLogDao().insert(
            ProductLog(
                sessionId = sessionId,
                productName = productName,
                quantityKg = quantityKg,
                unitPrice = unitPrice,
                recordedBy = recordedBy
            )
        )
    }

    fun voidProductLog(id: Int) {
        viewModelScope.launch { db.productLogDao().softDelete(id) }
    }

    // --- Payment Logs ---
    fun getPaymentLogs(sessionId: Int): Flow<List<PaymentLog>> =
        db.paymentLogDao().getBySession(sessionId)

    suspend fun insertPaymentLog(sessionId: Int, amount: Long, method: String, recordedBy: Int): Long {
        return db.paymentLogDao().insert(
            PaymentLog(
                sessionId = sessionId,
                amount = amount,
                method = method,
                recordedBy = recordedBy
            )
        )
    }

    fun voidPaymentLog(id: Int) {
        viewModelScope.launch { db.paymentLogDao().softDelete(id) }
    }

    // --- Balance Calculation ---
    fun calculateBalance(
        productLogs: List<ProductLog>,
        paymentLogs: List<PaymentLog>
    ): Long {
        val totalValue = productLogs
            .filter { !it.isRejected }
            .sumOf { (it.quantityKg * it.unitPrice).toLong() }

        val totalPaid = paymentLogs.sumOf { it.amount }

        return totalValue - totalPaid
    }

    // --- Unit Cost Management ---
    val allUnitCosts: Flow<List<UnitCost>> = db.unitCostDao().getAll()

    suspend fun getUnitCostByProductName(productName: String): UnitCost? {
        return db.unitCostDao().getByProductName(productName)
    }

    suspend fun saveLedgerTransaction(
        profileId: Int?,
        rows: List<com.tonny.transactionmanager.ui.components.ProductRowState>,
        amountIn: Long,
        recordedBy: Int = 1
    ) {
        db.withTransaction {
            rows.filter { it.subtotal > 0 }.forEach { row ->
                val sessionId = db.transactionSessionDao().insert(
                    TransactionSession(
                        type = row.type,
                        profileId = profileId,
                        recordedBy = recordedBy
                    )
                ).toInt()
                db.productLogDao().insert(
                    ProductLog(
                        sessionId = sessionId,
                        productName = row.product,
                        quantityKg = row.signedWeight,
                        unitPrice = row.unitCost,
                        recordedBy = recordedBy
                    )
                )
            }
            if (amountIn > 0) {
                val firstSessionId = db.transactionSessionDao()
                    .getAll().first().firstOrNull()?.id ?: return@withTransaction
                db.paymentLogDao().insert(
                    PaymentLog(
                        sessionId = firstSessionId,
                        amount = amountIn,
                        method = "CASH",
                        recordedBy = recordedBy
                    )
                )
            }
        }
    }

    fun updateDefaultPrice(old: UnitCost, newPrice: Long) {
        viewModelScope.launch {
            db.unitCostDao().softDelete(old.id)
            db.unitCostDao().insert(
                UnitCost(
                    productName = old.productName,
                    unitPrice = newPrice,
                    recordedBy = 1
                )
            )
        }
    }
}