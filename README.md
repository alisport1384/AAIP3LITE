# AAIP3LITE
# AAIP3LITE Android Hybrid

Android-first hybrid client for the AAIP3 reasoning, search, RAG, translation and evaluation pipeline.

## V1 scope

- Local `llama.cpp` runtime with Qwen3-4B-Instruct Q4 and a deterministic fallback for unsupported ABIs.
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

The current app has no native libraries, so the two ABI APKs can be byte-identical. They become meaningfully different when a native `llama.cpp` runtime is added.

The project does not contain model weights or secrets. Copy `local.properties.example` to `local.properties` only for local development and never commit it.

## Architecture

See `docs/ARCHITECTURE.md`, `docs/SECURITY.md`, `docs/API_MODE.md`, and `docs/TESTING.md`.

The delivery plan is available in `docs/DELIVERY_PLAN.md` and `docs/DELIVERY_CHECKLIST.md`.

## Model policy

The default arm64 runtime downloads `Qwen3-4B-Instruct-2507-Q4_K_M.gguf` (about 2.4 GB) on first use and runs it through `llama.cpp`. This model is large enough to answer Persian questions coherently; use a Wi-Fi connection for the first run. The 32-bit `armeabi-v7a` build has no native llama.cpp library and uses the deterministic fallback. Candidate models and size limits belong in `docs/MODEL_MANIFEST.json`, not in the APK.
