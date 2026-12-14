package com.listaai.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

const val TYPE_UTANG = "UTANG"
const val TYPE_PAYMENT = "PAYMENT"

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "transactions")
data class Txn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val type: String,
    val item: String = "",
    val amount: Double,
    val dateMillis: Long,
    val note: String = "",
)

@Entity(tableName = "scans")
data class ScanRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val createdAt: Long,
    val imagePath: String,
    val entriesJson: String,
    val saved: Boolean,
    val warning: String = "",
    val entryCount: Int,
)

data class CustomerBalance(
    val customer: Customer,
    val balance: Double,
    val paymentsTotal: Double,
    val utangTotal: Double,
    val txnCount: Int,
    val lastActivity: Long,
)

data class CustomerDetail(
    val customer: Customer,
    val balance: Double,
    val utangTotal: Double,
    val paymentsTotal: Double,
    val transactions: List<Txn>,
)

data class Stats(
    val customers: Int = 0,
    val transactions: Int = 0,
    val scans: Int = 0,
)
