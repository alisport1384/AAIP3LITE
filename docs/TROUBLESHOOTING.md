# Troubleshooting

## The app shows no answer

- Open `Model status`.
- If the model is missing, use `Download / verify model`.
- Wait for the first download to finish.
- On arm64, expect about 2.4 GB; on armeabi-v7a, about 1.1 GB.
- If the model is present but inference fails, collect the error shown in `Output`.

## The app falls back to `local-deterministic-fallback`

This happens when the device ABI is not supported by the packaged native runtime. Install the APK matching the device ABI:

- modern phones: `arm64-v8a`;
- old 32-bit phones: `armeabi-v7a`.

## Download is slow

- Use Wi-Fi.
- Keep the app in the foreground during the first download.
- Check free storage; the model needs its full size plus temporary space.

## Search backend is `none`

The reasoning model can still answer from its own knowledge. For live web sources, enter a Tavily key or a SearXNG URL in the settings area.

## Arabic or Persian text looks wrong

The local translation engine is a lightweight phrase fallback. Use the reasoning model directly for Persian answers, and connect a dedicated translation model in V2 for production-quality translation.

## Crash on model load

- Confirm the APK ABI matches the device.
- Confirm enough free RAM is available.
- On 32-bit devices, use the armeabi-v7a APK and the 1.5B compatibility model.
- Clear app data and download the model again if the file is corrupted.
