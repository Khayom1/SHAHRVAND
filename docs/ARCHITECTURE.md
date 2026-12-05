# SHAHRVAND architecture

SHAHRVAND 1.0.2 uses Compose Material 3 with Tajik, Russian and English UI text. Android 8.0 is the minimum supported platform.

| Area | Entry point | Storage and trust boundary |
|---|---|---|
| Navigation, authentication and session | `MainActivity.kt`, `SupabaseAuthRepository.kt` | App settings and encrypted tokens on device. The Edge Function validates sensitive account operations. |
| Guest and offline tools | `LocalLifeHub.kt`, `LocalToolRules.kt`, `EverydayGuidesScreen.kt` | App-private device data separated by guest or account. Calendar insertion is handed to an external app. |
| Cloud notes and finance | `PersonalSpace.kt` | Supabase PostgREST with ownership and live-session RLS checks. TJS amounts use exact decimals. |
| Learning and progress | `CompetitionScreens.kt`, `SupabaseMissionRepository.kt` | Built-in optional habits, optional public catalogue and an adult account RPC for daily quiz results. Progress is private. |
| Sleep | `SleepTrackingScreen.kt`, `PrivacyPolicyActivity.kt` | Optional Health Connect read permission. Source records stay on-device. The Android rationale bundles the public policy. |
| Public site | `site/` | GitHub Pages. The deletion page calls the same credential-confirmation and deletion flow without persisting credentials or tokens. |

Encrypted tokens use AES/GCM with Android Keystore. The refresh coordinator prevents concurrent reuse of a rotating refresh token. Android local sign-out calls Supabase Auth with local scope. Admin password updates and recovery revoke existing sessions. An authenticated Edge request checks the bearer identity, adult profile and live session.

The database enforces owner scope and checks for an active session on personal tables and sensitive RPCs. Some legacy tables remain for compatibility. Old tracking, sleep reward and leaderboard RPCs are unavailable to app accounts, and the Android app contains no implementation for camera, location or step tracking.

See [current verification and release gates](PUBLIC_RELEASE_GATE.md) and [deployment instructions](BUILD_AND_DEPLOYMENT.md).
