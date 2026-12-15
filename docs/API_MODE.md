# API Mode

API mode is a V2 provider implementation behind the existing interfaces.

Proposed endpoints:

```text
GET  /v1/health
GET  /v1/status
POST /v1/agent/run
POST /v1/search
POST /v1/translate
POST /v1/rag/retrieve
POST /v1/rag/propose
POST /v1/rag/approve
POST /v1/rag/sync
POST /v1/evaluate
```

The Android client must use HTTPS, per-user authentication, timeouts, retries with exponential backoff, cancellation, and offline fallback. Secrets belong to the server or a secure user settings flow, never in source code or the APK.
