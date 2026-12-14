package com.listaai.app.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.listaai.app.ListaApp
import com.listaai.app.ai.GeminiErrorKind
import com.listaai.app.ai.GeminiException
import com.listaai.app.ai.ImageUtils
import com.listaai.app.ai.ParsedEntry
import com.listaai.app.ai.ScanResult
import com.listaai.app.data.CustomerBalance
import com.listaai.app.data.NewEntry
import com.listaai.app.data.ScanRecord
import com.listaai.app.data.Stats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.atomic.AtomicLong

data class EntryDraft(
    val key: Long,
    val name: String,
    val item: String,
    val amount: String,
    val dateMillis: Long,
    val needsCheck: Boolean = false,
)

sealed interface AnalyzeState {
    data object Idle : AnalyzeState
    data object Analyzing : AnalyzeState
    data class Success(val scanId: Long, val saved: Boolean) : AnalyzeState
    data class Error(val kind: GeminiErrorKind, val message: String) : AnalyzeState
}

data class PaningilState(
    val customerId: Long = 0,
    val name: String = "",
    val balance: Double = 0.0,
    val language: String = "Bisaya",
    val tone: String = "Friendly",
    val generating: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val attempt: Int = 0,
    val history: List<String> = emptyList(),
)

sealed interface TestState {
    data object Idle : TestState
    data object Testing : TestState
    data object Ok : TestState
    data class Fail(val message: String) : TestState
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as ListaApp).repository
    private val settings = (app as ListaApp).settings
    private val gemini = (app as ListaApp).gemini

    private val context = app.applicationContext

    val customers: StateFlow<List<CustomerBalance>> =
        repo.observeCustomers().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stats: StateFlow<Stats> =
        repo.observeStats().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Stats())

    val scans: StateFlow<List<ScanRecord>> =
        repo.observeScans().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val demoMode = settings.demoMode
    val hasKey = settings.hasKey
    val model = settings.model

    private val _keyTest = MutableStateFlow<TestState>(TestState.Idle)
    val keyTest: StateFlow<TestState> = _keyTest

    private val keyCounter = AtomicLong(1)

    private val _scanUri = MutableStateFlow<Uri?>(null)
    val scanUri: StateFlow<Uri?> = _scanUri

    private val _scanDraft = MutableStateFlow<List<EntryDraft>>(emptyList())
    val scanDraft: StateFlow<List<EntryDraft>> = _scanDraft

    private val _scanWarning = MutableStateFlow("")
    val scanWarning: StateFlow<String> = _scanWarning

    private val _scanImagePath = MutableStateFlow("")
    val scanImagePath: StateFlow<String> = _scanImagePath

    private val _analyzeState = MutableStateFlow<AnalyzeState>(AnalyzeState.Idle)
    val analyzeState: StateFlow<AnalyzeState> = _analyzeState

    private var lastScanId: Long = 0
    private var lastScanSaved: Boolean = false

    private val _paningil = MutableStateFlow(PaningilState())
    val paningil: StateFlow<PaningilState> = _paningil

    fun observeCustomerDetail(id: Long) = repo.observeCustomerDetail(id)

    // ---------------------------------------------------------------- scanning

    fun setScanUri(uri: Uri?) {
        _scanUri.value = uri
    }

    fun resetScan() {
        _scanUri.value = null
        _scanDraft.value = emptyList()
        _scanWarning.value = ""
        _scanImagePath.value = ""
        _analyzeState.value = AnalyzeState.Idle
        lastScanId = 0
        lastScanSaved = false
    }

    fun resetAnalyzeState() {
        _analyzeState.value = AnalyzeState.Idle
    }

    fun analyzeImage(uri: Uri?) {
        _analyzeState.value = AnalyzeState.Analyzing
        viewModelScope.launch {
            try {
                var imagePath = ""
                var base64: String? = null
                if (uri != null) {
                    val bitmap = withContext(Dispatchers.IO) { ImageUtils.loadForUpload(context, uri) }
                    if (bitmap != null) {
                        runCatching {
                            val file = withContext(Dispatchers.IO) { ImageUtils.saveScanImage(context, bitmap) }
                            imagePath = file.absolutePath
                        }
                        if (!settings.demoMode.value) {
                            base64 = withContext(Dispatchers.IO) { ImageUtils.toBase64Jpeg(bitmap) }
                        }
                        bitmap.recycle()
                    }
                }

                val result: ScanResult = if (settings.demoMode.value) {
                    delay(1400)
                    demoScanResult()
                } else {
                    val key = settings.readApiKey()
                    if (key.isNullOrBlank()) {
                        _analyzeState.value = AnalyzeState.Error(
                            GeminiErrorKind.NO_KEY,
                            "No Gemini API key set. Add your key in Settings, or turn on Demo Mode.",
                        )
                        return@launch
                    }
                    if (base64 == null) {
                        _analyzeState.value = AnalyzeState.Error(
                            GeminiErrorKind.PARSE,
                            "Could not read that photo. Try another image or enter the entry manually.",
                        )
                        return@launch
                    }
                    gemini.analyzeNotebook(base64)
                }

                val scanId = repo.addScan(
                    ScanRecord(
                        createdAt = System.currentTimeMillis(),
                        imagePath = imagePath,
                        entriesJson = serialize(result.entries),
                        saved = false,
                        warning = result.warning,
                        entryCount = result.entries.size,
                    )
                )
                lastScanId = scanId
                lastScanSaved = false
                _scanImagePath.value = imagePath
                _scanWarning.value = result.warning
                _scanDraft.value = result.entries.map { it.toDraft(keyCounter.getAndIncrement()) }
                _analyzeState.value = AnalyzeState.Success(scanId, false)
            } catch (e: GeminiException) {
                _analyzeState.value = AnalyzeState.Error(e.kind, e.message)
            } catch (e: Exception) {
                _analyzeState.value = AnalyzeState.Error(
                    GeminiErrorKind.SERVER,
                    "Something went wrong while reading the page. Please try again.",
                )
            }
        }
    }

    fun openScanForReview(scan: ScanRecord) {
        lastScanId = scan.id
        lastScanSaved = scan.saved
        _scanImagePath.value = scan.imagePath
        _scanWarning.value = scan.warning
        _scanDraft.value = deserialize(scan.entriesJson)
    }

    fun updateDraft(key: Long, transform: (EntryDraft) -> EntryDraft) {
        _scanDraft.value = _scanDraft.value.map { if (it.key == key) transform(it) else it }
    }

    fun removeDraft(key: Long) {
        _scanDraft.value = _scanDraft.value.filterNot { it.key == key }
    }

    fun addDraft() {
        _scanDraft.value = _scanDraft.value + EntryDraft(
            key = keyCounter.getAndIncrement(),
            name = "",
            item = "",
            amount = "",
            dateMillis = System.currentTimeMillis(),
            needsCheck = false,
        )
    }

    suspend fun saveDraft(): Long {
        val entries = _scanDraft.value.mapNotNull { draft ->
            val amount = draft.amount.replace(",", "").toDoubleOrNull() ?: 0.0
            if (draft.name.isBlank() || amount <= 0.0) null
            else NewEntry(draft.name.trim(), draft.item.trim(), amount, draft.dateMillis)
        }
        repo.saveEntries(entries, if (lastScanId > 0) lastScanId else null)
        lastScanSaved = true
        return lastScanId
    }

    val currentScanSaved: Boolean get() = lastScanSaved

    fun scanImagePathValue(): String = _scanImagePath.value

    // ---------------------------------------------------------------- paningil

    fun openPaningil(customerId: Long, name: String, balance: Double) {
        _paningil.value = PaningilState(customerId = customerId, name = name, balance = balance)
    }

    fun setPaningilLanguage(language: String) {
        _paningil.value = _paningil.value.copy(language = language)
    }

    fun setPaningilTone(tone: String) {
        _paningil.value = _paningil.value.copy(tone = tone)
    }

    fun updatePaningilMessage(text: String) {
        _paningil.value = _paningil.value.copy(message = text)
    }

    fun generatePaningil() {
        viewModelScope.launch {
            val current = _paningil.value
            val avoid = (current.history + listOfNotNull(current.message))
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            val attempt = current.attempt + 1
            _paningil.value = current.copy(generating = true, error = null, attempt = attempt)
            try {
                val text = if (settings.demoMode.value) {
                    delay(1200)
                    demoPaningil(current.name, current.balance, current.language, current.tone, attempt, avoid)
                } else {
                    if (settings.readApiKey().isNullOrBlank()) {
                        throw GeminiException(
                            GeminiErrorKind.NO_KEY,
                            "No Gemini API key set. Add your key in Settings, or turn on Demo Mode.",
                        )
                    }
                    var candidate = gemini.generatePaningil(
                        current.name,
                        current.balance,
                        current.language,
                        current.tone,
                        attempt = attempt,
                        previous = avoid,
                    )
                    var guard = 0
                    while (isDuplicatePaningil(candidate, avoid) && guard < 2) {
                        guard++
                        candidate = gemini.generatePaningil(
                            current.name,
                            current.balance,
                            current.language,
                            current.tone,
                            attempt = attempt,
                            previous = avoid + candidate,
                        )
                    }
                    candidate
                }
                val history = (avoid + text)
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                _paningil.value = _paningil.value.copy(generating = false, message = text, history = history)
            } catch (e: GeminiException) {
                _paningil.value = _paningil.value.copy(generating = false, error = e.message)
            } catch (e: Exception) {
                _paningil.value = _paningil.value.copy(
                    generating = false,
                    error = "Could not write the message. Please try again.",
                )
            }
        }
    }

    // ---------------------------------------------------------------- mutations

    suspend fun addManualEntry(name: String, item: String, amount: Double, dateMillis: Long): Boolean {
        if (name.isBlank() || amount <= 0.0) return false
        repo.addUtang(name, item, amount, dateMillis)
        return true
    }

    suspend fun addPayment(customerId: Long, amount: Double, dateMillis: Long) {
        if (amount <= 0.0) return
        repo.addPayment(customerId, amount, dateMillis)
    }

    suspend fun markFullyPaid(customerId: Long) {
        repo.markFullyPaid(customerId, System.currentTimeMillis())
    }

    suspend fun deleteCustomer(customerId: Long) {
        repo.deleteCustomer(customerId)
    }

    suspend fun deleteScan(scan: ScanRecord) {
        runCatching {
            if (scan.imagePath.isNotBlank()) java.io.File(scan.imagePath).delete()
        }
        repo.deleteScan(scan.id)
    }

    suspend fun deleteAllData() {
        repo.clearAllData()
    }

    suspend fun seedSampleData() {
        repo.seedSampleData()
    }

    // ---------------------------------------------------------------- settings

    fun saveApiKey(key: String) {
        settings.saveApiKey(key)
        _keyTest.value = TestState.Idle
    }

    fun clearApiKey() {
        settings.clearApiKey()
        _keyTest.value = TestState.Idle
    }

    fun setModel(value: String) = settings.setModel(value)

    fun setDemoMode(enabled: Boolean) = settings.setDemoMode(enabled)

    fun testApiKey(key: String) {
        _keyTest.value = TestState.Testing
        viewModelScope.launch {
            val result = gemini.testConnection(key.trim(), settings.model.value)
            _keyTest.value = result.fold(
                onSuccess = { TestState.Ok },
                onFailure = { TestState.Fail(it.message ?: "Connection failed.") },
            )
        }
    }

    fun markOnboarded() = settings.setOnboarded()

    fun isOnboarded(): Boolean = settings.isOnboarded()

    // ---------------------------------------------------------------- helpers

    private fun ParsedEntry.toDraft(key: Long) = EntryDraft(
        key = key,
        name = name,
        item = item,
        amount = if (amount == 0.0) "" else trimAmount(amount),
        dateMillis = dateMillis,
        needsCheck = needsCheck,
    )

    private fun trimAmount(value: Double): String =
        if (value == value.toLong().toDouble()) value.toLong().toString() else String.format("%.2f", value)

    private fun serialize(entries: List<ParsedEntry>): String {
        val array = JSONArray()
        entries.forEach { e ->
            array.put(
                JSONObject()
                    .put("name", e.name)
                    .put("item", e.item)
                    .put("amount", e.amount)
                    .put("date", e.dateMillis)
                    .put("needsCheck", e.needsCheck)
            )
        }
        return array.toString()
    }

    private fun deserialize(json: String): List<EntryDraft> {
        val list = ArrayList<EntryDraft>()
        runCatching {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                list.add(
                    EntryDraft(
                        key = keyCounter.getAndIncrement(),
                        name = o.optString("name"),
                        item = o.optString("item"),
                        amount = trimAmount(o.optDouble("amount", 0.0)),
                        dateMillis = o.optLong("date", System.currentTimeMillis()),
                        needsCheck = o.optBoolean("needsCheck", false),
                    )
                )
            }
        }
        return list
    }

    private fun demoScanResult() = ScanResult(
        entries = listOf(
            ParsedEntry("Nang Maria", "1 kilo bugas", 55.0, System.currentTimeMillis(), false),
            ParsedEntry("Tatay Ben", "2 lata sardinas", 48.5, System.currentTimeMillis(), false),
            ParsedEntry("Aling Rosa", "Sabon", 32.0, System.currentTimeMillis(), true),
        ),
        warning = "One entry was blurry - please double-check Aling Rosa.",
    )

    private fun normalizePaningil(text: String): String =
        text.lowercase().replace(Regex("[^a-z0-9]"), "")

    private fun isDuplicatePaningil(candidate: String, avoid: List<String>): Boolean {
        val norm = normalizePaningil(candidate)
        if (norm.isEmpty()) return false
        return avoid.any { normalizePaningil(it) == norm }
    }

    private fun demoPaningil(
        name: String,
        balance: Double,
        language: String,
        tone: String,
        attempt: Int,
        avoid: List<String>,
    ): String {
        val amount = String.format(java.util.Locale.US, "%.2f", balance)
        val firm = tone.contains("Firm", ignoreCase = true)

        val openers: List<String>
        val bodies: List<String>
        val closings: List<String>
        when (language) {
            "Tagalog" -> {
                openers = listOf("Magandang araw", "Kumusta", "Magandang umaga", "Magandang hapon", "Hi", "Hello")
                bodies = if (firm) listOf(
                    "Paalala po na ₱$amount pa ang natitirang balanse ninyo sa aming tindahan.",
                    "Pakisettle na po ang ₱$amount na utang ninyo sa tindahan sa lalong madaling panahon.",
                    "Ito po ay paalala tungkol sa ₱$amount na hindi pa nababayaran sa tindahan.",
                    "Hinihiling ko po na mabayaran na ang ₱$amount na balanse ninyo sa tindahan.",
                    "May natitira pa pong ₱$amount na dapat bayaran sa aming tindahan.",
                ) else listOf(
                    "Paalala lang po na may natitirang ₱$amount na utang sa aming tindahan.",
                    "Gusto ko lang pong ipaalala ang ₱$amount na balanse ninyo sa tindahan.",
                    "Maliit na paalala lang po tungkol sa ₱$amount na utang ninyo sa tindahan.",
                    "Kumustahin ko lang po kayo at ipaalala ang ₱$amount na balanse sa tindahan.",
                    "Naaalala ko lang po kayo tungkol sa ₱$amount na utang sa tindahan.",
                )
                closings = if (firm) listOf(
                    "Salamat po sa inyong agarang pagtugon.",
                    "Pakiaksyunan po ito sa lalong madaling panahon. Salamat.",
                    "Inaasahan ko po ang inyong kooperasyon. Maraming salamat.",
                    "Salamat po at sana ay maayos ito sa lalong madaling panahon.",
                ) else listOf(
                    "Bayaran po kapag kaya. Maraming salamat!",
                    "Salamat po sa inyong pang-unawa.",
                    "Salamat po at ingat kayo palagi.",
                    "Salamat po sa pag-unawa at kooperasyon.",
                    "Maraming salamat po!",
                )
            }
            "English" -> {
                openers = listOf("Good day", "Hello", "Hi", "Good morning", "Good afternoon", "Hey")
                bodies = if (firm) listOf(
                    "This is a reminder that your remaining balance at our store is ₱$amount.",
                    "Please settle your ₱$amount balance at our store at your earliest convenience.",
                    "We would like to follow up on your ₱$amount unpaid balance at our store.",
                    "Kindly pay your outstanding ₱$amount balance at our store as soon as possible.",
                    "Your account still shows an unpaid balance of ₱$amount at our store.",
                ) else listOf(
                    "Just a gentle reminder that you still have a ₱$amount balance at our store.",
                    "I wanted to remind you about your ₱$amount balance at our store.",
                    "A quick reminder about the ₱$amount you still owe at our store.",
                    "Hope you're doing well - a small reminder about your ₱$amount balance at our store.",
                    "Whenever you have a moment, please remember your ₱$amount balance at our store.",
                )
                closings = if (firm) listOf(
                    "Thank you for your prompt attention to this.",
                    "Please act on this at your earliest convenience. Thank you.",
                    "Thank you for your cooperation.",
                    "We appreciate your immediate attention. Thank you.",
                ) else listOf(
                    "No rush - pay whenever you can. Thank you!",
                    "Thank you for your understanding.",
                    "Thanks so much, and take care!",
                    "We appreciate your cooperation. Thank you!",
                    "Thank you very much!",
                )
            }
            else -> {
                openers = listOf("Maayong adlaw", "Kumusta", "Maayong buntag", "Maayong hapon", "Hi", "Maayong gabii")
                bodies = if (firm) listOf(
                    "Pahinumdom lang nga ₱$amount ang nahabilin nimong utang sa among tindahan.",
                    "Palihog na gyud og bayad sa imong ₱$amount nga utang sa tindahan sa pinakadali nga panahon.",
                    "Gisundan nako ang imong ₱$amount nga wala pa mabayri sa among tindahan.",
                    "Kinahanglan na nato ma-settle ang ₱$amount nga balanse nimo sa tindahan.",
                    "Naa pa kay ₱$amount nga dapat bayran sa among tindahan.",
                ) else listOf(
                    "Pahinumdom lang nga naa pa kay utang nga ₱$amount sa among tindahan.",
                    "Gihapit lang tika aron mahinumdoman ang ₱$amount nga balanse nimo sa tindahan.",
                    "Gusto lang nako ipahibalo nga ₱$amount pa ang nahabilin nimong bayronon sa tindahan.",
                    "Quick reminder lang nga ₱$amount ang balance nimo sa among tindahan.",
                    "Kumusta ka? Pahinumdom lang sa ₱$amount nga utang nimo sa tindahan.",
                )
                closings = if (firm) listOf(
                    "Salamat sa imong pagtagad niini nga butang.",
                    "Palihog aksyoni kini sa labing madali. Salamat.",
                    "Salamat sa imong kooperasyon.",
                    "Gipasalamatan nako ang imong agarong pagtagad. Salamat.",
                ) else listOf(
                    "Palihog lang bayad kung makaya na nimo. Salamat kaayo!",
                    "Daghang salamat ug amping kanunay.",
                    "Bayri lang kung makalugar ka. Salamat!",
                    "Hinaut maayo ra ka pirmi. Salamat sa pagsabot.",
                    "Salamat kaayo sa imong pagsabot!",
                )
            }
        }

        val total = openers.size * bodies.size * closings.size
        val avoidNorm = avoid.map { normalizePaningil(it) }.toSet()
        val start = (((attempt - 1) % total) + total) % total
        for (step in 0 until total) {
            val combo = (start + step) % total
            val oi = combo / (bodies.size * closings.size)
            val rem = combo % (bodies.size * closings.size)
            val bi = rem / closings.size
            val ci = rem % closings.size
            val greeting = if (firm) "${openers[oi]} $name. " else "${openers[oi]} $name! "
            val msg = greeting + bodies[bi] + " " + closings[ci]
            if (normalizePaningil(msg) !in avoidNorm) return msg
        }
        val greeting = if (firm) "${openers[0]} $name. " else "${openers[0]} $name! "
        return greeting + bodies[0] + " " + closings[0] + " (" + (avoid.size + 1) + ")"
    }
}
