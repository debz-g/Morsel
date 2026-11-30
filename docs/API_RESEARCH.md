# Nutrition API check — 30 November 2026

## Bottom line

There is no API that gives better **Indian home-food + packaged-food** coverage than the current
approach. Morsel already uses the strongest sources available:

- **IFCT 2017** for measured Indian ingredients.
- **INDB 2024** for calculated Indian recipes.
- **Open Food Facts** for Indian packaged products, both as a bundled snapshot and a barcode lookup.

No paid API is worth adding for this personal app. If we want a live fallback later, the only one
that makes sense is an explicit **Open Food Facts search** for packaged products, not a paid
nutrition API.

## At a glance

| Source | Indian coverage | Cost / key | Caching & offline | Verdict |
|---|---|---|---|---|
| [Open Food Facts](https://openfoodfacts.github.io/openfoodfacts-server/api/) | 10k+ Indian packaged products; weak on home dishes | Free, no key, ODbL | Bulk snapshot is explicitly encouraged; 1 req/min product, 10 req/min search | **Already used.** Best free packaged source. Keep the snapshot; optional live search fallback. |
| [USDA FoodData Central](https://fdc.nal.usda.gov/api-guide.html) | Strong US generic/branded data, weak Indian coverage | Free API key, public domain | 1,000 requests/hour; can cache public-domain data | Not useful enough for Indian food. |
| [Edamam Nutrition Analysis](https://developer.edamam.com/edamam-nutrition-api) | Broad food DB + NLP; Indian coverage uncertain | From ~$14/mo food DB; Nutrition Analysis from $29/mo, 10-day trial | Terms prohibit caching/storing most results | **No.** Paid and cannot become an offline library. |
| [fatsecret Platform](https://platform.fatsecret.com/api-editions) | Basic is US-only; Premier is global | Basic free (5k/day, US only); Premier Free for verified startups/nonprofits; Premier paid for business | Depends on edition/terms | **No.** The free tier does not cover India. |
| [Nutritionix](https://developer.nutritionix.com/) | Global/US branded + natural language | Public free tier discontinued; contact sales | Commercial terms | **No.** No self-serve free access. |
| [API Ninjas Nutrition](https://api-ninjas.com/api/nutrition) | NLP extraction from text; generic database | Free 3k calls/mo for evaluation; paid from $39/mo | No caching on Free or Developer plans; Business allows storing | **No.** Bad fit for a bundled, offline catalogue. |
| [CalorieNinjas](https://www.calorieninjas.com/api) | NLP nutrition extraction | Free key while available | — | **No.** The product is being turned down and migrated to API Ninjas. |
| [INDB 2024](https://pmc.ncbi.nlm.nih.gov/articles/PMC11277795/) | 1,014 Indian recipes in the published dataset | Open data, no API | Bundled | **Already used (803 usable rows).** |
| [IFCT 2017](https://www.nin.res.in/ebooks/IFCT2017.pdf) | 528 key Indian foods, 542 rows | Public data, no API | Bundled | **Already used.** |

## Why the API route is worse for this app

1. **Rate limits.** Open Food Facts allows only **10 search requests/minute/IP** and **15 product
   reads/minute/IP**; it explicitly says not to use its search API for search-as-you-type. An
   everyday tracker cannot depend on that.
2. **Offline.** You use Morsel in a restaurant or kitchen with poor signal. The current 2.3 MB
   asset works with no network. An API needs a request for every food, and often every portion.
3. **Licensing.** Edamam prohibits storing most results. API Ninjas' cheap plans prohibit caching.
   Open Food Facts is ODbL, so a derived bundled database is allowed with attribution and
   share-alike terms.
4. **Indian coverage.** USDA is US-centric. Edamam/Nutritionix are broad but not Indian-specific.
   FatSecret's free tier is US-only. Open Food Facts is the only free source with a meaningful
   Indian packaged set, and it is crowd-sourced rather than authoritative.
5. **Privacy.** Morsel currently sends only a barcode. Search terms and eating descriptions would
   leave the phone with a live API.

## If a live fallback is added

Only add **one** explicit button: “Search Open Food Facts” when a local search has no result.
Do not call it on every keystroke.

- Endpoint: Open Food Facts product search, filtered to India, `energy-kcal` present.
- Debounce/button-trigger only; cache every result by barcode in Room.
- Cap at one request per explicit user action; show 503/429 as a recoverable error.
- Send only the search text; no log data.
- Keep the bundled 11,588-row library as the primary source.

Paid APIs are not worth integrating for one user, and none provides a better Indian home-dish
database than INDB.

## Sources checked

- [Open Food Facts API rules](https://openfoodfacts.github.io/openfoodfacts-server/api/)
- [USDA FoodData Central API guide](https://fdc.nal.usda.gov/api-guide.html)
- [Edamam Nutrition Analysis pricing and terms](https://developer.edamam.com/edamam-nutrition-api)
- [fatsecret Platform editions](https://platform.fatsecret.com/api-editions)
- [Nutritionix developer portal](https://developer.nutritionix.com/)
- [API Ninjas Nutrition API](https://api-ninjas.com/api/nutrition) and [pricing](https://api-ninjas.com/pricing)
- [CalorieNinjas API / migration notice](https://www.calorieninjas.com/api)
- [INDB paper](https://pmc.ncbi.nlm.nih.gov/articles/PMC11277795/)
- [IFCT 2017](https://www.nin.res.in/ebooks/IFCT2017.pdf)
