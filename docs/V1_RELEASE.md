# SHAHRVAND — Release Scope and Readiness

**Android candidate:** 1.0.3 (versionCode 4)  
**Audit snapshot:** 2026-12-08 · main at `6394613ae7f82c917587f4cb23d637a72a048053`  
**Public production release:** NOT APPROVED

## Current product and boundaries

- Kotlin/Compose, application ID `tj.shahrvand.app`, min SDK 26, target and compile SDK 36.
- Tajik, Russian and English; local guest planner, shopping, unit-price comparison, calendar handoff, focus timer and guides. Guest and account storage are separate.
- Online accounts are restricted to adults (18+) pending a reviewed consent process. Account notes and financial entries are private; the backend smoke test checks account isolation, recovery, session revocation and deletion.
- The current Android manifest declares Internet and optional Health Connect sleep/steps permissions; it declares no GPS, camera, microphone or activity-recognition permissions. Permission declarations alone do not establish that a feature works.
- Current instrumentation tests cover guest water logging and local food catalogue search and gram logging; these are not proof of comprehensive nutrition data quality or medical suitability. Health data must not affect public rankings. Do not introduce restrictive weight goals for minors.
- Live database metadata confirms RLS on 11 public and four private application tables. Both leaderboard overloads and legacy sleep/activity reward RPCs deny execution to anon and authenticated. No new public ranking is approved.
- The independently provisioned backend has nine recorded migrations. Do not replay historical SQL indiscriminately; old accounts were not migrated.
- PR #16 remains a draft; its voluntary civic activities are not claimed as shipped. Older open PRs require dependency-aware review, not blanket merges.

## Publication gates

| Gate | Evidence / disposition |
|---|---|
| Android unit tests, compilation, lint, Compose smoke | main run [47608239541](https://github.com/Khayom1/SHAHRVAND/actions/runs/47608239541) succeeded; later run 48003332606 cancelled |
| PR #16 candidate | push run 48003631881 passed; [PR run 48003646078](https://github.com/Khayom1/SHAHRVAND/actions/runs/48003646078) failed in packagedFoodCatalogueSupportsTajikSearchAndGramLogging with a Compose measure/layout exception; diagnose before merge |
| Backend integration | prior CI lifecycle step passed; independent end-to-end retest NOT RUN in this audit |
| Backend isolation | RLS enabled and selected grants verified by read-only catalog queries; full policy review, retention, and staging isolation remain open |
| Password security | Supabase advisor warns leaked-password protection is disabled; establish approved mitigation without assuming a paid plan |
| CI isolation | backend-smoke.mjs derives the endpoint from app Gradle configuration and creates/deletes synthetic accounts; move write-based integration tests to an explicitly isolated backend before treating them as a release gate |
| Artifacts | manual packaging steps skipped in main run 47608239541; release signing, artifact verification and rollback remain open |
| Real devices | Health Connect, Keystore, offline lifecycle, low-end performance, accessibility and localization NOT VERIFIED |
| Public website | repository source inspected; live Pages, account deletion entry point and actual release assets NOT VERIFIED |
| Privacy and distribution | review current health permissions, age controls, retention, support, legal obligations and store disclosures against final signed artifact |

Do not merge a failing candidate, loosen tests to obtain a green run, or represent an unsigned/debug-signed package as a production release. No production database changes were made during this audit.

See [current release gate](PUBLIC_RELEASE_GATE.md), [technical status](TECHNICAL_STATUS.md), [architecture](ARCHITECTURE.md) and [privacy](PRIVACY_POLICY.md). Historical snapshots may describe older versions; use the candidate's exact source and CI evidence for decisions.
