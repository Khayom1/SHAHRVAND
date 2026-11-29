# SHAHRVAND Privacy Policy

**Version:** 1.0.2  
**Effective date:** 29 November 2026  
**Public policy page:** https://veyrost.is-a.dev/privacy/ (if this address is not the deployed Pages URL, use the repository's published privacy page)

This policy describes the current SHAHRVAND Android app, including account, health-profile, nutrition, hydration, activity, and sleep features.

## 1. Account and profile information

To use account-based features, the app processes the username, first name, optional last name, age, and password. Supabase Auth handles the password; SHAHRVAND does not store the raw password in its profile table. A real email address or phone number is not requested from the user. The app also stores the selected interface language and theme preference on the device.

## 2. Health profile information

If the user chooses to complete the health profile, the app sends the following user-entered information to the SHAHRVAND Supabase project: height, weight measurements, sex at birth, activity level, health goal, and optional waist measurement, resting heart rate, blood-pressure values, allergies, and health-condition notes. These records are associated with the signed-in account and protected by owner-scoped database access rules. The app provides a control to delete the user's health-profile data.

Health estimates are informational wellness calculations. They are not a diagnosis, medical device output, or substitute for advice from a qualified healthcare professional.

## 3. Food, nutrition, and water records

When a user logs food or water, the app sends the meal name, portion size, calculation inputs/results, nutrient values, timestamps, and water volume to Supabase. Recipe entries may include ingredient names, gram amounts, user-entered nutrient values, and source references. Meal and water records are associated with the signed-in account; users can delete individual entries in the app.

Food search first queries the SHAHRVAND food catalogue. If no local catalogue results are found, the app may send the typed food-search term to Open Food Facts to retrieve packaged-food information. The app does not send the user's account password or health profile to Open Food Facts. Open Food Facts handles that search request under its own privacy policy.

## 4. Health Connect and device sensors

After the user grants the relevant Health Connect permissions, SHAHRVAND can read steps, active calories, exercise sessions, sleep sessions, resting heart rate, blood pressure, and oxygen-saturation records for the corresponding dashboard or health screen. These Health Connect records are processed on the device and are not uploaded as raw health-record histories to SHAHRVAND's server.

The device step-counter service stores daily step totals locally. When a user starts a GPS walking/running challenge, the app may use location on the device while that challenge is active and submit challenge-verification summaries such as distance, sample count, average location accuracy, maximum speed, step count, and a route hash. The app does not submit a raw GPS coordinate trail. The challenge result and verification metrics are associated with the user's account.

Sleep records are used for personal sleep insights on the device only. Sleep does not award XP and is not submitted to the leaderboard.

## 5. Camera and exercise analysis

For pose-based exercise challenges, the camera is used while the user runs the exercise. Pose analysis is performed on the device. The app submits exercise-verification metrics such as repetition count, frame count, visibility ratio, and pose confidence; it does not upload the camera video or raw frames.

## 6. Other app records and network logs

If used, personal notes, plans, reports, events, financial entries, and selected interests are stored in Supabase and associated with the signed-in account. Row Level Security policies restrict personal records to their owner. Supabase may process IP address, request time, and standard connection metadata in operational and security logs.

SHAHRVAND does not sell personal data and does not include advertising or behavioural-advertising SDKs.

## 7. User controls and deletion

- Health-profile data can be deleted using the health-data deletion control in the app.
- Individual meal and water records can be deleted from the nutrition section.
- Other personal records can be deleted from their corresponding sections where the app provides that control.
- Revoking Health Connect permissions stops future reads of the corresponding data.
- Clearing local app data or uninstalling the app does not delete records already stored in Supabase.

A full account-deletion control is not currently available in the Android app. Do not post passwords, health details, or other sensitive information in public GitHub issues.

## 8. Children and safety

SHAHRVAND includes age groups for 7–12, 13–17, and 18+. A parent or legal guardian should supervise use by children and review any information entered into the app. Do not enter information that is not needed for the selected feature. Outdoor activities should be performed safely and with appropriate adult permission.

## 9. Third-party services

- **Supabase:** account authentication, profile and personal-record storage, and the food catalogue.
- **Open Food Facts:** optional fallback search for packaged-food information.
- **Android Health Connect:** on-device access to health and fitness records after user permission.

Each service processes information under its own terms and privacy policy.

## 10. Contact and policy updates

The policy will be updated when the app's data practices change. For privacy questions, use the SHAHRVAND project contact route. Do not include sensitive personal information in public issue reports.

