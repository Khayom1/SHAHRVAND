# SHAHRVAND — Build and Deployment

**Current version:** 1.0.1 · **Snapshot:** 2026-12-02 · **Branch:** `main`

## Requirements

- JDK 17
- Android SDK Platform 36
- Gradle 8.13
- Android Gradle Plugin 8.13.2
- Kotlin 2.2.21

The repository does not currently include a Gradle wrapper. Use installed Gradle 8.13 or GitHub Actions.

## Local verification and build

From the repository root:

```bash
gradle :app:testPlayDebugUnitTest
gradle :app:assembleDirectOptimized
gradle :app:assembleUniversalOptimized
gradle :app:bundlePlayRelease
```

Expected artifacts:

```text
app/build/outputs/apk/direct/optimized/app-direct-optimized.apk
app/build/outputs/apk/universal/optimized/app-universal-optimized.apk
app/build/outputs/bundle/playRelease/app-play-release.aab
```

The optimized direct/universal APK variants use the debug signing configuration for installable test builds. The Play release AAB is not signed with an owner-controlled production upload key by this workflow. Keep production keystores and passwords outside source control and sign the final release through an owner-controlled process.

## Android CI

Workflow: `.github/workflows/android-ui.yml`

Triggers:
- Push to `main`, `release/**`, `optimization/**`, or `feature/**`.
- Pull request targeting `main`.
- Manual workflow dispatch.

Steps:
1. Checkout and set up JDK 17 / Gradle 8.13.
2. Check required location, camera, Health Connect, and location foreground-service permissions.
3. Reject `ACCESS_BACKGROUND_LOCATION` and `RECORD_AUDIO` declarations.
4. Run `:app:testPlayDebugUnitTest`.
5. Build direct optimized ARM64 APK, universal optimized APK, and Play release AAB.
6. Report artifact sizes and upload all three artifacts.

A successful CI run validates the configured unit tests/build variants, not real-device GPS, Health Connect, camera, accessibility, or Play signing.

## Public website

The only maintained Pages deployment workflow is `.github/workflows/web-preview.yml`. It validates `site/index.html` and `site/privacy/index.html`, uploads the `site/` directory, and deploys it to GitHub Pages. The previous duplicate root-static and Jekyll deployment workflows were removed to avoid competing deployments.

Repository Pages source must be set to **GitHub Actions**. Expected pages:

- `https://khayom1.github.io/SHAHRVAND/`
- `https://khayom1.github.io/SHAHRVAND/privacy/`

After a Pages workflow completes, verify both URLs and check the deployment environment result.

## Supabase configuration

The Android client uses the project URL and public publishable key configured in `app/build.gradle.kts`. The publishable key is not a service-role secret. Supabase service-role/secret credentials must remain in Edge Function environment variables and must never be placed in the Android APK, source, logs, or issue comments.

The current client uses:
- Supabase Edge Function `shahrvand-auth` for registration/login/profile/password operations.
- PostgREST owner-scoped tables for personal records.
- RPCs for activity/sleep rewards, weekly tasks, and personal achievements; public leaderboard calls are disabled.
- Public mission catalogue with bundled fallback.

Verify RLS, RPC grants, and deployed Edge Function configuration against the actual Supabase project before release; migrations alone do not prove production settings match.

## Physical-device verification

Before distribution, test at least:
1. Registration, login, profile/password changes, session refresh, and temporary offline recovery.
2. Notes and finance create/edit/delete, account isolation, and local reset.
3. Dushanbe midnight rollover while app remains open and after resume.
4. GPS permission denial, approximate-vs-precise location, foreground notification, stop/leave behavior, and process death.
5. Camera permission and on-device pose analysis without media upload.
6. Health Connect READ_STEPS/READ_SLEEP consent, revocation, source restrictions, and duplicate sleep reward handling.
7. Personal achievements, server XP, and denial of all legacy public leaderboard calls.
8. Tajik/Russian/English, screen readers, contrast, large font, and narrow screens.
9. Battery, memory, poor network, backend outage, and API error paths.

## Publication gates

Complete child/guardian-consent review, server-data deletion/retention, token-storage hardening, privacy/legal review, Google Play Data safety/audience declarations, production signing, and final physical-device verification before public release.

## Independent SHAHRVAND backend (2026-12-05)

Project: `midxfxdrzxmlwuphdpeq` (Mumbai, DeltaForceDB). Fresh database: no legacy user accounts or personal data transferred. Android uses this endpoint and its public publishable key; previous stored sessions are cleared when the backend changes. The auth foundation migration must run before the remaining migrations. For this initial remote deployment the foundation was applied separately and the 18 subsequent SQL files were applied in order in one migration named `shahrvand_application_schema_and_privacy`; reconcile migration history before automated CLI pushes. The `shahrvand-auth` Edge Function is active with gateway JWT verification disabled to permit login/register, and verifies user tokens in authenticated actions itself. The registration limiter allowed five attempts and refused the sixth in a SQL test. All 12 application tables have RLS; no leaderboard overload grants access to anon or authenticated. The private rate-limit table intentionally has no client policies. Complete real-device registration, login, refresh, account isolation and deletion tests before publication.

### Daily tasks redesign
The active task screen now uses local optional habits and a private server-graded daily quiz. Legacy activity, weekly completion and sleep reward endpoints are revoked. See [DAILY_TASKS_V2.md](DAILY_TASKS_V2.md) for validation and limitations. The new migration was applied separately after the combined initial migration. Legacy GPS and camera physical-device checks are not part of the new task flow; remove obsolete permission declarations before store publication. Sleep display is local-only.
