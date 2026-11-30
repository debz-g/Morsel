#!/usr/bin/env python3
"""
Build app/src/main/assets/food_import.tsv from:
  * IFCT 2017 composition CSV (source: NIN / ifct2017)
  * the Open Food Facts product Parquet snapshot (ODbL), filtered to India

The asset is intentionally plain TSV so it can be seeded without inflating Kotlin compilation.
Columns:
  sourceKey, name, localName, category, servingLabel, kcal, source, isEstimate, barcode, searchTerms

Usage:
  python tools/import_food_data.py --ifct /tmp/ifct-compositions.csv \
      --indb /tmp/morsel-data/indb/INDB_clean_final.csv \
      --off /tmp/morsel-data/off-food.parquet --out app/src/main/assets/food_import.tsv
"""

from __future__ import annotations
import argparse
import csv
import re
from pathlib import Path

IFCT_KJ_PER_KCAL = 4.184


def text_from(value) -> str:
    """OFF multilingual fields arrive as a list of {lang, text} dicts."""
    if isinstance(value, list):
        for preferred in ("main", "en"):
            for item in value:
                if isinstance(item, dict) and item.get("lang") == preferred and item.get("text"):
                    return clean(item["text"], 160)
        for item in value:
            if isinstance(item, dict) and item.get("text"):
                return clean(item["text"], 160)
        return ""
    if isinstance(value, dict):
        return clean(value.get("text") or value.get("name") or "", 160)
    return clean(value, 160)


def clean(value: object, limit: int = 800) -> str:
    s = "" if value is None else str(value)
    s = s.replace("\t", " ").replace("\n", " ").replace("\r", " ")
    return re.sub(r"\s+", " ", s).strip()[:limit]


def dedupe_names(rows):
    seen = {}
    for row in rows:
        base = row["name"]
        if base not in seen:
            seen[base] = 1
        else:
            seen[base] += 1
            row["name"] = f"{base} ({row['grup']})"
    return rows


def ifct_rows(path: Path):
    rows = list(csv.DictReader(path.open(newline="", encoding="utf-8")))
    out = []
    for row in rows:
        try:
            kj = float(row.get("enerc") or 0)
        except ValueError:
            kj = 0
        try:
            fat = float(row.get("fatce") or 0)
            protein = float(row.get("protcnt") or 0)
            carbs = float(row.get("choavldf") or 0)
        except ValueError:
            fat = protein = carbs = 0
        kcal = round(kj / IFCT_KJ_PER_KCAL) if kj > 0 else round(fat * 9 + protein * 4 + carbs * 4)
        if kcal < 0:
            continue
        name = clean(row.get("name"))
        if not name:
            continue
        lang = clean(row.get("lang"), 500)
        terms = clean(" ".join([
            name, row.get("grup", ""), row.get("scie", ""), lang, row.get("code", "")
        ])).lower()
        out.append({
            "sourceKey": f"ifct:{row['code']}",
            "name": name,
            "localName": "",
            "category": "INGREDIENTS",
            "servingLabel": "100 g",
            "kcal": kcal,
            "source": "IFCT 2017",
            "isEstimate": "0",
            "barcode": "",
            "searchTerms": terms,
            "grup": clean(row.get("grup")),
        })
    return dedupe_names(out)


def indb_rows(path: Path):
    """Peer-reviewed INDB 2024 composite recipes, values per serving."""
    rows = list(csv.DictReader(path.open(newline="", encoding="utf-8-sig")))
    out = []
    for row in rows:
        code = clean(row.get("food_code"), 32)
        name = clean(row.get("food_name"), 120)
        if not code or not name:
            continue
        unit = clean(row.get("servings_unit"), 30).lower() or "serving"
        if unit in {"each", "dish", "no. 1", "number"}:
            unit = "serving"
        try:
            kcal = round(float(row.get("calories_per_serving_kcal") or 0))
        except ValueError:
            kcal = 0
        if kcal <= 0:
            try:
                kcal = round(float(row.get("calories_per_100g_kcal") or 0))
            except ValueError:
                kcal = 0
            unit = "100 g" if kcal > 0 else unit
        if kcal < 1 or kcal > 2000:
            continue
        serving = unit if unit == "100 g" else f"1 {unit}"
        search = clean(f"{name} {code} {unit} indian recipe dish").lower()
        out.append({
            "sourceKey": f"indb:{code}",
            "name": name,
            "localName": "",
            "category": "DISHES",
            "servingLabel": serving,
            "kcal": kcal,
            "source": "INDB 2024",
            "isEstimate": "0",
            "barcode": "",
            "searchTerms": search,
        })
    return out


