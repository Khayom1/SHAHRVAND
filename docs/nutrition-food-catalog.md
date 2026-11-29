# SHAHRVAND food catalogue

## Where the data lives

The shared food-composition catalogue lives in Supabase PostgreSQL, in `public.shahrvand_food_catalog`. The Android APK does **not** bundle the catalogue or a large JSON/CSV asset. The app requests only the first page or matching search results, so catalogue growth does not increase APK size.

Personal meal history remains in `public.shahrvand_meal_logs`, protected by owner-scoped RLS. The public-to-authenticated shared catalogue is read-only for app users; food and recipe meal totals are persisted through validated server-side RPCs.

## Current coverage

The first expanded catalogue import contains 450 common foods:
- 77 vegetables
- 43 fruits
- 50 grains and grain products
- 73 meat, fish and egg products
- 37 dairy products
- 41 legumes and nuts
- 10 oils and fats
- 36 prepared foods
- 83 other foods and drinks

Each catalogue record stores values per 100 g, food form/preparation state, a source label and a source URL. Raw and cooked forms are separate records when the source provides separate nutrient profiles (for example, raw vs cooked white rice and raw vs boiled potato).

## Search strategy

1. Search the Supabase catalogue first. Tajik and Russian category terms such as «мева», «сабзавот», «гӯшт», «биринҷ», «равған» and their Russian/English equivalents can open the relevant category.
2. For specific names, search the Tajik, Russian and English name fields.
3. If the user searches for a product not in the shared catalogue, the app can query Open Food Facts while online. Only records with a usable per-100 g energy/protein/carbohydrate/fat panel are offered.
4. When neither source contains a suitable food, the recipe calculator allows a manually entered ingredient with its nutrition label values. Such data are marked as user-entered, not verified.

Open Food Facts results are transient search results rather than silently copied into the shared USDA catalogue. When a user logs one, its source reference is retained in that user's meal snapshot.

## Sources and quality

- USDA FoodData Central (SR Legacy / FNDDS-derived common-food selection): public-domain source data. Every imported record keeps its FDC food-details URL.
- Open Food Facts: community-contributed packaged-food database; entries can be incomplete or inaccurate and are identified as an external source.
- Tajik dishes must be added from a documented recipe with ingredient weights and measured final cooked yield, or from a laboratory analysis. Do not invent nutrient values for local dishes.

The 450-row set is a practical common-food starter catalogue, not a claim that every food worldwide or every Tajik regional recipe is already represented. Search fallback and the manual recipe path cover gaps without inflating the APK.
