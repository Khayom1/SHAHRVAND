# SHAHRVAND public release gate — 2026-12-05

Status: NOT approved for public production distribution. Existing Android versionName is 1.0.1; do not downgrade versionCode or reuse a published version label. 

## Changes
- Public rankings replaced by a private-growth information screen in Android. A migration is provided to revoke all existing public leaderboard RPC access; it must be applied to the correct production project.
- Corrected misleading GPS/camera/Health Connect and server-storage descriptions in UI and public website.
- Added public media information, without claiming a launch or fabricated statistics.
- Corrected unresolved Compose test import from CI run 46921257386.

## Mandatory checks before production
- Verify access to the actual project configured in app/build.gradle.kts (bgfcpnlxztziigrsyuqp). Never redirect existing accounts to a different project without an approved migration.
- Inspect RLS, grants, private RPCs, auth rate limits, logs, storage, and data retention. Apply the leaderboard suspension migration and test as anon, adult and minor authenticated accounts. Confirm all historical leaderboard overloads are inaccessible.
- Implement and verify private account deletion, revocation, recovery, and age-appropriate consent. No public release before these controls are validated.
- Ensure health and location features remain optional, collect only necessary evidence, and do not contribute to public rankings. Review minor eligibility.
- Pass Android unit and instrumented tests, validate on real devices, verify signed release artifact and privacy disclosures. Debug-signed artifacts are not production releases.
- Publish actual support/contact process and review applicable local legal requirements; update press status only after release approval.
