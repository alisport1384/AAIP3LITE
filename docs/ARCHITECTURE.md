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

The reasoning runtime is also pluggable. `FallbackModelRuntime` keeps the app functional without downloading a large model; a production GGUF runtime can implement `LocalModelRuntime` and be selected by model manifest.
