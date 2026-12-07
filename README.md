# Lantern Chat

A fast, streamlined, plug-and-play Android AI chat client inspired by the simplicity of ChatGPT — forked from [MiaoWuNYA/rikkahub-sillytavern-android](https://github.com/MiaoWuNYA/rikkahub-sillytavern-android) (itself based on [rikkahub/rikkahub](https://github.com/rikkahub/rikkahub)).

## Why this fork?

The original Lantern fork packed dozens of roleplay, SillyTavern, bot, and local Python/JS tools enabled by default — sending **15–17 tool schemas (~4,000–5,000 tokens)** on every fresh chat and flushing local KV caches with background title/memory calls.

**Lantern Chat** strips the bloat and focuses on a clean, instant, ChatGPT-like experience:

- **Plug & Play**: Install, add your AI provider (OpenAI, Anthropic, Google Gemini, OpenRouter, Ollama, or any OpenAI-compatible endpoint), and start chatting immediately.
- **KV-Cache Friendly & Fast**:
  - Zero unnecessary tool schemas by default (`localTools = emptyList()`).
  - Static, concise system prompt (no per-turn dynamic macro churn).
  - Instant local title generation from the first message when no dedicated fast/title model is configured (no background `stream=false` request flushing your main model's KV cache).
- **Natural Companion Persona + Persistent Memory**:
  - Tuned for natural, warm, direct conversation without robotic AI clichés.
  - Persistent memory (`memory_read` / `memory_write` / `memory_str_replace` / `memory_append` / `memory_delete` / `memory_list`) with RAG recall, so the assistant can remember and update facts/preferences when you ask.
- **Rich Output & Files**:
  - Native **Mermaid** diagrams & flowcharts (with PNG export), **LaTeX** math, syntax-highlighted code blocks, and inline HTML/SVG previews.
  - Document attachments (PDF, DOCX, PPTX, EPUB, TXT) and images.
  - Optional 1-tap Web Search toggle in the chat input bar.
- **Lightweight Pure-Kotlin Build**:
  - Removed heavy Chaquopy (embedded Python 3.12), `hdguard` DRM, Chinese sponsor relays, QQ/WeChat bot UIs, and upstream telemetry/announcement/update checks.

## Building from Source

Requirements:
- JDK 17 or 21
- Android SDK (`compileSdk 37`, NDK `27.2.12479018`, CMake `3.22.1`)

```bash
./gradlew :app:assembleDebug
```

For a release build, configure your keystore in `local.properties` (never committed):

```properties
sdk.dir=/path/to/Android/Sdk
storeFile=/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Then run:

```bash
./gradlew :app:assembleRelease
```

## License

Licensed under **AGPL-3.0** (see [LICENSE](LICENSE)), preserving upstream attribution to [rikkahub/rikkahub](https://github.com/rikkahub/rikkahub) and [MiaoWuNYA/rikkahub-sillytavern-android](https://github.com/MiaoWuNYA/rikkahub-sillytavern-android).
