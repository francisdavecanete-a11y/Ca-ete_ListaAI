package com.listaai.app.ai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.random.Random

enum class GeminiErrorKind { NO_KEY, NETWORK, SERVER, PARSE }

class GeminiException(val kind: GeminiErrorKind, override val message: String) : Exception(message)

data class ParsedEntry(
    val name: String,
    val item: String,
    val amount: Double,
    val dateMillis: Long,
    val needsCheck: Boolean,
)

data class ScanResult(
    val entries: List<ParsedEntry>,
    val warning: String,
)

class GeminiClient(
    private val apiKeyProvider: () -> String?,
    private val modelProvider: () -> String,
) {
    private val http = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .build()

    suspend fun analyzeNotebook(jpegBase64: String): ScanResult = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", Prompts.SCAN_SYSTEM))))
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().apply {
                    put(JSONObject().put("text", Prompts.SCAN_PROMPT))
                    put(JSONObject().put("inline_data", JSONObject()
                        .put("mime_type", "image/jpeg")
                        .put("data", jpegBase64)))
                })
            ))
            put("generationConfig", JSONObject()
                .put("temperature", 0.2)
                .put("maxOutputTokens", 4096)
                .put("responseMimeType", "application/json")
                .put("responseSchema", scanSchema()))
        }
        val root = call(apiKeyProvider(), modelProvider(), body)
        parseScan(cleanJson(extractText(root)))
    }

    suspend fun generatePaningil(
        customerName: String,
        balance: Double,
        language: String,
        tone: String,
        attempt: Int = 1,
        previous: List<String> = emptyList(),
    ): String = withContext(Dispatchers.IO) {
        val body = JSONObject().apply {
            put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", Prompts.PANINGIL_SYSTEM))))
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", Prompts.paningilPrompt(customerName, balance, language, tone, attempt, previous))))
            ))
            put("generationConfig", JSONObject()
                .put("temperature", 1.0)
                .put("topP", 0.95)
                .put("seed", Random.nextInt(1, Int.MAX_VALUE))
                .put("maxOutputTokens", 2048))
        }
        val root = call(apiKeyProvider(), modelProvider(), body)
        extractText(root).trim().trim('"').trim()
    }

    suspend fun testConnection(key: String, model: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", "Reply with the single word: OK")))
                ))
                put("generationConfig", JSONObject().put("maxOutputTokens", 8))
            }
            call(key, model, body)
            Result.success(Unit)
        } catch (e: GeminiException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun call(rawKey: String?, rawModel: String, body: JSONObject): JSONObject {
        val key = rawKey?.trim().orEmpty()
        if (key.isEmpty()) throw GeminiException(GeminiErrorKind.NO_KEY, "No Gemini API key set.")

        val primary = rawModel.trim().ifEmpty { "gemini-3.8-flash" }
        val models = LinkedHashSet<String>().apply {
            add(primary)
            add("gemini-3.8-flash")
            add("gemini-3.5-flash-lite")
            add("gemini-3.1-flash-lite")
            add("gemini-flash-lite-latest")
            add("gemini-3.5-flash")
        }.toList()

        var lastMessage = "Gemini is busy right now. Please try again in a moment."

        for ((modelIndex, model) in models.withIndex()) {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$key"
            val request = Request.Builder()
                .url(url)
                .post(body.toString().toRequestBody("application/json".toMediaType()))
                .build()

            for (attempt in 0..2) {
                val response = try {
                    http.newCall(request).execute()
                } catch (e: IOException) {
                    if (attempt < 2) {
                        Thread.sleep(700L * (attempt + 1))
                        continue
                    }
                    if (modelIndex == models.lastIndex) {
                        throw GeminiException(GeminiErrorKind.NETWORK, "Network error. Check your connection and try again.")
                    }
                    break
                }

                var retry = false
                try {
                    val text = response.body?.string().orEmpty()
                    if (response.isSuccessful) {
                        return try {
                            JSONObject(text)
                        } catch (e: Exception) {
                            throw GeminiException(GeminiErrorKind.PARSE, "Could not read the AI response.")
                        }
                    }
                    lastMessage = when (response.code) {
                        400 -> "Request rejected. Check the API key and model name."
                        401, 403 -> "The API key is invalid or not allowed for this model."
                        404 -> "Model not found. Check the model name in Settings."
                        429 -> "Free AI quota used up. Try again later, or use another key in Settings."
                        in 500..599 -> "Gemini is busy right now. Please try again in a moment."
                        else -> "AI request failed (HTTP ${response.code})."
                    }
                    when {
                        response.code in 500..599 && attempt < 2 -> retry = true
                        (response.code in 500..599 || response.code == 429) && modelIndex < models.lastIndex -> Unit
                        else -> throw GeminiException(GeminiErrorKind.SERVER, lastMessage)
                    }
                } finally {
                    response.close()
                }

                if (retry) {
                    Thread.sleep(900L * (attempt + 1))
                } else {
                    break
                }
            }
        }
        throw GeminiException(GeminiErrorKind.SERVER, lastMessage)
    }

    private fun extractText(root: JSONObject): String {
        val candidates = root.optJSONArray("candidates")
            ?: throw GeminiException(GeminiErrorKind.PARSE, "No response from the AI.")
        if (candidates.length() == 0) {
            val reason = root.optJSONObject("promptFeedback")?.optString("blockReason").orEmpty()
            val msg = if (reason.isNotEmpty()) "The request was blocked ($reason)." else "The AI returned no response."
            throw GeminiException(GeminiErrorKind.SERVER, msg)
        }
        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")
            ?.optJSONArray("parts")
            ?: throw GeminiException(GeminiErrorKind.PARSE, "The AI response was empty.")
        val builder = StringBuilder()
        for (i in 0 until parts.length()) {
            builder.append(parts.getJSONObject(i).optString("text", ""))
        }
        return builder.toString()
    }

    private fun cleanJson(raw: String): String {
        var s = raw.trim()
        if (s.startsWith("```")) {
            s = s.removePrefix("```json").removePrefix("```").trim()
            if (s.endsWith("```")) s = s.dropLast(3).trim()
        }
        return s
    }

    private fun parseScan(json: String): ScanResult {
        val root = try {
            JSONObject(json)
        } catch (e: Exception) {
            throw GeminiException(GeminiErrorKind.PARSE, "The AI did not return valid JSON.")
        }
        val entriesArray = root.optJSONArray("entries") ?: JSONArray()
        val entries = ArrayList<ParsedEntry>()
        for (i in 0 until entriesArray.length()) {
            val o = entriesArray.optJSONObject(i) ?: continue
            val name = o.optString("name").trim()
            if (name.isEmpty() && parseAmount(o) <= 0.0) continue
            entries.add(
                ParsedEntry(
                    name = name,
                    item = o.optString("item").trim(),
                    amount = parseAmount(o),
                    dateMillis = parseDate(o.optString("date")),
                    needsCheck = o.optBoolean("needs_check", false),
                )
            )
        }
        return ScanResult(entries, root.optString("warning").trim())
    }

    private fun parseAmount(obj: JSONObject): Double {
        return when (val v = obj.opt("amount")) {
            is Number -> v.toDouble()
            is String -> v.replace(Regex("[^0-9.]"), "").toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
    }

    private fun parseDate(raw: String): Long {
        val s = raw.trim()
        if (s.isEmpty()) return System.currentTimeMillis()
        val formats = listOf("yyyy-MM-dd", "dd/MM/yyyy", "MM/dd/yyyy", "dd-MM-yyyy")
        for (f in formats) {
            try {
                val parsed = SimpleDateFormat(f, Locale.US).apply { isLenient = false }.parse(s)
                if (parsed != null) return parsed.time
            } catch (_: Exception) {
            }
        }
        return System.currentTimeMillis()
    }

    private fun scanSchema(): JSONObject = JSONObject().apply {
        put("type", "OBJECT")
        put("properties", JSONObject().apply {
            put("entries", JSONObject().apply {
                put("type", "ARRAY")
                put("items", JSONObject().apply {
                    put("type", "OBJECT")
                    put("properties", JSONObject().apply {
                        put("name", JSONObject().put("type", "STRING"))
                        put("item", JSONObject().put("type", "STRING"))
                        put("amount", JSONObject().put("type", "NUMBER"))
                        put("date", JSONObject().put("type", "STRING"))
                        put("needs_check", JSONObject().put("type", "BOOLEAN"))
                    })
                    put("required", JSONArray().put("name").put("amount"))
                })
            })
            put("warning", JSONObject().put("type", "STRING"))
        })
        put("required", JSONArray().put("entries"))
    }
}

object Prompts {
    const val SCAN_SYSTEM =
        "You are ListaAI, a careful assistant for a Philippine sari-sari store owner. " +
            "You read photographed handwritten utang (credit) notebook pages and extract credit entries accurately."

    const val SCAN_PROMPT =
        "This image is a photo of a handwritten utang (store credit) notebook page. " +
            "Extract every credit entry you can read.\n" +
            "Rules:\n" +
            "- Return ONLY JSON that matches the schema.\n" +
            "- name: the customer's name exactly as written (keep Filipino/Bisaya names as-is).\n" +
            "- item: what they bought, e.g. \"1 kilo bugas\". Use an empty string if not shown.\n" +
            "- amount: a number only, in Philippine pesos, no currency symbol or commas. If unclear, give your best guess.\n" +
            "- date: ISO yyyy-MM-dd if a date is written, otherwise an empty string.\n" +
            "- needs_check: true if the name or amount is blurry or uncertain.\n" +
            "- warning: one short sentence naming entries that need checking, otherwise an empty string.\n" +
            "Never invent entries and never merge two different names. " +
            "If the page is not an utang list, return an empty entries array and a warning."

    const val PANINGIL_SYSTEM =
        "You write short, polite payment-reminder (paningil) messages for a Philippine sari-sari store owner " +
            "to send to a customer. Messages are warm, respectful, and never threatening."

    fun paningilPrompt(
        name: String,
        balance: Double,
        language: String,
        tone: String,
        attempt: Int = 1,
        previous: List<String> = emptyList(),
    ): String {
        val amount = String.format(Locale.US, "%.2f", balance)
        val base = "Customer name: $name\n" +
            "Outstanding balance: PHP $amount\n" +
            "Language: $language (write entirely in $language, do not mix languages)\n" +
            "Tone: $tone\n" +
            "Rules:\n" +
            "- 1 to 3 short sentences.\n" +
            "- Mention the exact balance as PHP $amount.\n" +
            "- Do not shame, threaten, or mention legal action.\n" +
            "- Address the customer by name; no placeholders.\n" +
            "- Return only the message text, with no quotes and no preamble.\n" +
            "- This is variation $attempt; use fresh, natural wording.\n"
        val variation = if (previous.isEmpty()) {
            ""
        } else {
            val listed = previous.takeLast(30).joinToString("\n") { "- \"$it\"" }
            "You have already written these messages before:\n$listed\n" +
                "Write a completely NEW message that is clearly different from EVERY message above. " +
                "Change the opening words, sentence structure, and phrasing. " +
                "Do not repeat or closely copy any of them.\n"
        }
        return base + variation
    }
}