def parse_grams(text: str):
    m = re.search(r"(\d+(?:[.,]\d+)?)\s*(g|ml)\b", text or "", re.IGNORECASE)
    if not m:
        return None
    try:
        value = float(m.group(1).replace(",", "."))
        return value if value > 0 else None
    except ValueError:
        return None


def off_rows(parquet: Path):
    import duckdb

    con = duckdb.connect()
    con.execute("SET lambda_syntax='ENABLE_SINGLE_ARROW'")
    url = str(parquet)
    query = f"""
    WITH x AS (
      SELECT *,
        list_extract(list_filter(nutriments, n -> n.name = 'energy-kcal'), 1) AS e,
        list_extract(list_filter(nutriments, n -> n.name = 'energy'), 1) AS e_kj
      FROM read_parquet(?)
      WHERE list_contains(countries_tags, 'en:india')
        AND coalesce(obsolete, false) = false
    )
    SELECT code, product_name, brands, serving_size, serving_quantity,
           categories_tags, quantity, unique_scans_n, last_modified_t,
           e.\"100g\" AS kcal100, e.serving AS kcal_serving,
           e_kj.\"100g\" AS kj100, e_kj.serving AS kj_serving
    FROM x
    WHERE (e IS NOT NULL AND (coalesce(e.\"100g\", 0) > 0 OR coalesce(e.serving, 0) > 0))
       OR (e_kj IS NOT NULL AND (coalesce(e_kj.\"100g\", 0) > 0 OR coalesce(e_kj.serving, 0) > 0))
    """
    result = con.execute(query, [url]).fetchall()
    cols = [d[0] for d in con.description]
    return [dict(zip(cols, row)) for row in result]


