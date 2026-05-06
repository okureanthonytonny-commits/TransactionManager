package com.tonny.transactionmanager.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.ColumnInfo
import androidx.room.Index

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "profiles")
data class Profile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "phone_number") val phoneNumber: String?,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "transaction_sessions",
    foreignKeys = [
        ForeignKey(entity = Profile::class, parentColumns = ["id"], childColumns = ["profile_id"]),
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["recorded_by"])
    ],
    indices = [Index("profile_id"), Index("recorded_by")]
)
data class TransactionSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // 'SALE' or 'PURCHASE'
    @ColumnInfo(name = "profile_id") val profileId: Int?, // Nullable for walk-ins
    @ColumnInfo(name = "recorded_by") val recordedBy: Int,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "product_logs",
    foreignKeys = [
        ForeignKey(entity = TransactionSession::class, parentColumns = ["id"], childColumns = ["session_id"]),
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["recorded_by"])
    ],
    indices = [Index("session_id"), Index("recorded_by")]
)
data class ProductLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "session_id") val sessionId: Int,
    @ColumnInfo(name = "product_name") val productName: String,
    @ColumnInfo(name = "quantity_kg") val quantityKg: Float,
    @ColumnInfo(name = "unit_price") val unitPrice: Long,
    @ColumnInfo(name = "is_rejected") val isRejected: Boolean = false,
    @ColumnInfo(name = "recorded_by") val recordedBy: Int,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "payment_logs",
    foreignKeys = [
        ForeignKey(entity = TransactionSession::class, parentColumns = ["id"], childColumns = ["session_id"]),
        ForeignKey(entity = User::class, parentColumns = ["id"], childColumns = ["recorded_by"])
    ],
    indices = [Index("session_id"), Index("recorded_by")]
)
data class PaymentLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "session_id") val sessionId: Int,
    val amount: Long,
    val method: String, // 'CASH', 'MOBILE_MONEY', or 'BANK_TRANSFER'
    @ColumnInfo(name = "recorded_by") val recordedBy: Int,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "unit_costs")
data class UnitCost(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "product_name") val productName: String, // "Flour", "Bran", "Raw Grain"
    @ColumnInfo(name = "unit_price") val unitPrice: Long,       // current default UGX/kg
    @ColumnInfo(name = "recorded_by") val recordedBy: Int,
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)