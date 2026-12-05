# SHAHRVAND privacy — 5 December 2026

Current source uses the new independent SHAHRVAND Supabase project. The previous backend was inaccessible and no old accounts or data were migrated. This document is a technical disclosure, not legal advice. See [public policy](https://khayom1.github.io/SHAHRVAND/privacy/) and [task redesign](DAILY_TASKS_V2.md).

- Account: first name, optional last name, age, login and encrypted local session credentials. Supabase Auth handles passwords; technical login-derived emails are used internally.
- Notes and financial entries are server-stored and owner-scoped under RLS.
- Daily knowledge: question ID, selected answer, date, outcome and private XP; answers are server-graded and the first attempt is final for that day. No public ranking or proof of real-life behavior.
- Optional habits are marked locally without XP; no photo, location, or camera evidence is required. Legacy GPS/pose/sleep reward RPCs are disabled on the new project. Legacy code and tables may remain for migration compatibility; new UI does not invoke them.
- Sleep is read from Health Connect only after permission and remains on-device; no sleep reward or uploads.
- Local reset or uninstall does not delete server data. Account deletion and one-time recovery are implemented; end-to-end testing, provider backup retention, legal/store review remain release gates. Online registration is limited to 18+ until a reviewed minor-consent flow exists. Guest mode is local-only. Never publish private data in GitHub issues.

- Offline planner and shopping lists use app-private local storage (not separately encrypted or synchronized). Signing out clears that account's lists. Calendar handoff transmits event title and time to the chosen calendar app only on user action; SHAHRVAND does not read calendars, save events automatically or manage reminders. Unit-price calculations are on-device and use user-entered prices. Sleep history displays recorded session intervals, not medically verified sleep duration.
