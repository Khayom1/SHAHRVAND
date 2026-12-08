# SHAHRVAND public release gate — reviewed 2026-12-08

Status: NOT approved for public production distribution. Current main Android 1.0.3 uses versionCode 4. Baseline main `6394613ae7f82c917587f4cb23d637a72a048053` passed [Android CI](https://github.com/Khayom1/SHAHRVAND/actions/runs/47608239541), including backend lifecycle and emulator tests. Candidate packaging was skipped; this is not proof of a signed release. Review and test any subsequent commit independently.

## Changes
- Public rankings replaced by a private progress dashboard. All leaderboard RPC overloads are inaccessible to anon and authenticated roles in the new SHAHRVAND backend.
- Corrected misleading GPS/camera/Health Connect and server-storage descriptions in UI and public website.
- Added public media information, without claiming a launch or fabricated statistics.
- Corrected unresolved Compose test import from CI run 46921257386.

## Mandatory checks before production
- Resolve or explicitly defer 11 existing open PRs; review overlapping branches instead of merging all. Enable a main ruleset requiring PR and the verified CI check; do not claim protection until configured and tested.
- Review Google Play Health apps declaration, Data safety, target audience, deletion, store listing and applicable testing requirements. Obtain an authorized account owner and signing identity; keep keys out of Git. Review Tajik personal data law including hosting/transfers with qualified counsel.
- New independent project `midxfxdrzxmlwuphdpeq` is provisioned and configured in Android. It starts without old accounts; no old production data was accessible or migrated. Previous installations must sign in/register again. Do not claim legacy accounts have been transferred.
- Inspect RLS, grants, private RPCs, auth rate limits, logs, storage, and data retention. SQL privilege checks confirmed leaderboard revocation and RLS on all 12 application tables; complete real account and device testing, including anon, adult and minor isolation.
- Verify in-app and web deletion on their published entry points, session revocation and password recovery. Online registration is restricted to adults at both the UI and server boundary.
- Ensure health and location features remain optional, collect only necessary evidence, and do not contribute to public rankings. Review minor eligibility.
- Pass Android unit and instrumented tests, validate on real devices, verify signed release artifact and privacy disclosures. Debug-signed artifacts are not production releases.
- Publish actual support/contact process and review applicable local legal requirements; update press status only after release approval.

## Account controls and packaging gate
Online account registration is temporarily limited to adults (18+) until a reviewed minor consent process exists; a local guest checklist is available without registration. The backend smoke test covers password-confirmed deletion, account isolation, local sign-out, password change and one-time recovery. Test the Android and web entry points independently. Release APK packaging is manual and must follow successful verification and documented publication approval.

The hosted migration history includes consolidated versions of older SQL files. Do not replay the entire repository migration folder against this existing database. The 1.0.2 quiz-attempt index was applied as migration `20261205200319`; its index validity is confirmed in the database catalog.
