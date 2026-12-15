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

The reasoning runtime is pluggable. On arm64 devices, `LlamaCppModelRuntime` downloads a GGUF model on first use and runs it through `llama.cpp`. The default model is `Qwen3-4B-Instruct-2507-Q4_K_M`, selected because smaller Persian-tested models produced unreliable answers. On unsupported ABIs, `FallbackModelRuntime` keeps the app functional without native inference.
