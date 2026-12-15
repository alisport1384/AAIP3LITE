# Model Management

## Storage

Models are stored in app-private storage:

```text
/data/data/com.aaip3.lite/files/models/
```

The app does not bundle model weights in the APK. A valid model is reused on every later run. It is deleted only when the user clears app data or uninstalls the app.

## Default models

| ABI | Model | Approx. size | Why |
|---|---|---:|---|
| `arm64-v8a` | `Qwen3-4B-Instruct-2507-Q4_K_M` | 2.4 GB | Best Persian answer quality in the current test set |
| `armeabi-v7a` | `Qwen2.5-1.5B-Instruct-Q4_K_M` | 1.1 GB | Fits in a 32-bit process; lower quality than arm64 |

The 4B model is not used on 32-bit Android because the process address space and memory limits make loading unreliable.

## Download

The first run downloads the model from Hugging Face. The UI shows:

- percentage;
- downloaded and total bytes;
- transfer speed;
- estimated remaining time;
- destination path.

The download is written to a temporary `.part` file and renamed only after the minimum size check passes. An interrupted download is retried from the start on the next attempt.

## Import from device

Use `Import GGUF from device` to select an existing `.gguf` file with Android's document picker. The app copies it into private storage and validates its minimum size before activating it.

Importing a file for the wrong ABI is not automatically detected. Use the model named in `Model status`.

## Verify

Use `Download / verify model` to check the saved model. If the file is missing or too small, the app downloads it again. If it is valid, no network request is made.

## Security

- Download only over HTTPS.
- Keep model files in app-private storage.
- Do not load a model smaller than the expected minimum size.
- Do not commit model files, tokens, or `local.properties`.

## Limits

- First download is large; use Wi-Fi.
- Model loading can take time on low-end phones.
- The 32-bit compatibility model has lower reasoning and Persian quality than the arm64 model.
- A future build can add SHA-256 verification and resumable downloads.
