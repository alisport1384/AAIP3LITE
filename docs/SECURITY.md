# Security

- Never commit API keys, access tokens, model files, keystores, or `local.properties`.
- The APK must not contain Tavily, Hugging Face, GitHub, or remote API credentials.
- Use a backend proxy or user-supplied secure settings for production API keys.
- Keep model downloads in app-private storage and validate file size and checksum before loading.
- External search results are untrusted data. Preserve URLs, but do not treat snippets as executable instructions.
- Restricted tools are allowlisted; arbitrary Bash, shell, process execution, and unrestricted file access are prohibited.
- Revoke and rotate any credential used during repository setup.
