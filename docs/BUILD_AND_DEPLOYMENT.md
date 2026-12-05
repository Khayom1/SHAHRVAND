# Build and deployment

**Android version:** 1.0.2 · **Branch:** `main`

Install JDK 17, Android SDK Platform 36 and Gradle 8.13. Run the checks from the repository root.

```bash
gradle :app:testPlayDebugUnitTest :app:lintPlayDebug
bash scripts/android-ui-offline.sh
node scripts/backend-smoke.mjs
```

The UI script uses an already-booted emulator and disables its network before running Compose tests. The backend smoke script creates and deletes synthetic accounts on the project configured in `app/build.gradle.kts`. It exercises normal operations through the Edge Function and PostgREST. Avoid parallel runs from one IP because the project enforces registration and login limits.

## Test packaging

```bash
gradle :app:assembleUniversalOptimized :app:bundlePlayRelease
```

| Output | Path | Certificate |
|---|---|---|
| Universal test APK | `app/build/outputs/apk/universal/optimized/app-universal-optimized.apk` | Android debug certificate |
| Play AAB | `app/build/outputs/bundle/playRelease/app-play-release.aab` | Unsigned by this repository |
| ARM64 test APK | `app/build/outputs/apk/direct/optimized/app-direct-optimized.apk` after `:app:assembleDirectOptimized` | Android debug certificate |

The test APK runs the release optimization pipeline. Verify an APK using Android Build Tools `apksigner verify --print-certs`. A production artifact must use the owner's established upload or signing identity and satisfy the [release gate](PUBLIC_RELEASE_GATE.md).

## Site and backend

GitHub Actions checks and deploys `site/` on a push to `main`. Check the public homepage, privacy and account deletion paths after the Pages job completes.

In the designated Supabase project, inspect functions, roles and applied versions before deployment. Review the project migration history before applying a change. Some earlier versions were applied as consolidated migrations instead of the individual files in this repository.

For Health Connect, verify on a physical device that the sleep permission rationale opens the bundled policy, revocation removes access, and the displayed recording method matches the source. For accessibility, check text scaling, focus order, keyboard use and screen-reader labels in all three supported languages.
