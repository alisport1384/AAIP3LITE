# llama-android AAR

`llama-android-0.1.1.aar` is the MIT-licensed `dev.ffmpegkit-maintained:llama-android:0.1.1` AAR, extended with `armeabi-v7a` native libraries built from the same source.

- Upstream: https://github.com/ffmpegkit-maintained/llama-android
- Engine: llama.cpp
- ABIs: `arm64-v8a`, `armeabi-v7a`
- The AAR contains no model weights and no credentials.

The armeabi-v7a build is a compatibility path. Use the smaller model selected by `AppGraph`; the 4B model does not fit reliably in a 32-bit Android process.
