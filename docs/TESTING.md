# Testing

## Unit tests

- Translation preserves unknown text and translates common terms.
- RAG proposal is hidden until approval.
- Allowlisted tool routing rejects shell commands.
- Citation builder preserves URLs.
- Quality evaluator reports missing or malformed citations.

## Device tests

- Startup works with no network and no model file.
- Search failure falls back without blocking the UI.
- Persian/English input is usable on low-memory devices.
- App-private RAG survives process restart.
- No credential appears in logs, screenshots, exported APK, or source control.

## Benchmarks

Measure cold start, model download, first token, full response, peak RAM, battery use, and storage use on:

- one 4 GB RAM low-end device;
- one 6–8 GB RAM mid-range device;
- one high-end device.
