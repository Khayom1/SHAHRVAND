# SHAHRVAND — Privacy and Data-Handling Notice

**Technical snapshot:** 2026-12-02  
**App version in main:** 1.0.1 (versionCode 2)  
**Public policy:** [site/privacy/index.html](../site/privacy/index.html)

> This document describes data flows observed in the current `main` source and Supabase migrations. It is a technical disclosure, not legal advice. The owner must review local child-privacy, health-data, consumer-protection, and app-store requirements before public release.

## Account and profile

- Registration sends first name, optional last name, age, and chosen login to the Supabase Edge Function.
- The function creates a Supabase Auth user and a row in `shahrvand_profiles`. A technical email identity is derived from the login; users are not asked for a real email address or phone number.
- Supabase Auth handles passwords. Passwords are not stored in the application profile table.
- New and migrated access/refresh session tokens are stored as AES/GCM-encrypted values in app-private SharedPreferences; the key is managed by Android Keystore. Legacy plaintext keys are removed only after encrypted persistence succeeds, and the app does not use legacy plaintext values when migration fails.
- The application currently accepts ages 7–120. The reviewed client flow does not implement a verified parent/guardian-consent workflow.

## Personal-space data

- Notes, plans, reports, and events are stored in `shahrvand_notes`.
- Income/expense entries are stored in `shahrvand_financial_entries`, including amount, category, date, and optional comment.
- Selected interest topics are stored in `shahrvand_user_interests`.
- Notes and financial entries have owner-scoped RLS policies and individual delete operations in the app.

## Activity and learning evidence

When a user starts and submits an activity, the app sends a server session identifier, nonce, and evidence JSON to Supabase. The database stores the task, challenge date, timestamps, status, XP, and evidence.

- GPS activities: distance, GPS sample count, average accuracy, maximum speed, step count, and a route hash are submitted. The client processes raw GPS coordinates locally and does not include raw coordinates in the evidence payload.
- Pose exercises: repetition count, camera frame count, pose visibility ratio, and confidence are submitted. The evidence flow does not upload camera images or video.
- Learning activities: foreground time, quiz total/correct count, and selected interest codes are submitted.
- Health Connect READ_STEPS is requested separately; a step total may be included in GPS activity evidence.

Activity sessions are owner-readable under RLS. The current app does not expose a user-facing delete operation for activity evidence.

## Sleep data

- The app reads Health Connect `SleepSessionRecord` only after READ_SLEEP permission is granted.
- Only a qualifying automatic Samsung Health source record is eligible for the +15 XP server reward. Manual records and other providers are not submitted for this reward.
- The app submits wake date, session start/end timestamps, source package, and manual flag to `shahrvand_award_sleep_xp`.
- Supabase stores wake date, week start, start/end timestamps, duration, source package, XP awarded, and user ID in `shahrvand_sleep_completions`.
- Sleep stages are not sent in the award payload. Sleep completion rows are owner-readable under RLS and their XP contributes to aggregate leaderboard results.
- No user-facing delete operation for server-side sleep completions was found in the reviewed client.

## Leaderboard visibility

Authenticated users can request weekly, monthly, and all-time leaderboard views. The client displays login, rank, XP, verified task count, and achievement badges. Profile first/last names and personal notes/financial records are not shown in the leaderboard.

## Permissions and local processing

- GPS location is used only during a user-started location task and is surfaced through a foreground-service notification.
- Camera access is used for on-device pose analysis after permission is granted; only derived metrics are submitted.
- Health Connect READ_STEPS and READ_SLEEP require separate user permissions.
- The reviewed manifest does not declare microphone, contacts, SMS, or background-location permissions.
- Supabase may process IP address, request time, and standard HTTP metadata in service/security logs.
- Local preferences include language/theme/font settings, local daily checklist state, cached totals, and profile display values. Session credentials are stored as encrypted ciphertext after successful migration, with the AES key held by Android Keystore.

## User controls and current gaps

- Users can delete individual notes and financial entries.
- Local reset/sign-out does not delete server-side profile, activity, or sleep records.
- The reviewed client does not provide self-service account deletion or deletion of server-side activity/sleep evidence. Uninstalling the app does not delete Supabase data.
- A private, verified account/data-deletion process and a retention policy should be implemented before public release.
- A verified parental-consent workflow is not present in the reviewed client. This is a release blocker for minors wherever such consent is required.
- Google Play Data safety declarations and jurisdiction-specific legal review must be completed against the final signed artifact and actual deployed Supabase configuration.

## Security and access controls observed

- Notes and financial entries use owner-scoped Row Level Security.
- Activity sessions and sleep completion records use owner-scoped Row Level Security for direct reads; leaderboard RPCs expose aggregate ranking fields to authenticated users.
- The auth Edge Function uses Supabase service credentials server-side; no service-role key is included in the Android build configuration reviewed here.
- This document is not a substitute for a full Supabase policy review, penetration test, retention assessment, or legal review.
