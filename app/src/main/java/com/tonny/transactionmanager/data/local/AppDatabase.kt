// data/local/AppDatabase.kt
package com.tonny.transactionmanager.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.tonny.transactionmanager.data.local.daos.*
import com.tonny.transactionmanager.data.local.entities.*
import androidx.sqlite.db.SupportSQLiteDatabase
import com.tonny.transactionmanager.BuildConfig


@Database(
    entities = [
        User::class,
        Profile::class,
        TransactionSession::class,
        ProductLog::class,
        PaymentLog::class,
        UnitCost::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun profileDao(): ProfileDao
    abstract fun transactionSessionDao(): TransactionSessionDao
    abstract fun productLogDao(): ProductLogDao
    abstract fun paymentLogDao(): PaymentLogDao
    abstract fun unitCostDao(): UnitCostDao


    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val dbName = if (BuildConfig.DEBUG) "maize_mill_dev.db" else "maize_mill.db"

                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    dbName
                )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Insert a default user on first database creation
                            db.execSQL("INSERT INTO users (username, password_hash, is_active, created_at) " + "VALUES ('admin', 'placeholder', 1, ${System.currentTimeMillis()})")
                            db.execSQL("INSERT INTO unit_costs (product_name, unit_price, recorded_by, is_active, created_at) VALUES ('Flour', 2000, 1, 1, ${System.currentTimeMillis()})")
                            db.execSQL("INSERT INTO unit_costs (product_name, unit_price, recorded_by, is_active, created_at) VALUES ('Bran', 800, 1, 1, ${System.currentTimeMillis()})")
                            db.execSQL("INSERT INTO unit_costs (product_name, unit_price, recorded_by, is_active, created_at) VALUES ('Raw Grain', 600, 1, 1, ${System.currentTimeMillis()})")
                        }
                    })
                    .build().also { INSTANCE = it }
            }
        }
    }
}