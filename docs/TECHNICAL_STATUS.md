# SHAHRVAND technical status

**Snapshot:** 6 December 2026 · **Version:** 1.0.2 (code 3) · **Branch:** `main`

- Home prioritizes due tasks. The offline planner, shopping list, price comparisons, focus timer and guides are available in guest mode. Guest and account records use separate device scopes.
- Online accounts require age 18 or above. Cloud notes and exact-decimal TJS finance records are private to the account. Quiz answers are server-scored, and optional habits are self-reported. Public rankings are disabled.
- Sleep history reads Health Connect with consent, states the source and recording method, and leaves records on the phone.
- CameraX, ML Kit pose detection, GPS/step tracking and unreachable weekly competition UI were removed.
- Edge authentication version 6 and the quiz-attempt index are deployed. Synthetic account checks exercised refresh, cross-account isolation, recovery, sign-out and account deletion. See the Android GitHub Actions run for the result of the emulator tests on each commit.
- Android runtime dependency scanning identified the old Guava Android version brought in by Health Connect. The build constrains it to the patched version. The R8 and resource-shrinking paths are exercised by the test APK and unsigned bundle.
- Signing, real-device testing, full localization and accessibility walkthroughs, and Play Console declarations still determine public release readiness.

See [architecture](ARCHITECTURE.md), [release notes](RELEASE_NOTES_1.0.2.md), and the [release gate](PUBLIC_RELEASE_GATE.md).
