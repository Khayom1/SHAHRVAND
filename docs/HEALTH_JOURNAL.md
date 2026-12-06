# SHAHRVAND health journal

The health diary stores water (mL), walks and workouts (minutes), food portions (grams), sleep intervals and optional profile attributes on-device. Guest and account storage are separate. The 7-day ring and badges count days with entries. Health records are not sent to Supabase.

## Food data

The offline catalogue is generated from [USDA FoodData Central SR Legacy](https://fdc.nal.usda.gov/download-datasets/) (April 2018 release, CSV). USDA FoodData Central data are public domain. Nutrient ID 1008 supplies kcal per 100 grams. Entries retain the USDA ID and preparation details. The included Tajik and Russian aliases cover common produce and ingredients. Other USDA records retain their original names.

For Tajik dishes, measured ingredient quantities and final cooked weight yield a recipe-specific kcal estimate. Use the nutrition label for packaged foods without a matching entry. Missing energy remains unknown. Age 18+ sees food energy values. An optional 19+ calculator uses [NASEM 2023 adult maintenance energy equations](https://www.nationalacademies.org/read/26818/chapter/2). The estimate is separate from logged meals and is not used as a budget, exercise goal, or calorie deficit.

Rebuild the catalogue with:

```shell
python3 scripts/import-food-catalog.py /path/to/FoodData_Central_sr_legacy_food_csv_2018-04.zip app/src/main/assets/foods-sr.tsv.gz
```

## Device data and updates

Health Connect step totals use the aggregate API with separately requested permission. Sleep sessions are imported from permitted providers and labeled by recording method. The short-interval message follows [CDC age guidance](https://www.cdc.gov/sleep/about/) and avoids inferring a sleep disorder. The app cannot infer sleep onset from device inactivity.

Online registration remains 18+. Younger guests can use the journal locally. Release testing requires a physical Health Connect-capable device and a Google Play test track. The Play build uses the [Play in-app update flow](https://developer.android.com/guide/playcore/in-app-updates/kotlin-java). Direct-install updates require the same signing certificate and a higher version code.

The optimized preview uses a separate application ID so that it can run alongside an existing installation. The regular Play bundle retains the production application ID. The Android asset builder expands the source .gz catalogue to foods-sr.tsv during packaging.
