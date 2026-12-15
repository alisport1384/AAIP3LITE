# AAIP3LITE Android Hybrid

Android-first hybrid client for the AAIP3 reasoning, search, RAG, translation and evaluation pipeline.

## V1 scope

- Local `llama.cpp` runtime with Qwen3-4B-Instruct Q4 on arm64 and Qwen2.5-1.5B-Instruct Q4 on armeabi-v7a.
- Persistent model storage plus download, verify, and GGUF import from device storage.
- Local Persian/English translation adapter.
- Tavily search with SearXNG configured/discovery fallback.
- Local JSONL RAG with approval and retrieval.
- Restricted allowlisted tools; no arbitrary Bash.
- Citation preservation and deterministic quality checks.
- API mode is designed as a provider swap for V2 and is not required for V1.

## Build

Requirements: JDK 17, Android SDK 35, and Gradle 8.9 or newer.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## ABI builds

GitHub Actions builds these ABIs as separate jobs and uploads separate APK artifacts:

```bash
./gradlew :app:assembleDebug -PtargetAbi=arm64-v8a
./gradlew :app:assembleDebug -PtargetAbi=armeabi-v7a
```

The workflow is `.github/workflows/build-android.yml`. It runs on pushes to `main`, pull requests, and manual dispatch.

The local AAR contains native `llama.cpp` libraries for both ABIs. The arm64 APK uses the 4B model; the armeabi-v7a APK uses the smaller 1.5B compatibility model.

The project does not contain model weights or secrets. Copy `local.properties.example` to `local.properties` only for local development and never commit it.

## Architecture

See `docs/ARCHITECTURE.md`, `docs/MODEL_MANAGEMENT.md`, `docs/BUILD_AND_RELEASE.md`, `docs/TROUBLESHOOTING.md`, `docs/SECURITY.md`, `docs/API_MODE.md`, and `docs/TESTING.md`.

The delivery plan is available in `docs/DELIVERY_PLAN.md` and `docs/DELIVERY_CHECKLIST.md`.

## Model policy

On arm64, the app downloads `Qwen3-4B-Instruct-2507-Q4_K_M.gguf` (about 2.4 GB) on first use. On armeabi-v7a, it uses the smaller `Qwen2.5-1.5B-Instruct Q4` model because 32-bit Android processes cannot reliably load the 4B model. The model is saved under the app's private `files/models` directory and is reused on later runs; the UI also supports importing a GGUF already stored on the device. Use Wi-Fi for the first download.
