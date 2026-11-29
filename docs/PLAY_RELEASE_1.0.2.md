# SHAHRVAND 1.0.2 — Google Play integration candidate

## Integrated Android experience

The release line combines the dark Samsung Health-inspired home dashboard with the newer nutrition and health implementation:

- Daily activity summary through Health Connect, with explicit user permission.
- Nutrition and hydration dashboard showing logged meals, energy, macronutrients, and recorded water intake.
- Food catalogue search in Tajik, Russian, and English, including aliases and manual ingredients.
- Recipe/meal calculation using per-100 g nutrient values and final cooked weight.
- Personal health profile, height, weight history, hydration references, and calorie estimates with age/eligibility boundaries.
- Sleep tracking and adaptive sleep guidance as a health feature only; sleep does not award XP.
- Health Connect vitals are shown only when real connected measurements exist.
- Existing civic/community, learning, and personal-progress areas remain available.

## Android release configuration

- Application ID: `tj.shahrvand.app`
- Version name: `1.0.2`
- Version code: `3`
- Minimum SDK: 26
- Compile SDK / Target SDK: 36 / 36
- Google Play output: multi-ABI Android App Bundle (`playRelease`)
- Direct-install optimized builds remain separate from the Play bundle.

## Data and privacy

- Nutrition catalogue and user meal/water logs are served by the existing Supabase project.
- User health and meal records remain owner-scoped by the database policies.
- Health Connect data is read only after the user grants the corresponding permission.
- Step tracking uses the device step-counter sensor; GPS is not used to manufacture walking distance.
- No background location or microphone permission is declared.
- Sleep is not connected to the XP/reward system.

## Validation required before publication

1. Green Android CI: unit tests, optimized APK variants, and Play AAB.
2. Install and test the release candidate on a physical Android device.
3. Verify registration/login, meal search/logging, water logging, recipe/manual ingredient calculation, health profile, step counter, sleep permissions and sleep advice, dark/light theme, and offline/error states.
4. Verify the final AAB's merged manifest and Play Console Data safety / Health apps declarations.
5. Sign the AAB with the owner's private upload key and verify Play App Signing configuration.

A CI-built AAB is not considered publish-ready until the final signed artifact and physical-device checks are complete.
