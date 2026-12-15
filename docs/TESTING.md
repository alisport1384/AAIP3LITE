# Testing

## Unit tests

- Translation preserves unknown text and translates common terms.
- RAG proposal is hidden until approval.
- Allowlisted tool routing rejects shell commands.
- Citation builder preserves URLs.
- Quality evaluator reports missing or malformed citations.

## Device tests

- Startup works with no network and no model file.
- The model status shows saved, missing, and downloaded states.
- Download progress shows percentage, bytes, speed, and ETA.
- A completed download is reused without a second network request.
- GGUF import from device storage replaces the active model after validation.
- Search failure falls back without blocking the UI.
- Persian/English input is usable on low-memory devices.
- App-private RAG survives process restart.
- No credential appears in logs, screenshots, exported APK, or source control.
- arm64 APK contains `lib/arm64-v8a/libllama_jni.so`.
- armeabi-v7a APK contains `lib/armeabi-v7a/libllama_jni.so`.

## Benchmarks

Measure cold start, model download, first token, full response, peak RAM, battery use, and storage use on:

- one 4 GB RAM low-end device;
- one 6–8 GB RAM mid-range device;
- one high-end device.

## ABI checks

```bash
unzip -l app/build/outputs/apk/debug/app-arm64-v8a-debug.apk | grep 'lib/arm64-v8a'
unzip -l app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk | grep 'lib/armeabi-v7a'
```
