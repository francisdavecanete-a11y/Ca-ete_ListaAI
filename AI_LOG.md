# AI Usage Log — ListaAI (ITMSD 1 Final Project)

This log records how AI tools were used while building ListaAI, per the course requirement to document AI assistance. The runtime app also uses the **Google Gemini API** as a core feature (Track B + C); that is the product feature, not the development tooling described here.

## Tooling used during development

- **AI coding assistant** (agentic CLI) for scaffolding, code generation, and build debugging.
- **Google Gemini API** (`gemini-3.8-flash`) inside the app for computer vision and reminder generation.
- **Figma REST API** to read the design (the assistant cannot view images, so node JSON/colors/typography were pulled as text).

## Log

### Entry 1 — Requirements & design extraction
- **Prompt:** Read the ITMSD final project guidelines and the Figma file; extract required deliverables, colors, fonts, spacing, and per-screen layout.
- **AI output:** Summarized the guidelines (native Android APK, Gemini, AI-key security, 48dp targets, demo/log deliverables); produced a palette, type scale, radii, and a 17-frame screen inventory from the Figma node tree.
- **Human check:** Verified color hex values and screen names against the Figma file; confirmed track mapping (B + C).

### Entry 2 — Project scaffold & toolchain
- **Prompt:** Set up a Kotlin + Jetpack Compose Android project that compiles with the installed SDK (no Android Studio).
- **AI output:** Generated Gradle files (AGP 8.5.2, Kotlin 1.9.24, Compose BOM 2024.06.00, Room 2.6.1, KSP), manifest, theme, launcher icons, and a Gradle wrapper.
- **Human check:** Installed SDK packages and a Gradle 8.7 distribution, confirmed `assembleDebug` reaches compilation.

### Entry 3 — Data, security, and AI layers
- **Prompt:** Build a Room data model (customers, transactions, scans), encrypted API-key storage, and a Gemini client for notebook OCR + paningil generation.
- **AI output:** `Models.kt`, `Daos.kt`, `StoreRepository.kt`, `SettingsStore.kt`, `KeyStoreCrypto.kt` (AES/GCM via Android Keystore), `Gemini.kt` (strict JSON `responseSchema`, error kinds, prompts), and `ImageUtils.kt` (EXIF rotate, downscale, Base64).
- **Human check:** Reviewed prompt guardrails (no invented entries, no threats in reminders) and confirmed keys are never hardcoded or logged.

### Entry 4 — UI screens & navigation
- **Prompt:** Implement all Figma screens in Compose matching the brand (Inter, yellow gradient, cream cards) and wire navigation and state.
- **AI output:** `AppViewModel` plus screen composables (Welcome, Home, Add, Scan, Preview, Analyzing, Error, Review, Result, History, Customer, Paningil, Settings) and `ListaNavHost`.
- **Human check:** Fixed two compile errors (missing `DangerRedBorder` color, missing `History` icon import) and adjusted a mislabeled search-field parameter.

### Entry 5 — Build, demo data, docs
- **Prompt:** Build a working APK and add sample data so the app can be demonstrated without a key.
- **AI output:** `assembleDebug` produced `app-debug.apk`; added `seedSampleData()`, a "Load sample data" action, this log, and the README.
- **Human check:** Confirmed the build succeeds and the APK is produced.

## Responsible-use notes

- The Gemini API key is **not** committed to source; it is entered at runtime and stored encrypted with the Android Keystore.
- All AI-generated code was reviewed and compiled locally; the assistant cannot run an emulator, so on-device behavior should be confirmed by the author before submission.
- Prompts in `Gemini.kt` are designed to avoid fabricating entries and to keep reminders respectful and non-threatening.
