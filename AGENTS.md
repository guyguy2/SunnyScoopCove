# AGENTS.md

This file provides guidance to AI coding agents when working with code in this repository.

## Project

Sunny Scoop Cove is a single-module Android game (`:app`, package `com.happypuppy.sunnyscoopcove`) where players run a cozy seaside ice cream and sundae parlor for beach animal friends (capybaras, penguins, sea otters, sea turtles). Stack: Kotlin, Jetpack Compose + Material 3, pure-Kotlin domain layer, DataStore Preferences, Kotlinx Serialization, `SoundPool` + `MediaPlayer`, zero network layer (`INTERNET` permission omitted). `minSdk 31`, `compileSdk 37.1`, `targetSdk 36`, JVM 11. Source root: `app/src/main/java/com/happypuppy/sunnyscoopcove`.

## Commands

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug                            # local CI verification
./gradlew testDebugUnitTest                                                    # JVM unit tests only (no device needed)
./gradlew testDebugUnitTest --tests "com.happypuppy.sunnyscoopcove.<Test>"     # single test class
./gradlew assembleRelease                                                      # R8-minified APK (signed if keystore configured)
./gradlew lintRelease bundleRelease -PversionCode=N -PversionName=X.Y.Z        # release AAB (needs signing config)
```

Instrumented tests (`app/src/androidTest`) run on an emulator only, never on a personal device. Never run bare `connectedDebugAndroidTest`, `connectedAndroidTest`, or bare `adb`; always target an explicit emulator serial (`emulator-5564` default for `games/`):

```bash
./gradlew assembleDebug assembleDebugAndroidTest
adb -s emulator-5564 install -r -t app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5564 install -r -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s emulator-5564 shell am instrument -w -r com.happypuppy.sunnyscoopcove.test/androidx.test.runner.AndroidJUnitRunner
```

When multiple agents or sessions share the `Pixel_10` AVD, start each instance with `-read-only` on its own port.

## Agent Workflow & Tooling

- Follow workspace `/Users/guy/dev/android/AGENTS.md` and `/Users/guy/dev/android/games/AGENTS.md`.
- Always use `android` CLI and `Pixel_10` (`-s emulator-5564`) when verifying UI or release builds.
- Prefer local CI/CD via `/Users/guy/dev/android/cicd` over GitHub Actions.
- Log recurring problems in `/Users/guy/dev/android/RECURRING_PROBLEMS.md` (Rule of 3-5).

## Android & UX Best Practices

- Keep domain logic (`domain/`) 100% pure Kotlin with zero `android.*` or `androidx.*` imports.
- 100% offline, zero ads, zero IAP, zero accounts, zero `INTERNET` permission (Play Families safe).
- Prefer clear, recognizable icons over text labels in buttons, toolbars, and compact controls (always pair with localized `contentDescription` and `>= 48.dp` touch targets).
- Support `2.0x` font scale, high WCAG contrast (`#4A3746` ink on pastel/cream surfaces), and reduced-motion accessibility.
- Keep user-visible strings in `res/values/strings.xml` using XML entities.
- Portrait-locked on phones; center layout with max width on tablets/foldables.
- Keep `res/drawable-nodpi/*.webp` sprites alpha-cut cleanly (see `/Users/guy/dev/android/games/common_ui/ASSET_PIPELINE.md`) and `res/raw/*.wav` audio peak-normalized (`-0.7 dB` SFX, `-6.0 dB` BGM).

## Architecture

- **Domain (`domain/`):** Immutable catalog definitions, `OrderSpec`, `SundaeBuild`, `OrderGenerator`, `SundaeScorer`, `ProgressionRules`, `SaveState`, `SaveCodec`.
- **Data (`data/`):** `SaveRepository` (`DataStoreSaveRepository` + `InMemorySaveRepository` test fake).
- **Audio (`audio/`):** `CoveAudioManager` (`SoundPool` SFX, looping `MediaPlayer` BGM, `VibratorManager` haptics, lifecycle pause/resume).
- **UI (`ui/`):** Soft pastel storybook Material 3 theme, `GameViewModel`, `HubScreen`, `ParlorScreen`, `ShopScreen`, `PostcardsScreen`, plus reusable `SundaeCanvas`, `AnimalCustomerSprite`, `SeasideSceneCanvas`, `OrderBubble`, and `OrderResultOverlay`.

## Testing

- **JVM unit tests (`app/src/test`):** `CatalogTest`, `SundaeScorerTest`, `OrderGeneratorTest`, `ProgressionRulesTest`, `SaveCodecTest`, `SundaeBuildTest`, `GameViewModelTest`.

## Build, versioning and release

- `versionCode`/`versionName` default to `1` / `1.0` in `app/build.gradle.kts` and are overridden by `-PversionCode`/`-PversionName` or `VERSION_CODE`/`VERSION_NAME` env vars. Always use clean semantic `versionName`.
- Release builds enable R8, resource shrinking, `ndk.debugSymbolLevel = "SYMBOL_TABLE"`, and fail if `targetSdk < 36`.
- Local signing reads `keystore.properties` (git-ignored) or `ANDROID_KEYSTORE_*` env vars; never commit secrets.

## Known gaps

- Stand decor props (string lights, surfboard sign, palm garland) are currently crisp vector overlays; optional future pass can upgrade them to illustrated WebP sprites alongside a bundled rounded font (e.g., Nunito/Fredoka).
- No Compose instrumented UI tests in `app/src/androidTest/` yet.
- Not yet registered in `/Users/guy/dev/android/cicd/apps.json` or onboarded to Google Play (needs release keystore, store icon/banner, and Play Console onboarding when ready to ship).
