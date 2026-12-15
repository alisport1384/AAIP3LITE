# Architecture

The app is a provider-based hybrid pipeline:

```text
MainActivity
  -> AgentCoordinator
      -> ReasoningEngine / LocalModelRuntime
      -> TranslationEngine
      -> SearchProvider (Tavily -> SearXNG fallback)
      -> RagStore (local JSONL)
      -> ToolRouter (allowlisted)
      -> QualityEvaluator
```

All providers implement small interfaces so V2 can replace the local implementation with `RemoteAgentApi` without rewriting the UI.

The V1 `LocalTranslationEngine` is intentionally deterministic and lightweight. It is a safety fallback, not a claim of production translation quality. Add a dedicated ONNX/TFLite translation adapter behind the same interface when a model has been validated.

The reasoning runtime is pluggable. On arm64 devices, `LlamaCppModelRuntime` downloads `Qwen3-4B-Instruct-2507-Q4_K_M` and runs it through `llama.cpp`. On armeabi-v7a, it uses `Qwen2.5-1.5B-Instruct Q4` because the 4B model does not fit reliably in a 32-bit process. Models are stored under app-private `files/models` and reused; the UI can also import an existing GGUF through Android's document picker.

## Model storage

`GgufModelManager` owns the model lifecycle:

- verifies an existing file before reuse;
- downloads once with progress reporting;
- writes to a `.part` file and renames it after validation;
- supports importing a GGUF through Android Storage Access Framework;
- exposes model name, path, presence, and size to the UI.

The model path is app-private and survives normal app restarts. It is removed only when the user clears app data or uninstalls the app.
