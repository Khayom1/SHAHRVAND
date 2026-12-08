# SHAHRVAND privacy

The [public privacy policy](https://khayom1.github.io/SHAHRVAND/privacy/) is the maintained disclosure for SHAHRVAND 1.0.3. Android bundles the same source for the Health Connect permission screen.

- Local plan and shopping data stay in app-private device storage. They remain available when the same account signs in again. The local clear action and in-app account deletion remove that account's local lists.
- Online account deletion is available in Settings → Account and at the [account deletion page](https://khayom1.github.io/SHAHRVAND/delete-account/). The web path cannot clear local data from a user's device.
- Health Connect sleep and step access is optional, separate and read-only. Sleep durations are source session intervals; step totals are aggregates. Health Connect records are not uploaded to Supabase. The local health journal is stored on-device and can be cleared. Verify these disclosures on the candidate build and a real device.
- The current backend was provisioned independently. No historical user accounts or data have been migrated into it.
