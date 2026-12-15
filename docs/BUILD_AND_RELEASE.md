# Build and Release

## Requirements

- JDK 17
- Android SDK 35
- NDK only if rebuilding the local llama AAR
- Gradle Wrapper included in the repository

## Local build

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```

## ABI-specific builds

```bash
./gradlew :app:assembleDebug -PtargetAbi=arm64-v8a
./gradlew :app:assembleDebug -PtargetAbi=armeabi-v7a
```

Outputs:

```text
app/build/outputs/apk/debug/app-arm64-v8a-debug.apk
app/build/outputs/apk/debug/app-armeabi-v7a-debug.apk
```

## GitHub Actions

`.github/workflows/build-android.yml` runs on:

- pushes to `main`;
- pull requests;
- manual `workflow_dispatch`.

It builds one job per ABI and uploads:

- `AAIP3LITE-arm64-v8a-debug.apk`
- `AAIP3LITE-armeabi-v7a-debug.apk`

## Native runtime

The local AAR is:

```text
app/libs/llama-android-0.1.1.aar
```

It contains native `llama.cpp` libraries for both ABIs. Rebuild it only when upgrading the engine; see `app/libs/README.md`.

## Signing

Debug APKs are for testing. For distribution:

1. Create a private keystore outside the repository.
2. Add signing configuration through environment variables or `local.properties`.
3. Build a signed AAB:

```bash
./gradlew :app:bundleRelease
```

4. Never commit the keystore, passwords, or signing output.
