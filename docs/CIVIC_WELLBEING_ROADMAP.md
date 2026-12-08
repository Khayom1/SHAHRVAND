# SHAHRVAND — Civic wellbeing and release roadmap

Status: proposal and release checklist; not a claim of deployed features. Reviewed 2026-12-08.

## Product principle
Help people spend less unnecessary time on their phone and more time learning, resting, connecting with others, and participating safely in their community. Tajik-first, Russian and English parity, low-bandwidth and offline-first. No ads or engagement-maximizing design as a proposed default. No public health or civic score, penalties, streak loss, or forced activity.

## P0 — release 1.0.3
- Keep verified main baseline; review overlapping open PRs by dependency and reject superseded changes explicitly.
- Protect main with PR and passing Android CI; review changes and record rollback.
- Produce a candidate with manual CI packaging; test optimized APK on real Android 8+ and Health Connect devices, low-memory and offline cases; test accessibility, text scale, translations, process death, updates and account deletion.
- Release owner verifies signing identity and signed AAB/APK, checksum, version code, app ID and 16 KB compatibility. No debug certificate for public distribution.
- Review actual Supabase deployment, RLS/permissions, age boundary, rate limits, retention, backup and restore. Never replay consolidated migrations blindly.
- Reconcile every privacy disclosure with actual implementation, provide private support channel and data deletion, check Tajikistan personal data law (No. 1537, 2018) and cross-border processing with qualified counsel. No official-government affiliation claim.
- Play Console: authorized developer account, app access instructions, content rating, target audience, Data safety, health declaration, screenshots and support. New personal accounts created after 2023-11-13 need at least 12 continuously opted-in testers for 14 days before requesting production access, subject to current Play policy.
- No public production until all release gates have evidence.

## P1 — useful everyday tools
- Intentional phone use: optional local time budget and user-set focus timer, simple settings guidance first; if later using UsageStatsManager, explicit permission, on-device aggregation, revoke/delete control and policy review. Never block emergency communications or monitor other people.
- Learning: short offline lessons in digital literacy, science, critical thinking, cyber hygiene and civic rights; source, reviewed date, version, correction channel. Optional reminders with quiet hours.
- Health: optional local water, comfortable movement and sleep journaling; no medical diagnosis, coercion, public comparisons or weight-loss targets for minors. For minors, no calorie or weight targets; default to age-appropriate educational content and voluntary activity. Clinical content reviewed by qualified professionals.
- Rights: searchable official-source guide to everyday rights, consumer issues and public services; cite law and version date, not personalized legal advice. Link to verified official channels.
- Everyday assistance: planner, budgeting, checklists and offline guides, no automatic personal-data collection.

## P2 — civic participation pilot
- Private draft of local issue (litter, lighting, damaged public infrastructure), category and optional broad area; user chooses whether to share through verified authority channels. No public accusation, face, address or identifiable image by default. No dangerous cleanup, traffic approach or confrontation. Minor submissions remain private and adult-assisted.
- Only after written partner agreements: ticket ID, status and response with moderation, duplicate handling, abuse prevention, minimal location precision, retention and corrections. Never imply an issue reached an authority without confirmation.
- Community volunteering: verified adult-supervised events where appropriate, opt-in, accessible alternatives; no competitive scoring.

## P3 — evaluation and sustainable growth
- Pilot with diverse willing testers in cities and rural areas, including low-connectivity and accessible use cases. Anonymous opt-in feedback; no invasive analytics.
- Measure usefulness through voluntary feedback, completion of chosen tasks, ease of offline use, reported time saved, accessibility, and verified partner issue resolution. Do not claim health outcomes or municipal impact without evidence.
- No public feed designed for endless scrolling. Open app, choose useful action, leave.
- Future AI: optional, limited to sourced information and planning, no diagnosis, legal determination or automated surveillance. Clearly label uncertainty and route high-stakes questions to qualified humans.

## References
- Google Play testing: https://support.google.com/googleplay/android-developer/answer/14151465
- Google Play health: https://support.google.com/googleplay/android-developer/answer/16679511
- Google Play user data: https://support.google.com/googleplay/android-developer/answer/10144311
- Tajikistan personal data law: https://mmih.adlia.tj/SEARCH/DocumentView?DocumentId=132187
