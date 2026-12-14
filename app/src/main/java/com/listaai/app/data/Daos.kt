package com.listaai.app.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun observe(id: Long): Flow<Customer?>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun get(id: Long): Customer?

    @Query("SELECT * FROM customers WHERE LOWER(name) = LOWER(:name) LIMIT 1")
    suspend fun findByName(name: String): Customer?

    @Insert
    suspend fun insert(customer: Customer): Long

    @Update
    suspend fun update(customer: Customer)

    @Delete
    suspend fun delete(customer: Customer)

    @Query("SELECT COUNT(*) FROM customers")
    fun observeCount(): Flow<Int>

    @Query("DELETE FROM customers")
    suspend fun clear()
}

@Dao
interface TxnDao {
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    fun observeAll(): Flow<List<Txn>>

    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY dateMillis DESC, id DESC")
    fun observeFor(customerId: Long): Flow<List<Txn>>

    @Insert
    suspend fun insert(txn: Txn): Long

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE customerId = :customerId AND type = 'UTANG'")
    suspend fun utangSum(customerId: Long): Double

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE customerId = :customerId AND type = 'PAYMENT'")
    suspend fun paymentSum(customerId: Long): Double

    @Query("SELECT COUNT(*) FROM transactions")
    fun observeCount(): Flow<Int>

    @Query("DELETE FROM transactions WHERE customerId = :customerId")
    suspend fun clearFor(customerId: Long)

    @Query("DELETE FROM transactions")
    suspend fun clear()
}

@Dao
interface ScanDao {
    @Query("SELECT * FROM scans ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ScanRecord>>

    @Query("SELECT * FROM scans WHERE id = :id")
    suspend fun get(id: Long): ScanRecord?

    @Insert
    suspend fun insert(scan: ScanRecord): Long

    @Update
    suspend fun update(scan: ScanRecord)

    @Query("UPDATE scans SET saved = 1 WHERE id = :id")
    suspend fun markSaved(id: Long)

    @Query("SELECT COUNT(*) FROM scans")
    fun observeCount(): Flow<Int>

    @Query("DELETE FROM scans WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM scans")
    suspend fun clear()
}

@Database(
    entities = [Customer::class, Txn::class, ScanRecord::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun txnDao(): TxnDao
    abstract fun scanDao(): ScanDao
}
