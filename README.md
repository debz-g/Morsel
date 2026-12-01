# Morsel

[![CI](https://github.com/debz-g/Morsel/actions/workflows/ci.yml/badge.svg)](https://github.com/debz-g/Morsel/actions/workflows/ci.yml)
![Android](https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)
[![Release](https://img.shields.io/github/v/release/debz-g/Morsel)](https://github.com/debz-g/Morsel/releases/latest)
[![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)

A quiet calorie journal for Indian food, built for one person: a Bengali in Bengaluru with a
**2,155 kcal** daily target.

Morsel does two things and tries to do them well:

1. **Find the calories.** **11,500+ foods**: 167 hand-written Bengali/Bengaluru dishes, 803
   peer-reviewed INDB recipes, 542 IFCT ingredients, and 10,076 Indian packaged products. Search
   by English, Bengali, Hindi, or Kannada names. Every row carries its source and confidence.
2. **Track the day.** Add a portion to lunch, snacks, or dinner. Watch one big number
   and a ring. Look back at a calendar where green is at-or-below target, amber is over, red is a
   missed day, and today is open rather than failed.

## A look

| Today | Find food |
|---|---|
| ![Today](docs/screenshots/today.png) | ![Find food](docs/screenshots/search.png) |

| Calendar | You |
|---|---|
| ![Calendar](docs/screenshots/calendar.png) | ![You](docs/screenshots/you.png) |

Screens from the Samsung S23 build, with a logged 5 Star.


- **Today** — the remaining (or over) calories, a radial gauge, three meal groups, and an
  edit sheet for any entry.
- **Find food** — a scored, offline search with five shelf filters, one best match, grouped
  packaged variants (pick the exact pack inside the card), recent foods, a curated starting set,
  custom foods, and barcode scanning.
- **Calendar** — a real month grid, this month's on-target / over / missed counts, and the entries
  for any selected day. Days before you started and future days stay neutral. Each day keeps the
  target that applied to it, so changing the target does not re-colour history.
- **You** — target, body numbers, sources, privacy, and the actual version.
- **Onboarding** — your target, height, weight, and age, with the target editable.

It is always dark, uses Bedrock (red on Basalt), and has no account, analytics, ads, or paywall.

There is no breakfast row: the day is lunch, snacks, then dinner. Lunch defaults from 11:00,
dinner from 21:00, and everything between is snacks. Old breakfast entries migrate to snacks.

## Barcode scanning

The scan button uses Google's code scanner, so Morsel does not request camera permission. A found
barcode is looked up on **Open Food Facts**; if the product is missing, Morsel lets you add it from
the label. Products you add or scan are cached locally, so the next lookup is offline.

The only network permission is `INTERNET`, and the only request is the barcode lookup. Nothing from
your log is sent.

## Run it

```bash
./gradlew :app:assembleDebug          # debug APK
./gradlew :app:installDebug           # install on the connected device
./gradlew :app:testDebugUnitTest      # JVM tests
./gradlew :app:lintDebug              # Android lint
./gradlew :app:assembleRelease        # minified release APK, debug-signed
```

Requires JDK 17+ and the Android SDK. The SDK path lives in the gitignored `local.properties`.
Bedrock is fetched from `https://redfox-oss.github.io/bedrock/maven`; to build against a sibling
checkout, add `-PlocalBedrock`.

## Food data

- **Basics** use the Indian Food Composition Tables 2017 (NIN), adjusted to a cooked portion.
- **Home dishes** are recipe estimates built from IFCT ingredients.
- **Bengaluru, street, and pub plates** are portion-based restaurant estimates. Restaurants do not
  have one true number for a plate of biryani; the app says "estimate" instead of pretending.
- **Packaged food** uses printed labels or Open Food Facts.

The 167 hand-written foods live in
[`FoodSeed.kt`](app/src/main/java/dev/redfox/morsel/data/seed/FoodSeed.kt). The large imported library
is [`food_import.tsv`](app/src/main/assets/food_import.tsv), regenerated with
[`tools/import_food_data.py`](tools/import_food_data.py) and seeded once per asset version. It covers:

- 542 IFCT 2017 ingredients, measured per 100 g (**Lab**)
- 803 INDB 2024 recipes, calculated per serving (**Recipe**)
- 10,076 Open Food Facts Indian packaged products (**Label**), with barcodes

See [docs/DATA.md](docs/DATA.md) for the snapshot date, filters, and licences, and
[docs/API_RESEARCH.md](docs/API_RESEARCH.md) for the nutrition-API comparison (and why the bundled
library stays the primary source).

## Layout

```
app/src/main/java/dev/redfox/morsel/
├── data/          Room, DataStore, Open Food Facts, seed data
├── domain/        models + repository contracts
├── presentation/  screens, ViewModels, navigation, pure search/status logic
├── di/            Hilt modules
└── ui/            theme, shared components, the calorie ring
```

## Known limits

- 11,500+ foods is a large library, not every dish or every pack in India. Custom foods and
  barcode lookup remain the escape hatch.
- Open Food Facts is crowd-sourced; its rows are labelled **Label** and should be checked against
  the pack. The IFCT and INDB rows are different confidence levels.
- Restaurant and home values are estimates by design. The source line says so.
- Morsel is a journal, not medical advice. It holds the target you chose.
