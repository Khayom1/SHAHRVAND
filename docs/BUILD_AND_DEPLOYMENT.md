# SHAHRVAND — Android build and deployment

**Application ID:** `tj.shahrvand.app`  
**Current branch:** `release/play-v1.1.0`  
**Current app version:** `1.2.0` (`versionCode=4`)

## Build environment

- JDK 17
- Android SDK / compile SDK 36
- Android Gradle Plugin 8.13.2
- Gradle 8.13
- Kotlin 2.2.21
- Minimum Android version: API 26

The repository currently has no Gradle wrapper. Use the Gradle executable supplied by Android Studio or GitHub Actions.

## CI build outputs

The workflow `.github/workflows/android-ui.yml` runs unit tests and creates three outputs:

| Variant | Output | Purpose |
|---|---|---|
| Direct ARM64 optimized APK | `app/build/outputs/apk/direct/optimized/app-direct-optimized.apk` | Testing on ARM64 Android devices |
| Universal optimized APK | `app/build/outputs/apk/universal/optimized/app-universal-optimized.apk` | Testing on other supported Android ABIs |
| Play App Bundle | `app/build/outputs/bundle/playRelease/app-play-release.aab` | Google Play submission |

The workflow uploads each output as a separate Actions artifact. These artifacts are temporary CI downloads, not published app releases.

The `optimized` build type is a test build. When stable signing secrets are unavailable, it is signed with the CI debug key. Do not use such a rotating CI-signed APK as the starting installation for future direct in-app updates.

## Stable signing

Direct APK updates must use the same private signing key as the version already installed on the phone. Never commit a keystore or its passwords to the repository.

Create these repository Actions secrets:

- `SHAHRVAND_KEYSTORE_BASE64`: Base64-encoded JKS/PKCS12 keystore.
- `SHAHRVAND_KEYSTORE_PASSWORD`: keystore password.
- `SHAHRVAND_KEY_ALIAS`: signing key alias.
- `SHAHRVAND_KEY_PASSWORD`: private key password.

The Gradle build reads these values from environment variables and uses them for the distribution signing config. Keep a secure offline backup of the keystore and passwords; losing the key can prevent future APK updates.

## Publishing a direct APK release

The workflow `.github/workflows/publish-android-release.yml` runs when a version tag such as `v1.1.1` is pushed.

Before tagging a release:

1. Increase `versionCode` in `app/build.gradle.kts`; it must always be greater than the version currently installed.
2. Update `versionName`.
3. Confirm all four stable signing secrets are configured.
4. Confirm the first installed production APK was signed with that same keystore.

The workflow builds `:app:assembleDirectRelease`, publishes one ARM64 APK named `shahrvand-arm64-v{versionCode}.apk`, and publishes its SHA-256 checksum file. The app checks the latest non-draft, non-prerelease GitHub release and only offers the direct update when the release version code is higher and GitHub provides the asset digest.

The updater downloads only that APK. Before opening Android's package installer, it calculates the downloaded file's SHA-256 and compares it with GitHub's release-asset digest. It does not download feature packs, model files, or unrelated assets.

A direct APK update replaces the existing package `tj.shahrvand.app`; it is not a second application. Android still requires the user to allow installs from this source and confirm the update. The existing app data is retained when the package ID and signing certificate match and the user chooses a normal update.

## Google Play in-app updates

The `play` flavor uses the Google Play In-App Updates library. Its update card appears only when Google Play reports that a newer version is available and the immediate update flow is allowed. Google Play downloads and applies the update to the installed app and restarts it as required.

This flow requires the app to be installed through Google Play and the new version to be published to an eligible Play track. It does not apply to an APK installed directly from a browser or GitHub.

## Distribution-specific permissions

`REQUEST_INSTALL_PACKAGES` is declared only in the `direct` and `universal` flavor manifests. It is not declared in the main manifest used by the Play flavor. The direct updater therefore uses Android's package installer only for sideloaded builds; the Play flavor uses Google Play's in-app update flow.

The main manifest keeps tracking permissions scoped to the features that request them. It does not request background location or microphone access.

## Manual device verification

On a physical Android device, verify:

1. Fresh install and sign-in / sign-out.
2. Settings opens to the settings categories, not directly to account fields.
3. Account and profile fields open only after selecting **Ҳисоб ва профил**.
4. Language, appearance, font size, and theme settings persist after restarting the app.
5. No update card is shown when the installed version is current or when no verified release exists.
6. When a higher verified version exists, the card appears, one APK is downloaded, and checksum verification succeeds before the package installer opens.
7. Direct update uses the same signing key and preserves the existing account and local app data.
8. Play update is tested through a Play test track; a direct APK installation cannot validate Play's in-app update flow.
9. Health Connect permissions are requested only after the related feature is opened and the user chooses to connect.
10. Nutrition, water, sleep, and activity data remain available after an ordinary app update.

A green CI build verifies compilation, unit tests, and artifact generation. It is not a substitute for physical-device testing or store-policy review.
