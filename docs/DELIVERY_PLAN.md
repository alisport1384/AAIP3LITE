# Delivery Plan

## Inputs

- Empty repository URL: `https://github.com/alisport1384/AAIP3LITE`.
- V1 translation is local.
- V2 can add remote translation and reasoning behind the same interfaces.

## Phases

1. Preserve `AAIP3` and `AAIP3-App` as reference implementations.
2. Build the Android shell and provider interfaces.
3. Add local reasoning and local translation fallbacks.
4. Add Tavily/SearXNG search, RAG, citations, and allowlisted tools.
5. Add deterministic quality checks and device tests.
6. Add optional API mode after an API is available.
7. Validate model licenses, benchmark devices, and produce a signed APK/AAB.

## Acceptance

- The app starts offline and displays setup/status information.
- Local translation is available without a network request.
- Search returns original URLs for citations.
- RAG is local and approval-gated.
- No credential or model weight is committed.
- Local and future API modes use the same UI contracts.
