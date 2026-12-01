# Fruit Match Mania

A vibrant, offline-first Match-3 mobile puzzle game built natively for Android in **Kotlin** and **Jetpack Compose** (`com.fruitmatchmania.game`).

## Features
- **300 Playable Levels across 6 Worlds**:
  1. **Fruit Garden** (Levels 1–50)
  2. **Tropical Island** (Levels 51–100)
  3. **Candy Valley** (Levels 101–150)
  4. **Frozen World** (Levels 151–200) — Introduces 1-layer and 2-layer Ice tiles
  5. **Magic Forest** (Levels 201–250) — Introduces Wooden Magic Crates
  6. **Fruit Paradise** (Levels 251–300) — Combines Ice, Crates, and multi-fruit objectives
- **Special Fruits & Boosters**: Fruit Rocket (Match 4), Fruit Bomb (L/T Match), Rainbow Fruit (Match 5), plus Magic Hammer, Shuffle, +5 Moves, and Pre-Level Boosters.
- **100% Offline & Free**: No ads, no in-app purchases, no login required. Local persistence via Jetpack DataStore.
- **Synthesized Audio & Haptics**: Offline PCM sound effects, toggleable background music, haptic feedback, and optional high-contrast fruit pattern symbols.

## Building via GitHub Actions
Push to `main` or trigger **Actions -> Build Android Debug APK -> Run workflow** to build `app/build/outputs/apk/debug/app-debug.apk` and download it from the workflow artifacts.

## Building Locally
```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```
