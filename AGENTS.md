# Sunny Scoop Cove - AGENTS.md

Repo-specific contract for **Sunny Scoop Cove**. Workspace rules in [../AGENTS.md](../AGENTS.md) (`games/AGENTS.md`) also apply.

## Identity
- **Package ID:** `com.happypuppy.sunnyscoopcove` (`:app`, not yet in `cicd/apps.json`)
- **Stack:** Kotlin, Jetpack Compose + Material 3, DataStore Preferences, Kotlinx Serialization, `SoundPool` + `MediaPlayer` + `VibratorManager`; `minSdk = 31` (API 31 `VibratorManager`), `compileSdk = 37.1`, `targetSdk = 36`, JVM 11; `portrait`
- **Privacy:** 100% offline, zero ads, zero IAP, zero accounts, zero `INTERNET` permission (Play Families safe)

## Architecture & Invariants
- `domain/` (`OrderSpec`, `SundaeBuild`, `OrderGenerator`, `SundaeScorer`, `ProgressionRules`, `SaveState`, `SaveCodec`) MUST stay pure Kotlin with zero `android.*` or `androidx.*` imports.
- `data/` (`SaveRepository` + `InMemorySaveRepository`), `audio/` (`CoveAudioManager`), `ui/` (soft pastel storybook M3 theme, `#4A3746` ink contrast, `2.0x` font scale, reduced motion, `res/values/strings.xml`).
- Assets: alpha-cut `res/drawable-nodpi/*.webp` sprites and peak-normalized `res/raw/*.wav` audio (`-0.7 dB` SFX, `-6.0 dB` BGM); `res/values-v35/styles.xml` handles API 35+ edge-to-edge.
- Default `versionCode = 1`, `versionName = "1.0.0"` (override via `-PversionCode` / `-PversionName` or env vars). Release enables R8, resource shrinking, `SYMBOL_TABLE`, and stays unsigned without `keystore.properties`.

## Build & Verify
See [README.md](README.md). Target `Pixel_10` explicitly with `-s emulator-5564` (never bare `adb` or physical phones).

## Known Gaps
- No Compose `app/src/androidTest/` tests yet; no GitHub remote, keystore, or Google Play onboarding yet (local `docs/` placeholder only).
- Stand decor props are vector overlays (optional future upgrade to WebP sprites + rounded font).

## Agent Execution
Follow [../AGENTS.md](../AGENTS.md) (`games/AGENTS.md`) Section 6 for subagents, Rex panes, one-at-a-time prompting, and UI icon-over-text rules.