def off_records(rows):
    out = []
    for row in rows:
        code = clean(row.get("code"), 32)
        name = text_from(row.get("product_name"))
        brand = text_from(str(row.get("brands") or "").split(",")[0])
        if not code or not name or len(name) < 2:
            continue
        if name.lower() in {"unknown", "product", "test", "food"}:
            continue
        kcal100 = row.get("kcal100") or 0
        kcal_serving = row.get("kcal_serving") or 0
        if not kcal100 and row.get("kj100"):
            kcal100 = float(row["kj100"]) / 4.184
        if not kcal_serving and row.get("kj_serving"):
            kcal_serving = float(row["kj_serving"]) / 4.184
        serving_size = clean(row.get("serving_size"), 60)
        grams = parse_grams(serving_size) or row.get("serving_quantity") or None
        try:
            grams = float(grams) if grams else None
        except (TypeError, ValueError):
            grams = None
        serving_has_unit = bool(re.search(r"[A-Za-z]", serving_size))
        computed = None
        if kcal100 and kcal100 > 0 and grams and 1 <= grams <= 1000:
            computed = float(kcal100) * grams / 100.0
        # Some OFF rows put the per-100g value in the serving field. If the serving is just a
        # bare number, or the serving energy is wildly inconsistent with grams x kcal/100g,
        # use the per-100g value instead of trusting a mislabelled field.
        if not serving_has_unit and not grams:
            kcal = round(float(kcal100)) if kcal100 and kcal100 > 0 else 0
            serving = "100 g" if kcal else ""
        elif kcal_serving and kcal_serving > 0:
            if computed and (kcal_serving > computed * 1.8 or kcal_serving < computed * 0.55):
                kcal = round(computed)
            else:
                kcal = round(float(kcal_serving))
            serving = serving_size if serving_has_unit else f"{grams:g} g"
        elif computed:
            kcal = round(computed)
            serving = serving_size if serving_has_unit else f"{grams:g} g"
        elif kcal100 and kcal100 > 0:
            kcal = round(float(kcal100))
            serving = "100 g"
        else:
            continue
        if not serving:
            continue
        if kcal < 1 or kcal > 2000:
            continue
        if serving.lower() in {"100 g", "100g"} and kcal > 1000:
            continue
        categories = row.get("categories_tags") or []
        if not isinstance(categories, (list, tuple)):
            categories = [str(categories)]
        category_text = " ".join(
            str(c).replace("en:", "").replace("-", " ") for c in categories[:40]
        )
        search = clean(" ".join([name, brand, code, serving, category_text])).lower()
        out.append({
            "sourceKey": f"off:{code}",
            "name": name,
            "localName": brand,
            "category": "PACKAGED",
            "servingLabel": serving,
            "kcal": kcal,
            "source": "Open Food Facts",
            "isEstimate": "0",
            "barcode": code,
            "searchTerms": search,
            "_score": int(row.get("unique_scans_n") or 0),
            "_modified": int(row.get("last_modified_t") or 0),
        })
    # OFF has duplicate barcodes and name/serving duplicates. Keep the most-scanned, newest row.
    best = {}
    for row in out:
        key = (row["name"].lower(), (row["localName"] or "").lower(), row["servingLabel"].lower(), row["kcal"])
        current = best.get(key)
        score = (row["_score"], row["_modified"])
        if current is None or score > (current["_score"], current["_modified"]):
            best[key] = row
    return sorted(best.values(), key=lambda r: (r["name"].lower(), r["localName"].lower()))


def write_tsv(rows, out: Path):
    out.parent.mkdir(parents=True, exist_ok=True)
    with out.open("w", encoding="utf-8", newline="") as f:
        for row in rows:
            values = [
                row["sourceKey"], row["name"], row["localName"], row["category"],
                row["servingLabel"], str(row["kcal"]), row["source"],
                row["isEstimate"], row["barcode"], row["searchTerms"],
            ]
            values = [clean(v, 1000) for v in values]
            # Clean can strip intentional spaces but never tabs; enforce exactly 10 fields.
            while len(values) < 10:
                values.append("")
            f.write("\t".join(values[:10]) + "\n")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--ifct", type=Path, required=True)
    ap.add_argument("--indb", type=Path)
    ap.add_argument("--off", type=Path)
    ap.add_argument("--out", type=Path, required=True)
    ap.add_argument("--skip-off", action="store_true")
    args = ap.parse_args()

    rows = ifct_rows(args.ifct)
    seed = Path("app/src/main/java/dev/redfox/morsel/data/seed/FoodSeed.kt")
    hand_names = set()
    if seed.exists():
        hand_names = {n.lower() for n in re.findall(r'(?:basic|home|city|street|pub|packaged)\("([^"]+)"', seed.read_text())}
    if args.indb and args.indb.exists():
        dishes = [r for r in indb_rows(args.indb) if r["name"].lower() not in hand_names]
        rows.extend(dishes)
        print(f"INDB recipes: {len(dishes)}")
    if not args.skip_off and args.off and args.off.exists():
        off = off_records(off_rows(args.off))
        # Do not duplicate a barcode that is already hand-written in FoodSeed.kt.
        existing = set(re.findall(r'"(\\d{6,14})"', seed.read_text())) if seed.exists() else set()
        off = [r for r in off if r["barcode"] not in existing]
        rows.extend(off)
        print(f"OFF Indian products: {len(off)}")
    elif not args.skip_off:
        print("No OFF parquet supplied; writing IFCT rows only.")
    write_tsv(rows, args.out)
    print(f"Wrote {len(rows)} rows to {args.out}")


if __name__ == "__main__":
    main()
