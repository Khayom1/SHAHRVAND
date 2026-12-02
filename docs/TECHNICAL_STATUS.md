# SHAHRVAND — Technical Status

**Snapshot:** 2026-12-02  
**Branch:** `main`  
**App version:** 1.0.1 (versionCode 2)

## Product capabilities in main

- Account registration, login, session refresh, profile update, and password change.
- Tajik/Russian/English interface strings and theme settings.
- Dashboard, daily/weekly tasks, learning interests, XP, levels, streak/daily progress, achievements, and leaderboard.
- Personal space with notes/plans/reports/events and personal income/expense entries.
- GPS walking/running/cycling tasks with foreground tracking and server-side evidence validation.
- Pose-based exercise tasks using on-device camera analysis.
- Learning tasks with foreground-time and quiz evidence.
- Health Connect READ_STEPS and READ_SLEEP integrations; qualifying automatic Samsung Health sleep sessions can receive server-authoritative XP.
- Supabase public mission catalogue with bundled fallback.
- Public static website and multilingual privacy disclosure.

## Explicitly not implemented in main

- iOS application.
- Tajikistan maps, route planning, civic-service map, or a verified geographic data layer.
- Integrated nutrition diary/catalog in the main branch.
- In-app chat/community feeds and full local challenge moderation.
- Self-service account deletion or server-side activity/sleep evidence deletion.
- Verified parental/guardian consent workflow.
- Automated UI/instrumentation/accessibility test suite.

Nutrition and expanded health/UI work exists in open, unmerged pull requests; it must not be treated as released main-branch functionality until integrated and verified.

## Android configuration

| Setting | Value |
|---|---|
| Application ID | `tj.shahrvand.app` |
| Version | `1.0.1` / code `2` |
| Min SDK | 26 |
| Compile / target SDK | 36 / 36 |
| Java target | 17 |
| Kotlin | 2.2.21 |
| Android Gradle Plugin | 8.13.2 |
| CI Gradle | 8.13 |

The Play variant is multi-ABI. Direct optimized APK output is ARM64-only; a universal APK and Play AAB are also built. Release artifacts from CI are not signed with an owner-controlled production release key.

## Server and data

Supabase is used for account authentication, profiles, personal space, interest selection, activity sessions, sleep rewards, achievements, leaderboards, and the public mission catalogue. User-specific rows use RLS in the reviewed migrations. The Android build contains the Supabase URL and publishable key only; service credentials belong in Edge Function secrets.

Activity XP and sleep XP are server-authoritative. GPS evidence submits derived metrics and a route hash, not raw coordinates. Pose evidence submits derived metrics, not images/video. Eligible automatic Samsung Health sleep rewards submit date/timestamps/source metadata; sleep stages are not submitted.

See [the current privacy/data-flow notice](PRIVACY_POLICY.md) and [the public policy page](../site/privacy/index.html).

## QA and automation

The Android workflow runs:
- Manifest permission guard, including rejection of background-location and microphone permissions.
- `:app:testPlayDebugUnitTest`.
- `:app:assembleDirectOptimized`.
- `:app:assembleUniversalOptimized`.
- `:app:bundlePlayRelease`.

Current unit-test files:
- `ProgressRulesTest.kt`
- `SleepRulesTest.kt`
- `InterestSelectionRulesTest.kt`
- `ActivityTrackingServiceRulesTest.kt`

No UI/instrumentation or automated accessibility tests were found in the current test tree. Physical-device testing remains necessary for Health Connect permissions, foreground GPS behavior, camera pose processing, battery usage, and font scaling/screen-reader behavior.

The public website is deployed by the single maintained `web-preview.yml` workflow. The duplicate `static.yml` and `jekyll-gh-pages.yml` workflows have been removed to avoid competing deployments.

## High-priority risks and release gates

1. **Account/data deletion:** the app can delete individual notes and financial entries, but has no self-service account deletion or user-facing deletion for server-side activity/sleep evidence. Implement a verified private request flow and retention/deletion policy.
2. **Minors:** accounts from age 7 are accepted, but the reviewed client has no verified parent/guardian-consent workflow. Resolve legal and product safeguards before public release to minors.
3. **Session-token storage:** access/refresh tokens are held in app-private SharedPreferences; evaluate Android Keystore-backed encryption and safe token migration.
4. **Transient authentication failures:** the current main flow clears the local session on any token-refresh exception. A temporary network/server failure can therefore sign the user out; distinguish invalid/expired refresh credentials from transient failures.
5. **Privacy assurance:** validate Supabase RLS and RPC privileges against the deployed project, not only migration files; review logs for accidental personal-data leakage.
6. **Accessibility and localization:** add Compose UI tests for Tajik/Russian/English, screen readers, contrast, font scaling, and narrow/large screens.
7. **Performance:** GPS route hashing currently recalculates a digest from the accumulated in-memory route string on every accepted sample; profile it and consider incremental hashing.
8. **Maintainability:** split the large MainActivity orchestration into feature-level state holders and navigation boundaries.
9. **Release signing/device QA:** test on real Android devices and sign with an owner-controlled production keystore before Play submission.

## Repository integration status

As of this snapshot, PRs #1 and #5–#14 remain open/unmerged. PRs #2–#4 are merged. Do not assume any code on feature/release branches is present in main; compare and validate before integration. Main is the current direct-work branch, but all GitHub protections and required checks must remain respected.

## Current next initiatives

- Implement account deletion, retention, and export controls with server-side auditability.
- Add a parent/guardian consent and child-safety model before onboarding minors.
- Harden session storage and make token refresh resilient to temporary network failure.
- Add UI/accessibility/instrumentation coverage.
- Integrate nutrition and health PR work only after diff review, conflict resolution, and CI.
- Design a verified Tajikistan maps/geodata module with an approved data source.
