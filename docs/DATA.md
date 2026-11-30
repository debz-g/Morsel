# Food data

Morsel bundles two independent sources and keeps their provenance on every row.

## 1. Indian Nutrient Databank 2024 — recipes

- Source: Vijayakumar A, Dubasi HB, Awasthi A, Jaacks LM. *Development of an Indian Food
  Composition Database.* Current Developments in Nutrition, 2024. PMC11277795.
- Dataset: the public INDB recipe file; **803 usable recipes** after parsing serving units and kcal.
- Values: calculated per serving from weighed ingredients and the IFCT/UK/US composition data.
  The serving unit comes from the recipe; the app keeps the per-serving kcal.
- In the app: `category = DISHES`, `source = INDB 2024`, tag **Recipe**.
- This fills the gap IFCT leaves: composite dishes, not just raw ingredients.

## 2. Indian Food Composition Tables 2017

- Source: National Institute of Nutrition (NIN), Hyderabad — Indian Food Composition Tables 2017.
- Dataset: the `ifct2017` composition CSV; **542 rows** (540 unique names after disambiguating two fish/crab pairs).
- Values: measured composition per 100 g. Energy is converted from kJ to kcal; the four oils/fats
  with a zero energy field are computed from their 100 g fat content.
- In the app: `category = INGREDIENTS`, `servingLabel = 100 g`, `source = IFCT 2017`,
  `isEstimate = false`, tag **Lab**.
- The 167 hand-written foods in `FoodSeed.kt` remain for Bengali home dishes, Bengaluru plates,
  street food, pub food, and a few packaged labels.

## 3. Open Food Facts — Indian products

- Source: [Open Food Facts](https://world.openfoodfacts.org/) product database, ODbL.
- Snapshot: `openfoodfacts/product-database` Parquet, downloaded 2026-11-30.
- Filter: products tagged `en:india`, not obsolete, with a usable name and `energy-kcal` data.
- Serving: the product's `serving_size` if usable, otherwise 100 g; kcal is scaled from the
  per-100 g value when necessary.
- In the app: `category = PACKAGED`, `source = Open Food Facts`, tag **Label**, and the barcode is
  kept so scanning the same product later opens the cached row. **10,076** rows made it through the
  name, serving, and calorie filters.
- Open Food Facts is crowd-sourced. The app labels these as label data, not as a lab measurement,
  and the You screen says to check the pack.

The generated asset is `app/src/main/assets/food_import.tsv` with **11,421 imported rows**, plus
167 hand-written rows. Regenerate with `tools/import_food_data.py`. The import runs once per `FoodAsset.VERSION` and uses a stable
`sourceKey`, so an upgrade does not duplicate rows or touch the user's log.

## Licensing

- IFCT 2017 is published by NIN/ICMR as a public food-composition table. The app cites it.
- Open Food Facts data is available under the Open Database License (ODbL). Attribution is shown in
  Morsel's You screen and in this document. If Morsel is redistributed publicly, the derived
  packaged-food database must comply with ODbL's attribution and share-alike terms.
