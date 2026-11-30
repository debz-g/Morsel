# Morsel — design direction

**Personality:** clean, quiet, precise. A one-line food journal, not a fitness dashboard.
**Signature:** the calorie ring — a ticked radial gauge that turns one calorie number into a single
instrument, with the day's figures below it.
**Date:** 2026-11-30

## The screen job

Today answers one question: *how much room do I have left?* Everything else is quiet. Search is for
finding a food quickly; Calendar is for looking back without judgment; You is for correcting the
numbers and understanding where they came from.

## System

- **Design system:** Bedrock 0.2.0. Clear red accent on the Basalt neutral ramp, always dark.
- **Colour:** red is the accent and the hero aura; green and amber are status only, and red doubles
  as the missed-day status. The brand mark is a single 8dp dot.
- **Type:** Bedrock's Inter scale. Hero numbers use the tabular `numeral`; changing figures never
  shift their neighbours. Sentence case throughout.
- **Material:** one drifting `AuraCard` on Today; frosted glass only on the floating nav bar, top
  bar, and sheets. No glows; no shadows except Bedrock's neutral `floatShadow`.
- **Shape:** tight radii. Cards 10dp, the single hero 14dp, inner groups 8dp, sheets 30dp, fields
  16dp. No oversized card corners.
- **Spacing:** 4dp scale, 20dp page gutter, 40dp between sections.

## Motion

- The ring arc glides on `BrMotion.glide` (critically damped). The remaining number uses
  `RollingNumber`. They read from the same total, so they cannot disagree.
- Screen arrivals use Bedrock's calm fade/slide; sheets glide up; nothing overshoots.
- Aura drift is the only ambient loop, and only on Today. It is read in draw, not composition.
- The gauge's ticks are drawn; no animation loop beyond the arc.

## Signature moment

`MorselRing`: 32 radial ticks, major marks every quarter, a smooth arc inside them, and the
percentage in the middle. It is a gauge you can read at a glance and a small piece of craft that
makes the hero feel made for this app. It is 100dp at normal type and drops to 88dp on a large font.

## Calendar semantics

| State | Visual | Meaning |
|---|---|---|
| Logged, at/below target | green | On target |
| Logged, over target | amber | Over target |
| Past, no log | red | Missed |
| Today, no log | accent-tinted outline | Open, not failed |
| Future | neutral | Not yet |
| Before start | neutral | Morsel was not tracking |

Each `daily_targets` row records the target from a date forward, so the calendar never rewrites history when the target changes; new days use the new target. Month counts sit under the month name, so the calendar and selected day fit above the floating nav.

## References and what each contributed

| Source | Claim we used | What we did not take |
|---|---|---|
| [Bedrock](https://github.com/Redfox-OSS/bedrock) | Tokens, aura, rim glass, springs, sheets, rolling numbers, nav bar | Nothing; it is the system |
| [60fps — Runmo readiness meter](https://60fps.design/shots/runmo-readiness-meter-interaction) | One authoritative health metric as a radial instrument, with small quiet stats around it | The needle, the gradient fill, the specific layout |
| [60fps — Runmo days counter](https://60fps.design/shots/runmo-days-counter-interaction) | A large numeral in a recessed control with plus/minus around it; day chips below | The exact control shapes and type |
| [libraries.dev](https://libraries.dev/) | Confirmed the appetite for tactile material and glass | Border beams, liquid metal, thinking orbs, glows — Bedrock forbids glows and those effects would overpower a daily log |
| [Watermelon UI](https://ui.watermelon.sh/) | Open, source-backed blocks: grouped rows, sheets, empty states | Any React code or page template |
| [Lucide](https://lucide.dev/) | 24dp, 1.75-stroke line-icon grammar; nav icons come from the Bedrock catalog's Lucide-derived set | Third-party icon packs |
| [CTA.gallery](https://www.cta.gallery/cta-tips) | Direct, verb-led labels: "Start tracking", "Add to lunch", "Add from label" | Urgency or growth-style copy |
| [Fontshare](https://fontshare.com/) | Reviewed the free family option | No FFL font is bundled; Bedrock's Inter is used, with its OFL licence already in the library |
| [Coolors](https://coolors.co/) | Palette exploration discipline | No raw palette; red/Basalt come from Bedrock tokens |
| [Grainient](https://grainient.supply/) | Grain as a material texture | No gradient asset; Bedrock's Haze noise provides the grain |

Free pages only; no paid tier was accessed. The 60fps pages were video-only, so the claims above
come from extracted frames of the free preview, not from the paid library.

## States

- **Today:** loading is the Bedrock loading shell; empty has an open ring and per-meal add rows;
  over-target keeps the same layout and changes the number, ring colour, and copy; errors are
  recoverable through the entry sheet.
- **Search:** empty query shows recent + curated start; no results offers "Add a food"; barcode has
  looking-up, not-found, failed, and cached states.
- **Calendar:** no data is a grid of neutral/future days plus a selected-day explanation, never a
  lone spinner.
- **Sheets:** add, edit, custom food, and barcode issue all use the same Bedrock overlay grammar.

## Device verification

Verified on the Samsung S23 at 1080 x 2340, density 480. After the Morsel rename and red theme:
release Search opens (the earlier crash was R8 stripping ML Kit registrars), the scanner opens,
onboarding, Today with lunch/snacks/dinner, the calendar with the selected day above the nav, and
You. Previous work also covered add/edit sheets, the custom-food form with the keyboard, barcode
lookup, target history, and 200% font.
