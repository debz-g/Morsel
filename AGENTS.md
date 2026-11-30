# Morsel — project guide

Morsel is a personal, offline-first calorie journal for Indian food. The only user is Debayan: a
Bengali living in Bengaluru, 186 cm, 117 kg, 25, with a 2,155 kcal daily target. Bengali home food
and Bengaluru street/restaurant/pub food are first-class; packaged barcode lookup is the only
network feature.

## Stack

- Kotlin + Jetpack Compose, Material 3 underneath Bedrock
- AGP 9.2.1, Kotlin 2.2.10, Compose BOM 2026.02.01, compile/target SDK 36.1, min SDK 31
- Bedrock `dev.redfox:bedrock` 0.2.0, Haze 1.7.2
- Hilt 2.59.2, Room 2.7.1 with KSP and exported schemas, DataStore Preferences
- Google code scanner 16.1.0 (no camera permission), Open Food Facts REST v2
- Code package `dev.redfox.morsel`; install id stays `dev.redfox.katori` so the existing log updates in place
- App name "Morsel"; database file stays `katori.db` for the same reason

## Commands

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:assembleRelease
./gradlew :app:installDebug
```

JDK 17+. `local.properties` is gitignored. Bedrock is fetched from its GitHub Pages Maven repo;
`-PlocalBedrock` builds against `../Bedrock`. Release is minified with R8 and falls back to the
debug signing key because there is no upload keystore yet.

## Architecture

- `data/local` — Room entities, DAOs, database (`version = 3`, `exportSchema = true`).
- `data/repository` — maps Room/DataStore/network to domain models. Room rows read through `Flow`.
- `data/remote/OpenFoodFactsClient.kt` — the only network call; parses `energy-kcal_100g`,
  `energy-kcal_serving`, `serving_quantity`, and kJ fallbacks.
- `data/seed/FoodSeed.kt` — 165 rows. Inserted in `DatabaseModule` on database creation.
- `domain` — pure models and interfaces. `dayStatus()` is the calendar's single source of truth.
- `presentation` — one package per screen with a stateless screen, `XViewModel`, and immutable UI
  state where useful. Search filtering and calendar status are pure functions and unit-tested.
- `di` — Hilt modules.

Screens are stateless; navigation lives in `presentation/navigation/MorselApp.kt`. Effects
(toasts, navigation intent) go through `Channel` + `receiveAsFlow`. Use `hiltViewModel()`.

## Product invariants

- Target default is **2,155 kcal**. Profile is DataStore-backed; `startEpochDay` is set once at
  onboarding and never rewritten.
- Visible meals are **Lunch, Snacks, Dinner** only. Lunch 11:00–15:59, dinner 21:00–02:59, and
  everything else snacks. Breakfast remains in the enum only for migration/read compatibility.
- Calendar: green when logged and `kcal <= target`; amber when logged and over; red when past and
  unlogged; today with no food is **open**, not red; future and pre-start days are neutral.
- `daily_targets` stores the target effective from a date. `targetOn()` picks the latest row on or
  before the day, so editing the target applies from today forward and past colours stay put.
- One aura surface per screen. Today owns the drifting `AuraCard`; nowhere else drifts.
- The signature component is `ui/components/MorselRing.kt`: ticked radial gauge, gliding arc.
  It is a design decision, not a chart library. Keep it token-driven.
- Numbers use tabular styles (`numeral`, `figure`, `figureLarge`); all UI copy is sentence case.
- Red accent on Basalt. Cards are `MorselShapes.Card` (10dp), hero 14dp, inner 8dp. The brand mark
  is one 8dp dot, not a bowl.
- No glows, no bouncy springs, no ripples. Use Bedrock `pressable`, `BrMotion`, `BrShapes`,
  `BrSpacing`, and `BedrockTheme.colors`; do not hard-code a hex or a magic animation.
- Release R8 strips ML Kit component registrars unless the keep rules in `proguard-rules.pro` are
  present. Search must not construct the scanner during composition; it is created on tap.
- Sheets and dialogs are Bedrock overlays. Keep them composed and drive `visible`.

## Data traps

- The seed is inserted **only on database creation**. If you add rows to `FoodSeed` after an install
  exists, bump the Room version and add a migration/seed step; do not rely on reinstall.
- Room is at version 3. `MIGRATION_1_2` creates `daily_targets`; `MIGRATION_2_3` moves old
  breakfast logs to snacks. Later target edits add or replace a row dated today.
- `barcode` has a unique index. Seeded barcodes must stay unique. A scanned product is cached as a
  normal `foods` row with `source = "Open Food Facts"`.
- Logs snapshot `foodName`, `servingLabel`, and `caloriesPerServing`; editing a library food must not
  silently rewrite history.
- Deleting a log is permanent. There is no undo. Keep the confirm affordance light but clear.
- Restaurant/home values must stay marked `isEstimate = true`; labelled packaged values may be
  `false`. Do not present an estimate as a measurement.

## Barcode / network

- `INTERNET` is used only for `world.openfoodfacts.org`. No analytics, no ads, no account.
- Google code scanner handles the camera UI; Morsel does not request `CAMERA`.
- Lookups run on `Dispatchers.IO`; cancellation must not be swallowed.
- If Open Food Facts has no product or no usable calories, the UI offers "add from label" rather
  than inventing a number.
- Offline behaviour: cached products resolve from Room; uncached ones show a recoverable error.

## Design sources

See `docs/DESIGN.md`. Bedrock is the system; 60fps's free Runmo readiness/days interactions
contributed the single-instrument gauge and the big-number stepper. Lucide contributes the line-icon
grammar. Do not copy paid or FFL assets. No third-party brand logos.

## Verification

Before claiming a change is done:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
./gradlew :app:assembleRelease
```

Then install on the connected Samsung S23 and look at Today, Search, the add/edit sheets, Calendar,
and You at normal and 200% font. Do not use an emulator. If no device is attached, say so instead of
claiming the UI was seen.
