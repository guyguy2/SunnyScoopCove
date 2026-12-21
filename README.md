# Sunny Scoop Cove

A cozy seaside ice cream and sundae parlor game for Android. Serve tropical treats to capybaras, penguins, sea otters, and sea turtles, earn seashells, unlock flavors and stand decor, and collect animal postcard stickers.

Fully free, offline-first, no ads, no accounts, no in-app purchases, and no internet permission required.

---

## Features

- **4-Step Tactile Sundae Builder**: Pick a vessel (waffle cone, striped beach cup, or giant seashell bowl), stack 1 to 3 scoops, swipe to drizzle syrup (or tap Quick Drizzle), and decorate with toppings and sprinkles.
- **Timed Picture Orders**: Picture-first order bubbles show real vessel, scoop, syrup droplet, topping, and sprinkle clues while a level timer gets shorter each order (45s at Level 1, shrinking by 2s per level down to 12s) to keep the rush exciting.
- **Free Play Mode**: Create wild sundaes anytime with no timer, no order constraints, and a sparkle celebrate button.
- **Settings & About Us**: Grouped Material 3 Settings screen (accessible from the hub and parlor, pausing the timer during gameplay) with audio/haptics toggles, progress summary, Reset Progress confirmation, Rate Us, and a dedicated About Us screen.
- **Cove Shop & Postcard Album**: Spend earned seashells on flavors, syrups, toppings, cups, sprinkles, awnings, and stand decor (previewed live behind the counter), and stamp all 8 Polaroid animal postcards.
- **Storybook Art & Cozy Audio**: Hand-painted gouache/watercolor backdrop, 8 animal customer variants, 3 vessels, 6 toppings, peak-normalized `.wav` SFX, gentle looping ukulele/marimba beach music, and optional soft haptics.
- **Play Families Friendly**: 100% offline with zero ads, zero IAP, zero tracking, and zero network permissions.

## Privacy

All progress stays on your device via Jetpack DataStore. No accounts, no analytics, no ads, and no internet permission. See the [Privacy Policy](https://guyguy2.github.io/SunnyScoopCove/privacy.html).

## Requirements

- Android 12 (API 31) or higher (`targetSdk 36`)

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- Pure-Kotlin domain, scoring, progression, and serialization codec layer
- Jetpack DataStore Preferences + Kotlinx Serialization
- `SoundPool` + `MediaPlayer` + `VibratorManager` haptic feedback

## Building & Testing

Requires JDK 17+ locally (local-only CI/CD via `/Users/guy/dev/android/cicd`).

```bash
# Run unit tests, lint, and assemble debug APK
./gradlew testDebugUnitTest lintDebug assembleDebug

# Unit tests only (JVM, no device required)
./gradlew testDebugUnitTest

# Release APK (R8-minified; unsigned unless keystore.properties or ANDROID_KEYSTORE_* env vars are set)
./gradlew assembleRelease

# Release App Bundle (signed when keystore.properties or ANDROID_KEYSTORE_* env vars are set)
./gradlew lintRelease bundleRelease -PversionCode=1 -PversionName=1.0.0
```

## Architecture

```text
app/src/main/java/com/happypuppy/sunnyscoopcove/
|-- MainActivity.kt      # Edge-to-edge host, lifecycle audio sync, screen Crossfade
|-- audio/               # CoveAudioManager (SoundPool, looping BGM, soft haptics)
|-- data/                # SaveRepository (DataStore Preferences + InMemory fake)
|-- domain/              # Pure Kotlin catalog, models, scoring, timer rules, order generator, progression, SaveCodec
`-- ui/
    |-- components/      # SeasideSceneCanvas, AnimalCustomerSprite, SundaeCanvas, OrderBubble, OrderTimerBadge, OrderResultOverlay, TimeUpOverlay
    |-- screens/         # HubScreen, ParlorScreen, ShopScreen, PostcardsScreen, SettingsScreen, AboutScreen, PlayStoreLauncher, AppVersionInfo
    |-- state/           # GameUiState, GameViewModel
    `-- theme/           # Soft pastel storybook Material 3 theme
```

## License

[MIT](LICENSE)
