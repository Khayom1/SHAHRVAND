# SHAHRVAND — Release Scope and Readiness

**Current app version:** 1.0.1 (versionCode 2)  
**Snapshot:** 2026-12-02  
**Branch:** `main`

## Current product

SHAHRVAND is an Android-first citizen wellbeing and personal-development platform. The current main branch includes:

- Account registration/login, profile editing, and password change.
- Tajik/Russian/English interface and theme settings.
- Dashboard, daily/weekly tasks, learning interests, XP/levels, achievements, and leaderboard.
- Personal notes, plans, reports, events, and income/expense records.
- GPS walking/running/cycling tasks with foreground location tracking and server-side evidence verification.
- Pose-exercise tasks with on-device camera analysis.
- Learning tasks with foreground-time and quiz evidence.
- Health Connect READ_STEPS and READ_SLEEP; qualifying automatic Samsung Health sleep records can earn server-authoritative XP.
- Supabase-backed profiles, personal data, activity sessions, sleep rewards, and public mission catalogue.
- Public website and multilingual privacy disclosure.

## Current boundaries

The following are not implemented in main and must not be described as shipped:

- iOS application.
- Tajikistan maps, route planning, or a verified geographic/civic-services data layer.
- Integrated nutrition diary/catalog.
- Full community feed, direct messaging, or challenge moderation.
- Self-service account deletion and deletion of server-side activity/sleep evidence.
- Verified parent/guardian consent workflow.
- Automated Compose UI, instrumentation, and accessibility tests.

Related nutrition/health/UI code exists in open pull requests, but those branches are not part of main until reviewed, integrated, and tested.

## Trust and privacy principles

- Server-side activity and sleep rewards are authoritative; local counters are not proof of verified activity.
- GPS raw coordinates are processed on-device; the current activity evidence payload sends derived metrics and a route hash.
- Pose evidence sends derived metrics, not photos or video.
- Eligible automatic Samsung Health sleep rewards send wake date, start/end timestamps, source package, and manual flag; sleep stages are not sent.
- Personal notes and finance entries are owner-scoped. Authenticated leaderboard views expose login and aggregate score/rank fields.
- Health, location, and camera access require user action and relevant Android/Health Connect permission.
- Never add medical diagnosis, hidden background tracking, or unapproved third-party data sharing.

## Publication gates

1. Implement a private, verified account/data deletion process and define retention periods.
2. Resolve child/guardian consent and applicable local legal/store requirements before offering accounts to minors.
3. Harden session-token storage and preserve sessions during temporary network outages.
4. Validate Supabase RLS/RPC privileges against the deployed project and review logs for sensitive-data leakage.
5. Complete physical Android device testing: auth, Health Connect, GPS foreground lifecycle, pose/camera, battery, and offline/error paths.
6. Add Compose UI, screen-reader, font-scaling, contrast, and localization tests.
7. Complete maps/geodata and nutrition only after approved sources, data ownership, and privacy design are established.
8. Run the final Android CI on the release candidate and sign artifacts with an owner-controlled production key.
9. Complete Google Play audience, content-rating, and Data safety declarations against the final signed artifact.
10. Verify the public landing and privacy pages after Pages deployment.

A green CI run is necessary but does not prove physical-device usability, legal compliance, or production readiness.
