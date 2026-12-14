# ListaAI

A native Android app that turns a sari-sari store's handwritten **utang** (store-credit) notebook into a clean, searchable digital list using Google Gemini AI. Built for the **ITMSD 1 Final Project**.

> Your sari-sari store utang notebook, made digital.

## What it does

- **Scan a notebook page** with the camera (or gallery) and let Gemini read the names, items, and amounts.
- **Review every entry** before saving — nothing is added to the list automatically.
- **Track balances** per customer, record payments, and mark a customer fully paid.
- **Write "paningil" reminders** in Bisaya, Tagalog, or English, in a friendly or firm tone, then copy or send via SMS.
- **Work offline** for manual entries and all local data. AI only runs when you tap *Analyze* or *Generate*.

## Tracks covered

| Track | How ListaAI satisfies it |
| --- | --- |
| **B — Computer Vision** | Camera/gallery photo → EXIF-corrected, downscaled JPEG → Gemini vision model extracts structured entries via a strict JSON `responseSchema`. |
| **C — Embedded Process AI** | Gemini generates polite, culturally-aware payment reminders (Bisaya/Tagalog/English, friendly/firm) with guardrails against threats or shaming. |

## Screens

Onboarding, Home (empty + populated), Add entry, Scan notebook, Photo preview, Analyzing, Scan error / No API key, Review entries, Scan result, Scan history, Customer detail, Paningil message, Settings.

## Tech stack

- **Language / UI:** Kotlin, Jetpack Compose (Material 3), custom Inter typography and brand theme.
- **Architecture:** single-activity Compose + `AppViewModel` (AndroidViewModel) + `StateFlow`.
- **Persistence:** Room (customers, transactions, scans).
- **Networking:** OkHttp + Gemini `generateContent` REST API.
- **Images:** AndroidX ExifInterface + downscaling, Coil for display.
- **Security:** API key encrypted with the **Android Keystore** (AES/GCM), stored in private SharedPreferences.

| | |
| --- | --- |
| Min SDK | 26 (Android 8.0) |
| Target / Compile SDK | 34 |
| Language | Kotlin 1.9.24 |
| Compose compiler | 1.5.14 |
| AGP / Gradle | 8.5.2 / 8.7 |
| Package | `com.listaai.app` |

## Build & run

Prerequisites: JDK 17, Android SDK with `platforms;android-34` and `build-tools;34.0.0`.

`local.properties` must point at your SDK:

```properties
sdk.dir=C\:\\path\\to\\Android\\Sdk
```

Build the debug APK:

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

Install on a connected device/emulator:

```bash
./gradlew installDebug
# or
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Using the AI

1. Open **Settings**.
2. Paste a Gemini API key (get one from Google AI Studio) and tap **Save key**, then **Test**.
3. The key is encrypted on-device. Use **Remove saved key** to delete it.
4. Default model: `gemini-3.8-flash` (changeable in Settings; `gemini-3.5-flash-lite` is a good fallback if a model is busy).
5. **Optional built-in key:** the build reads `DEFAULT_GEMINI_API_KEY` from a local, git-ignored `secrets.properties` and uses it when no key is saved in Settings. Remove that file (or the line) to force manual entry. Because the key is compiled into the APK, do not distribute that build publicly.
5. No key, or no internet? Turn on **Demo mode** to walk through the whole flow with built-in sample data — clearly labelled "DEMO MODE — NOT LIVE AI".

Sample customers can be loaded from **Settings → Load sample data** or from the empty Home screen.

## How the scan pipeline works

1. Photo is captured to a FileProvider URI or picked from the gallery.
2. `ImageUtils` applies EXIF rotation and downscales to ≤1280 px, then encodes JPEG → Base64.
3. `GeminiClient.analyzeNotebook()` posts to `models/{model}:generateContent` with a `responseSchema` forcing `{ entries[], warning }`.
4. Results become editable drafts in `AppViewModel`; the user fixes anything flagged `needs_check`.
5. Saving writes `Txn` rows (auto-creating customers by case-insensitive name) and marks the scan as saved.

## Project structure

```
app/src/main/java/com/listaai/app/
├── ListaApp.kt              # Application: Room, repository, settings, Gemini client
├── MainActivity.kt          # Edge-to-edge Compose host
├── ai/
│   ├── Gemini.kt            # API client, prompts, response schema, parsing
│   └── ImageUtils.kt        # EXIF rotate, downscale, save, Base64
├── data/
│   ├── Models.kt            # Customer, Txn, ScanRecord, view models
│   ├── Daos.kt              # Room DAOs + AppDatabase
│   ├── StoreRepository.kt   # Balances, payments, save entries, seed data
│   ├── KeyStoreCrypto.kt    # Keystore AES/GCM encryption
│   └── SettingsStore.kt     # Encrypted key, model, demo mode, onboarding
└── ui/
    ├── AppViewModel.kt      # State + AI orchestration
    ├── components/          # Theme primitives, buttons, fields, logo
    ├── nav/ListaNavHost.kt  # Navigation graph
    ├── screens/             # All 13 screen composables
    └── theme/               # Color, Type (Inter), Theme
```

## Privacy

- Customer data, balances, and transactions live only in the local Room database.
- A scanned photo (and, for reminders, the name/balance/language/tone) is sent to Google's Gemini API **only when the user taps Analyze or Generate**.
- The API key never leaves the device except as the auth query parameter to Google's endpoint, and it is stored encrypted with the Android Keystore.

## Known limitations

- Handwriting recognition quality depends on photo clarity and Gemini; every entry is editable by design.
- No cloud sync or multi-device backup.
- Debug build only; no release signing configured.

## Deliverable status

- `assembleDebug` builds successfully to a signed debug APK.
- Demo mode means the full flow can be demonstrated without a key or internet.
