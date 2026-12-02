# SHAHRVAND — Current Architecture

**Snapshot:** 2026-12-02  
**Branch:** `main`  
**Android version:** 1.0.1 (versionCode 2)

## System overview

SHAHRVAND is currently an Android-first application with a Jetpack Compose client and a Supabase backend. The current main branch is materially newer than the original local-only V1 design: it includes account authentication, personal data, server-verified activity sessions, sleep rewards, achievements, and leaderboards.

```mermaid
flowchart TB
  subgraph Android["Android app — :app"]
    Main["MainActivity / Compose navigation"]
    Auth["SupabaseAuthRepository"]
    Personal["PersonalSpace"]
    Competition["CompetitionScreens"]
    Activity["DailyActivityScreens"]
    Location["ActivityLocationService"]
    Sleep["SleepTrackingScreen"]
    Health["Health Connect"]
    Camera["On-device pose analysis"]
    Main --> Auth
    Main --> Personal
    Main --> Competition
    Main --> Activity
    Main --> Sleep
    Activity --> Location
    Activity --> Health
    Activity --> Camera
    Sleep --> Health
  end
  subgraph Supabase["Supabase project"]
    Edge["shahrvand-auth Edge Function"]
    Tables[("Profiles, notes, finance, interests, sessions, sleep")]
    RPC["Server-authoritative RPCs"]
    Catalog[("Public mission catalogue")]
    Leaderboard["Leaderboard and achievement views"]
    Auth --> Edge
    Personal --> Tables
    Competition --> RPC
    Activity --> RPC
    Sleep --> RPC
    RPC --> Tables
    RPC --> Leaderboard
    Main --> Catalog
  end
```

## Android client

Single Gradle module: `:app`, Kotlin, Jetpack Compose, Material 3.

- `MainActivity.kt`: app composition, authentication state, navigation, local preferences, dashboard, profile entry points, and daily progress.
- `SupabaseAuthRepository.kt`: registration, login, session refresh, profile update, and password change through the Supabase Edge Function/Auth API.
- `PersonalSpace.kt`: owner-scoped notes, plans, reports, events, and income/expense records.
- `CompetitionScreens.kt`: weekly tasks, leaderboard periods, rank display, and achievement summary.
- `DailyActivityScreens.kt`: GPS, pose-exercise, and learning tasks; obtains server sessions and submits evidence for verification.
- `ActivityLocationService.kt`: user-started location foreground service and in-memory GPS/step metrics. It now requires an explicit start intent and fine-location permission and does not restart after process death.
- `SleepTrackingScreen.kt`: reads Health Connect sleep sessions after READ_SLEEP permission and requests a server reward only for a qualifying automatic Samsung Health record.
- `ProgressRules.kt`: XP/level calculations, duplicate mission rules, daily progress, and Asia/Dushanbe day-boundary timing.
- `SupabaseMissionRepository.kt`: reads the public mission catalogue with a bundled fallback.
- `ProfileSettings.kt` and `AppTheme.kt`: profile/settings and shared visual system.

The Android manifest declares internet, fine/coarse location, activity recognition, camera, location foreground-service, Health Connect READ_STEPS, and READ_SLEEP permissions. It does not declare background-location, microphone, contacts, or SMS permissions. GPS and camera access are gated by the corresponding user-started activity flow.

## Supabase backend

- `supabase/functions/shahrvand-auth/index.ts`: registration/login/profile/password operations. Supabase secret/service credentials are read from Edge Function environment variables and must never be placed in the Android client.
- `supabase/migrations/`: schema, RLS, private implementation functions, and public RPC wrappers.
- Account/profile data: `shahrvand_profiles` and Supabase Auth.
- Personal space: `shahrvand_notes` and `shahrvand_financial_entries`, with owner-scoped RLS.
- Learning interests: `shahrvand_user_interests`.
- Activity: `shahrvand_activity_sessions`; server functions validate task, date, nonce, evidence shape/ranges, time, and activity-specific thresholds before XP is awarded.
- Sleep: `shahrvand_sleep_completions`; server function checks Dushanbe wake date, source, duration, age target, and one reward per user/date.
- Competition: weekly tasks, completions, achievement awards, and leaderboard RPCs. Leaderboard results expose aggregate rank fields and login to authenticated users.
- Public catalogue: active mission content read by the client.

RLS is enabled on the reviewed owner-specific notes, finance, activity-session, sleep-completion, and interest tables. Public RPCs use constrained private implementations; review each migration before changing privileges or security-definer logic.

## Data and privacy boundaries

- Registration sends first name, optional last name, age, and login. Supabase Auth handles passwords; a technical email identity is derived from the login, so users are not asked for a real email or phone.
- Access and refresh tokens are stored as AES/GCM ciphertext in app-private Android SharedPreferences. The AES key is generated and retained by Android Keystore; legacy plaintext token keys are removed only after encrypted values are durably committed.
- GPS coordinates are processed locally during a task. The activity evidence payload contains distance, sample count, accuracy, maximum speed, step count, and a route hash, not raw coordinates.
- Pose evidence contains derived repetition/frame/visibility/confidence metrics; the pose flow does not upload photos or video.
- Sleep reward requests send wake date, start/end timestamps, source package, and manual flag for eligible automatic Samsung Health data. Sleep stages are not included in the reward payload.
- Notes and finance records are private to the account owner. Leaderboard login and aggregate scores are visible to authenticated users.
- The public privacy disclosure is maintained at `site/privacy/index.html` and mirrored in `docs/PRIVACY_POLICY.md`.

## Web and CI/CD

- `site/`: public static website and privacy page.
- `.github/workflows/web-preview.yml`: the single maintained GitHub Pages deployment workflow. The competing root-static and Jekyll workflows were removed to prevent concurrent deployments to the same Pages environment.
- `.github/workflows/android-ui.yml`: manifest permission guard, unit tests, optimized ARM64 APK, universal APK, and Play AAB builds.

## Known architectural boundaries

- Android is implemented; no iOS client is present in main.
- No Tajikistan map/geospatial product module is present in main.
- Nutrition diary/catalog features are not integrated in main; related work remains in unmerged PRs.
- `MainActivity.kt` remains a large orchestration file and should be decomposed into feature/state/navigation modules before further growth.
- UI/instrumentation/accessibility test coverage is not yet present in the reviewed test tree.
