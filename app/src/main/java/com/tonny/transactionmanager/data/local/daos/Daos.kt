package com.tonny.transactionmanager.data.local.daos

import androidx.room.*
import com.tonny.transactionmanager.data.local.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE username = :username AND is_active = 1 LIMIT 1")
    suspend fun findByUsername(username: String): User?

    @Query("UPDATE users SET is_active = 0 WHERE id = :id")
    suspend fun softDelete(id: Int)
}

@Dao
interface ProfileDao {
    @Insert
    suspend fun insert(profile: Profile): Long

    @Query("SELECT * FROM profiles WHERE is_active = 1 ORDER BY display_name ASC")
    fun getAll(): Flow<List<Profile>>

    @Query("UPDATE profiles SET is_active = 0 WHERE id = :id")
    suspend fun softDelete(id: Int)
}

@Dao
interface TransactionSessionDao {
    @Insert
    suspend fun insert(session: TransactionSession): Long

    @Query("SELECT * FROM transaction_sessions WHERE is_active = 1 ORDER BY created_at DESC")
    fun getAll(): Flow<List<TransactionSession>>

    @Query("SELECT * FROM transaction_sessions WHERE id = :id AND is_active = 1 LIMIT 1")
    suspend fun getById(id: Int): TransactionSession?

    @Query("UPDATE transaction_sessions SET is_active = 0 WHERE id = :id")
    suspend fun softDelete(id: Int)
}

@Dao
interface ProductLogDao {
    @Insert
    suspend fun insert(log: ProductLog): Long

    @Query("SELECT * FROM product_logs WHERE session_id = :sessionId AND is_active = 1")
    fun getBySession(sessionId: Int): Flow<List<ProductLog>>

    @Query("UPDATE product_logs SET is_active = 0 WHERE id = :id")
    suspend fun softDelete(id: Int)
}

@Dao
interface PaymentLogDao {
    @Insert
    suspend fun insert(log: PaymentLog): Long

    @Query("SELECT * FROM payment_logs WHERE session_id = :sessionId AND is_active = 1")
    fun getBySession(sessionId: Int): Flow<List<PaymentLog>>

    @Query("UPDATE payment_logs SET is_active = 0 WHERE id = :id")
    suspend fun softDelete(id: Int)
}

@Dao
interface UnitCostDao {
    @Insert
    suspend fun insert(cost: UnitCost): Long

    @Query("SELECT * FROM unit_costs WHERE product_name = :productName AND is_active = 1 LIMIT 1")
    suspend fun getByProductName(productName: String): UnitCost?

    @Query("UPDATE unit_costs SET is_active = 0 WHERE id = :id")
    suspend fun softDelete(id: Int)

    @Query("SELECT * FROM unit_costs WHERE is_active = 1 ORDER BY created_at DESC")
    fun getAll(): Flow<List<UnitCost>>
}