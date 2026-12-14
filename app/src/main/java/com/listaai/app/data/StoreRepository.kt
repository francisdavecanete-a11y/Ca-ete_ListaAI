package com.listaai.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

data class NewEntry(
    val name: String,
    val item: String,
    val amount: Double,
    val dateMillis: Long,
)

class StoreRepository(private val db: AppDatabase) {

    private val customerDao = db.customerDao()
    private val txnDao = db.txnDao()
    private val scanDao = db.scanDao()

    fun observeCustomers(): Flow<List<CustomerBalance>> =
        combine(customerDao.observeAll(), txnDao.observeAll()) { customers, txns ->
            val byCustomer = txns.groupBy { it.customerId }
            customers.map { c ->
                val list = byCustomer[c.id].orEmpty()
                val utang = list.filter { it.type == TYPE_UTANG }.sumOf { it.amount }
                val paid = list.filter { it.type == TYPE_PAYMENT }.sumOf { it.amount }
                CustomerBalance(
                    customer = c,
                    balance = (utang - paid).coerceAtLeast(0.0),
                    paymentsTotal = paid,
                    utangTotal = utang,
                    txnCount = list.size,
                    lastActivity = list.maxOfOrNull { it.dateMillis } ?: c.createdAt,
                )
            }.sortedWith(compareByDescending<CustomerBalance> { it.balance }.thenBy { it.customer.name })
        }

    fun observeStats(): Flow<Stats> = combine(
        customerDao.observeCount(),
        txnDao.observeCount(),
        scanDao.observeCount(),
    ) { c, t, s -> Stats(c, t, s) }

    fun observeScans(): Flow<List<ScanRecord>> = scanDao.observeAll()

    fun observeCustomerDetail(customerId: Long): Flow<CustomerDetail?> =
        combine(customerDao.observe(customerId), txnDao.observeFor(customerId)) { c, txns ->
            if (c == null) {
                null
            } else {
                val utang = txns.filter { it.type == TYPE_UTANG }.sumOf { it.amount }
                val paid = txns.filter { it.type == TYPE_PAYMENT }.sumOf { it.amount }
                CustomerDetail(
                    customer = c,
                    balance = (utang - paid).coerceAtLeast(0.0),
                    utangTotal = utang,
                    paymentsTotal = paid,
                    transactions = txns,
                )
            }
        }

    suspend fun addUtang(name: String, item: String, amount: Double, dateMillis: Long): Long {
        val clean = name.trim()
        val existing = customerDao.findByName(clean)
        val customerId = existing?.id ?: customerDao.insert(Customer(name = clean))
        return txnDao.insert(
            Txn(
                customerId = customerId,
                type = TYPE_UTANG,
                item = item.trim(),
                amount = amount,
                dateMillis = dateMillis,
            )
        )
    }

    suspend fun addPayment(customerId: Long, amount: Double, dateMillis: Long, note: String = "") {
        txnDao.insert(
            Txn(
                customerId = customerId,
                type = TYPE_PAYMENT,
                item = "",
                amount = amount,
                dateMillis = dateMillis,
                note = note,
            )
        )
    }

    suspend fun markFullyPaid(customerId: Long, dateMillis: Long) {
        val balance = txnDao.utangSum(customerId) - txnDao.paymentSum(customerId)
        if (balance > 0.001) {
            addPayment(customerId, balance, dateMillis, note = "Fully paid")
        }
    }

    suspend fun saveEntries(entries: List<NewEntry>, scanId: Long?) {
        entries.forEach { e ->
            addUtang(e.name, e.item, e.amount, e.dateMillis)
        }
        if (scanId != null) scanDao.markSaved(scanId)
    }

    suspend fun addScan(scan: ScanRecord): Long = scanDao.insert(scan)

    suspend fun getScan(id: Long): ScanRecord? = scanDao.get(id)

    suspend fun deleteScan(id: Long) = scanDao.delete(id)

    suspend fun deleteCustomer(customerId: Long) {
        txnDao.clearFor(customerId)
        customerDao.get(customerId)?.let { customerDao.delete(it) }
    }

    suspend fun clearAllData() {
        txnDao.clear()
        customerDao.clear()
        scanDao.clear()
    }

    suspend fun seedSampleData() {
        if (customerDao.findByName("Nang Maria") != null) return
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        addUtang("Nang Maria", "1 kilo bugas", 55.0, now - 6 * day)
        addUtang("Tatay Ben", "2 lata sardinas", 48.5, now - 5 * day)
        addUtang("Aling Rosa", "Sabon", 32.0, now - 3 * day)
        addUtang("Inday Grace", "Load", 40.0, now - 8 * day)
        customerDao.findByName("Inday Grace")?.let { addPayment(it.id, 40.0, now - 7 * day, "Fully paid") }
        addUtang("Mang Tonyo", "Bugas ug mantika", 120.0, now - 4 * day)
        customerDao.findByName("Mang Tonyo")?.let { addPayment(it.id, 20.0, now - 2 * day) }
    }

    fun customerName(customerId: Long): Flow<String?> =
        customerDao.observe(customerId).map { it?.name }
}
