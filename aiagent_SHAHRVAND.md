# AI Agent Coordination — SHAHRVAND

Файли ягонаи ҳамоҳангсозӣ барои ҳамаи AI-агентҳо ва иҷрокунандагони автоматӣ дар repository-и Khayom1/SHAHRVAND.

## Мақсад

Ҳар агент бояд пеш аз оғози кор ва баъди анҷоми ҳар марҳилаи назаррас ин ҳуҷҷатро хонад ва навсозӣ кунад, то дигар агентҳо фаҳманд, ки кӣ кор мекунад, дар кадом самт, бо кадом тағйирот ва чӣ натиҷа ба даст омадааст. Ин ҳуҷҷат дафтари зиндаи ҳамоҳангсозист; ҷойгузини Git history, issue ё натиҷаи воқеии санҷишҳо нест.

## Шиносномаи агент

Ҳар агент ҳангоми сабти фаъолият ин маълумотро пешниҳод кунад:

- **Номи агент / идентификатор:** номи воқеӣ ё ID-и дастрас; агар номаълум бошад, unknown нависад.
- **Платформа / иҷрокунанда:** номи маҳсулот ё runtime, танҳо агар маълум бошад.
- **Вақти фаъолият:** ISO 8601 бо минтақаи вақт; барои гузоришҳои лоиҳа Asia/Dushanbe низ нишон дода шавад.
- **Масъулият:** соҳа ё вазифаи дақиқ.
- **Ҳолат:** PLANNED, IN_PROGRESS, BLOCKED ё COMPLETED.
- **Файлҳо / модулҳо:** роҳҳои дақиқе, ки хонда ё тағйир дода мешаванд.
- **Нақша ва меъёрҳои қабул:** натиҷаи пешбинишуда ва тарзи тасдиқ.
- **Натиҷаи воқеӣ:** тағйироти анҷомшуда, commit SHA ва URL; агар ҳанӯз commit нест, ошкоро нависад.
- **Санҷиш:** фармонҳо ва натиҷаҳои воқеӣ бо PASS, FAIL ё NOT RUN.
- **Монеаҳо / вобастагӣ:** сабаби блок ва он чизе, ки аз дигарон лозим аст.
- **Супориши навбатӣ:** кори боқимонда ва нуқтаи дақиқи идома.

## Қоидаҳои ҳамоҳангсозӣ

1. Пеш аз тағйирот, main ва ҳамин файлро аз версияи охирин хонед; сабти IN_PROGRESS илова кунед.
2. Ҳангоми анҷоми ҳар марҳилаи назаррас, сабти худро нав кунед: натиҷа, файлҳо, commit SHA, санҷишҳо ва ҳолати ҷорӣ.
3. Ҳангоми қатъи фаъолият, handoff-и равшан гузоред, то агент ё таҳиягари дигар корро бе такрори нолозим идома диҳад.
4. Пеш аз таҳрири ин файл, версияи охирини main-ро гиред. Сабтҳои агентҳои дигарро нест ё аз нав нанависед; танҳо сабти худро илова/навсозӣ кунед.
5. Барои ҳар фаъолият як идентификатори пайгиришаванда истифода баред. Ҷараёнҳои мустақил сабти ҷудогона дошта бошанд.
6. Агар ду агент ба як файл ё модул даст расонанд, сабтҳои фаъолро санҷида, ихтилофро дар ҳамин ҷо қайд ва ҳамоҳанг созанд.
7. Ҳеҷ гоҳ номи агент, иҷрои кор, commit, тест, натиҷа ё ҳамкории дигар агентро насозед. Маълумоти номаълумро unknown ё NOT VERIFIED нишон диҳед.
8. Ин файл набояд secret, access token, credential, маълумоти шахсӣ ё маълумоти ҳассоси корбарро дар бар гирад.
9. Ҳамаи агентҳо бояд иҷозатҳои GitHub ва branch protection-ро риоя кунанд. Ҳеҷ муҳофизатро давр назанед ва force-push/history rewrite накунед.
10. Ҳадафи корбар — кори мустақим дар main аст, аммо танҳо вақте ки иҷозат ва муҳофизатҳои GitHub онро иҷозат медиҳанд. Агар write ба main манъ бошад, онро bypass накунед; blocker-ро сабт кунед.

## Афзалияти ҳуҷҷатҳои тахассусӣ

Ин ҳуҷҷати умумӣ ва дастури асосии лоиҳа рисолати SHAHRVAND-ро муайян мекунанд. Ҳуҷҷати махсуси як агент метавонад танҳо ҷараёни маҳдуди кори ҳамон агентро шарҳ диҳад; он набояд ҳадафи умумии маҳсулот, афзалиятҳои корбар ё қоидаҳои амнияту махфияти repository-ро иваз кунад.

## Сабтҳои фаъолият

Барои ҳар сабт қолаби зеринро истифода баред ва сабтҳои кӯҳнаро нигоҳ доред.

### [YYYY-MM-DD HH:mm Asia/Dushanbe] — [Agent ID] — [Кори кӯтоҳ]

- **Платформа / иҷрокунанда:**
- **Масъулият:**
- **Ҳолат:** IN_PROGRESS
- **Мақсад / меъёрҳои қабул:**
- **Файлҳо / модулҳо:**
- **Натиҷаи воқеӣ:**
- **Commit:** SHA ва URL ё NOT COMMITTED
- **Санҷиш:** PASS / FAIL / NOT RUN — далел
- **Монеаҳо / вобастагӣ:**
- **Супориши навбатӣ / handoff:**

---

## Журнали ибтидоӣ

### [2026-12-02] — SHAHRVAND coordination protocol initialized

- **Платформа / иҷрокунанда:** unknown
- **Масъулият:** муайян кардани протоколи умумии шиносоӣ ва ҳамоҳангсозии AI-агентҳо.
- **Ҳолат:** COMPLETED
- **Натиҷаи воқеӣ:** қолаби сабти агентҳо ва қоидаҳои ҳамоҳангсозӣ муайян карда шуданд.
- **Commit:** дар commit-и эҷоди ҳамин файл сабт мешавад.
- **Санҷиш:** NOT RUN — ҳуҷҷат аст; санҷиши код татбиқ намешавад.
- **Монеаҳо / вобастагӣ:** ном ва шумораи агентҳои дигари repository ҳоло тасдиқ нашудааст.
- **Супориши навбатӣ:** ҳар агенти минбаъда бояд худро бо маълумоти воқеӣ сабт кунад ва баъди ҳар марҳилаи кор сабтро нав кунад.


### [2026-12-02 08:36–09:00 Asia/Dushanbe] — chatgpt-shahrvand-morning-2026-12-02 — Android, privacy, CI/CD and documentation audit

- **Платформа / иҷрокунанда:** ChatGPT automation runtime; як иҷрокунандаи воқеӣ. Subagent ё параллелизми дигар истифода нашуд.
- **Масъулият:** аудити 10 самти маҳсулот; ислоҳи progress-и ҳаррӯзаи Душанбе; муҳофизати lifecycle-и GPS; тоза кардани Pages CI; ҳамоҳанг кардани privacy/architecture/release documentation.
- **Ҳолат:** COMPLETED
- **Мақсад / меъёрҳои қабул:** progress дар нисфи шаби Asia/Dushanbe ҳангоми кушода будани барнома нав шавад; GPS бе intent-и равшани корбар ва иҷозати fine location оғоз/аз нав оғоз нашавад; танҳо як Pages deployment фаъол бошад; privacy ва ҳуҷҷатҳои техникӣ бо main мувофиқат кунанд.
- **Файлҳо / модулҳо:** app/src/main/java/tj/shahrvand/app/MainActivity.kt; ProgressRules.kt; ActivityLocationService.kt; app/src/test/java/tj/shahrvand/app/ProgressRulesTest.kt; ActivityTrackingServiceRulesTest.kt; .github/workflows/static.yml (deleted); .github/workflows/jekyll-gh-pages.yml (deleted); .github/workflows/web-preview.yml; site/privacy/index.html; docs/PRIVACY_POLICY.md; docs/ARCHITECTURE.md; docs/TECHNICAL_STATUS.md; docs/V1_RELEASE.md; docs/BUILD_AND_DEPLOYMENT.md; docs/README.md; README.md; issue #15.
- **Натиҷаи воқеӣ:** daily progress ҳоло то нисфи шаби Душанбе timer дорад ва дар ON_RESUME сана аз нав санҷида мешавад; state ва SharedPreferences якҷо reset мешаванд. GPS service пеш аз foreground start intent ва ACCESS_FINE_LOCATION-ро месанҷад, SecurityException-ро идора мекунад ва START_NOT_STICKY бармегардонад. Ду Pages workflow-и рақобаткунанда ҳазф шуданд; web-preview ягона deploy аст. Privacy policy акнун sleep reward, leaderboard, GPS-derived evidence, pose metrics, data-deletion ва parental-consent gap-ҳоро ошкор мекунад. README, architecture, technical status, release ва build docs ба main-и ҷорӣ нав шуданд. Issue #15 ба ҳадафи 201+ validated useful commits дар як рӯзи маҳаллӣ ислоҳ шуд.
- **Commit-ҳои муҳими тасдиқшуда:** [9f5e853](https://github.com/Khayom1/SHAHRVAND/commit/9f5e85393a90b952ebbb47f281c6c068eb1215c9) — Dushanbe rollover + tests; [fc51f3c](https://github.com/Khayom1/SHAHRVAND/commit/fc51f3cec840c132aa51efa8be9c7dd2ca8de17f) — remove competing Pages workflows; [36e30aa](https://github.com/Khayom1/SHAHRVAND/commit/36e30aac36f18b680e98b37450b4411ddd6edc68) — GPS service lifecycle + tests; [116d805](https://github.com/Khayom1/SHAHRVAND/commit/116d80552cd33bde7c97616d1743bfc68c040d02) — privacy disclosure; [b2bb1c7](https://github.com/Khayom1/SHAHRVAND/commit/b2bb1c75455974d8fb5a5c6c004ec2b79cd9bf7b) — architecture/technical status/README; [6648d08](https://github.com/Khayom1/SHAHRVAND/commit/6648d08851dd091916785e53a697c1a8a7c303c3) — release/build documentation.
- **Санҷиш:** PASS — GitHub Actions Android run [46804764581](https://github.com/Khayom1/SHAHRVAND/actions/runs/46804764581) дар commit 116d805: manifest permission guard, unit tests, optimized ARM64 APK, universal APK ва Play AAB build/upload ҳама PASS. PASS — Pages run [46804764589](https://github.com/Khayom1/SHAHRVAND/actions/runs/46804764589): site validation, artifact upload ва deploy PASS. PASS — static documentation checks: ҳамаи local Markdown links resolve шуданд, Mermaid fence balanced ва privacy/architecture/release markers мавҷуданд. Local Gradle иҷро нашуд; CI далели build/test аст.
- **Маҳдудиятҳо / blocker:** дар main ҳанӯз self-service account/data deletion, retention policy, parental/guardian consent, Keystore-backed token encryption, handling-и refresh failure-и муваққатии network, UI/accessibility tests, iOS, Tajikistan maps ва nutrition integration вуҷуд надоранд. PR #1 ва #5–#14 ҳанӯз open/unmerged мебошанд. Иҷрокунандаи локалии Gradle/Android SDK дастрас набуд.
- **Супориши навбатӣ / handoff:** навбати нисфирӯзӣ аввал main HEAD ва CI run-ҳои навро тасдиқ кунад; баъд token refresh-ро аз transient network error ҷудо кунад, token storage-ро бо Android Keystore арзёбӣ кунад, data deletion/retention ва parental-consent-ро тарҳрезӣ намояд, UI/accessibility tests илова кунад ва PR-ҳои nutrition/health-ро танҳо баъди diff review ва CI санҷад. Map/geodata бояд аз манбаи иҷозатдодашуда тарҳрезӣ шавад.


### [2026-12-02 08:58 Asia/Dushanbe] — chatgpt-achievement-morning-2026-12-02 — Achievement-focused PR audit

- **Платформа / иҷрокунанда:** ChatGPT automation runtime; connected GitHub integration.
- **Масъулият:** санҷиши PR-ҳои SHAHRVAND аз нуқтаи назари пешбурди GitHub Achievements ва бехатарии merge.
- **Ҳолат:** COMPLETED — REVIEW ONLY; ҳеҷ тағйироти код ё базаи додаҳо анҷом дода нашуд.
- **Мақсад / меъёрҳои қабул:** муайян кардани PR-ҳое, ки метавонанд ба Pull Shark мусоидат кунанд, бе вайрон кардани health-data privacy, migration integrity ва release safety.
- **Файлҳо / модулҳо:** PR #8, #10, #11, #12, #13, #14 ва CI-и Android санҷида шуданд. Ҳуҷҷати нави `aiagent_Achievements.md` барои ҳамоҳангсозии Achievement-ҳо сохта шуд.
- **Натиҷаи воқеӣ:** PR #10 ҳоло ба feature branch равона шудааст ва CI-и охирини Android ноком буд; PR-ҳои health/nutrition/release бе exact-head CI ва санҷиши зарурии Android merge карда намешаванд. Ҳеҷ PR merge нашуд.
- **Commit:** `5162e947ffa9036eef41830fe1318c3be2e171fa` — aiagent_Achievements.md.
- **Санҷиш:** NOT RUN — танҳо аудит ва ҳуҷҷатгузорӣ; коди барнома тағйир наёфт.
- **Монеаҳо / вобастагӣ:** exact-head Android CI, санҷиши migration-и Supabase ва санҷиши дастгоҳи воқеӣ барои қисмҳои вобаста ба Health Connect/foreground service.
- **Супориши навбатӣ / handoff:** агенти навбатӣ аввал HEAD ва CI-и ҳар PR-ро нав кунад; PR-и нокомро ислоҳ кунад; merge танҳо баъди санҷиши пурра ва риояи privacy/release rules.


### [2026-12-02 09:04 Asia/Dushanbe] — [Agent ID: unknown] — Morning continuation: secure auth session hardening

- **Платформа / иҷрокунанда:** ChatGPT automation runtime; connected GitHub integration.
- **Масъулият:** security/privacy review ва татбиқи encrypted auth-session persistence, migration, refresh-error handling ва regression guards.
- **Ҳолат:** COMPLETED
- **Base:** main @ df09d5db6af90c7fbad567f96b8747e7d3f0d925
- **Натиҷаи воқеӣ:**
  - AuthTokenStorage.kt AES/GCM бо IV-и тасодуфӣ ва purpose-bound AAD истифода мебарад; калиди AES дар Android Keystore нигоҳ дошта мешавад.
  - Access/refresh token-ҳои legacy аз shahrvand_v1 танҳо баъди commit-и муваффақи ciphertext ба storage-и ҳифзшуда пок карда мешаванд. Агар encryption/migration ноком шавад, app ба plaintext fallback намегузарад.
  - MainActivity login, refresh ва sign-out-ро ба AuthTokenStorage пайваст кард; хатои нигоҳдории session дар экрани воридшавӣ нишон дода мешавад.
  - AuthErrorCodeParser ҳоло structured non-numeric code-ро аз error-и умумӣ авлотар мегирад; regression test илова шуд.
  - Android CI guard-ҳо allowBackup=false, usesCleartextTraffic=false ва набудани raw token writes дар MainActivity-ро месанҷанд.
  - Architecture, technical status, privacy policy ва privacy page бо рафтори нав мувофиқ карда шуданд.
- **Файлҳо / модулҳо:** app/src/main/java/tj/shahrvand/app/AuthTokenStorage.kt; app/src/main/java/tj/shahrvand/app/MainActivity.kt; app/src/main/java/tj/shahrvand/app/SupabaseAuthRepository.kt; app/src/test/java/tj/shahrvand/app/AuthTokenStorageTest.kt; app/src/test/java/tj/shahrvand/app/AuthErrorCodeParserTest.kt; .github/workflows/android-ui.yml; docs/ARCHITECTURE.md; docs/TECHNICAL_STATUS.md; docs/PRIVACY_POLICY.md; site/privacy/index.html.
- **Commit-ҳои асосӣ:** [e03033d](https://github.com/Khayom1/SHAHRVAND/commit/e03033dbf48647751298be5dfb4ed3a5a1d365a5); [34815d9](https://github.com/Khayom1/SHAHRVAND/commit/34815d920bf7ca72a74df46863aad75d10baa56b); [852a3af](https://github.com/Khayom1/SHAHRVAND/commit/852a3af92527681907922208bd519da0e6651c52).
- **Санҷиш:** PASS — Android CI [46807748594](https://github.com/Khayom1/SHAHRVAND/actions/runs/46807748594) барои token storage, unit tests ва APK/AAB; PASS — Android CI [46808645061](https://github.com/Khayom1/SHAHRVAND/actions/runs/46808645061) барои parser/migration regression tests, security guards, optimized ARM64 APK, universal APK ва Play AAB; PASS — Pages deployment [46808645059](https://github.com/Khayom1/SHAHRVAND/actions/runs/46808645059). Санҷиши Android Keystore дар дастгоҳи воқеӣ NOT RUN.
- **Монеаҳо / вобастагӣ:** runtime дастгоҳи воқеии Android надорад; account deletion/retention ва parental-consent ҳанӯз дар маҳсулот татбиқ нашудаанд; манбаи иҷозатдодашудаи геододаҳои Тоҷикистон муайян нашудааст.
- **Супориши навбатӣ / handoff:** дар дастгоҳи воқеӣ migration ва recovery-и Android Keystore-ро санҷ; account deletion/retention ва parental-consent-ро бо backend-и тасдиқшуда тарҳрезӣ кун; Compose UI/accessibility tests илова кун; барои харитаи Тоҷикистон манбаи геододаҳои иҷозатдодашударо муайян кун.


### [2026-12-02 13:35–14:06 Asia/Dushanbe] — chatgpt-shahrvand-midday-2026-12-02 — Midday auth reliability, UI smoke coverage and repository review

- **Платформа / иҷрокунанда:** ChatGPT automation runtime бо GitHub integration; як иҷрокунандаи воқеӣ, бе subagent ё параллелизми сохта.
- **Масъулият:** тасдиқи handoff-и субҳ; session-refresh reliability; Compose auth accessibility smoke coverage; аудит/статуси PR ва CI; ҳамоҳанг кардани technical status ва дафтари агентҳо.
- **Ҳолат:** COMPLETED — тағйироти код ва ҳуҷҷатҳо commit шуданд; CI-и exact HEAD ҳанӯз NOT VERIFIED.
- **Base:** main @ 53b074b3073dde6dff906c78683ae2586a16b6b9.
- **Final main HEAD:** 1d80bc0e4b2564067266eb0eca1509d42398e84e.
- **Мақсад / меъёрҳои қабул:** transient/ambiguous refresh error session-ро худкор пок накунад; танҳо error-и равшани terminal credential session-ро clear кунад; auth-mode tabs semantics-и дастрас дошта бошанд; Compose UI smoke test ба Android CI пайваст шавад; technical status бо коди воқеии main мувофиқ бошад.
- **Файлҳои хондашуда:** app/src/main/java/tj/shahrvand/app/MainActivity.kt; app/src/main/java/tj/shahrvand/app/SupabaseAuthRepository.kt; app/src/main/java/tj/shahrvand/app/AuthTokenStorage.kt; app/src/test/java/tj/shahrvand/app/AuthSessionFailurePolicyTest.kt; app/src/test/java/tj/shahrvand/app/AuthTokenStorageTest.kt; app/src/test/java/tj/shahrvand/app/AuthErrorCodeParserTest.kt; app/src/androidTest/java/tj/shahrvand/app/MainActivityUiTest.kt; app/build.gradle.kts; .github/workflows/android-ui.yml; supabase/functions/shahrvand-auth/index.ts; docs/TECHNICAL_STATUS.md; PR #1 ва #5–#14; issue #15.
- **Натиҷаи воқеӣ:**
  - Policy-и refresh дар SupabaseAuthRepository.kt дигар танҳо аз HTTP 401 session-ро clear намекунад. Танҳо MissingAuthSessionException ва error code-ҳои маълум (invalid_grant, refresh_token_not_found, refresh_token_already_used, invalid_refresh_token) бо HTTP 400/401 terminal ҳисоб мешаванд.
  - Regression tests ҳоло ambiguous 401, invalid_api_key, 400 invalid_request, 429, 503 ва network error-ро ҳамчун non-terminal месанҷанд.
  - MainActivityUiTest.kt илова шуд: auth tab-и интихобшуда semantics дорад ва switching ба sign-in майдонҳои registration-ро пинҳон мекунад.
  - Android workflow :app:connectedPlayDebugAndroidTest-ро дар emulator иҷро мекунад; instrumentation runner ва Compose test dependencies илова шуданд.
  - docs/TECHNICAL_STATUS.md нав шуд, то unit/instrumentation coverage, маҳдудияти smoke test ва ҳолати NOT VERIFIED-и exact HEAD-ро дуруст нишон диҳад.
  - Баррасии backend нишон дод, ки allowlist-и Edge Function ҳоло register, login, update_profile, change_password аст; action-и account deletion вуҷуд надорад. Бе schema/RLS-и пурра ва тасдиқи production data flow delete endpoint сохта нашуд.
  - Риски эҳтимолӣ барои навбати оянда: getValidAccessToken() refresh-ро бе single-flight mutex иҷро мекунад ва LaunchedEffect аз tab вобаста аст; tab switching метавонад refresh-и ҳамзамонро ба вуҷуд орад. Ин ҳанӯз reproduce нашудааст ва бояд бо concurrency regression test тасдиқ шавад.
- **Commit-ҳо:**
  - [1b1ad63](https://github.com/Khayom1/SHAHRVAND/commit/1b1ad63bb3db83beffec3a8b14e9a19946ff990a) — refresh failure policy ва regression tests.
  - [ab3f786](https://github.com/Khayom1/SHAHRVAND/commit/ab3f786636d53788aba851a1ac1fa8d55445cc4a) — Compose auth UI smoke test ва Android emulator CI step.
  - [1d80bc0](https://github.com/Khayom1/SHAHRVAND/commit/1d80bc0e4b2564067266eb0eca1509d42398e84e) — technical status бо test coverage ва CI limitation мувофиқ карда шуд.
  - [6f8b992](https://github.com/Khayom1/SHAHRVAND/commit/6f8b99207fd4724568a6ab244f09e0b1972b4800) — сабти ибтидоии IN_PROGRESS; ҳамчун саҳми муфиди KPI ҳисоб нашуд.
- **PR / branch state:** 11 PR кушода ва unmerged мебошанд: #1 ва #5–#14; #2–#4 merged. Дар вақти санҷиш #1, #5, #8, #12, #13 ва #14 mergeable=false; #6, #7, #9, #10 ва #11 mergeable=true. Ягон PR дар ин навбат merge ё тағйир дода нашуд.
- **Санҷиш:** PASS — Android CI run [46809494908](https://github.com/Khayom1/SHAHRVAND/actions/runs/46809494908) барои commit-и 53b074b; ҳамаи step-ҳои job, аз ҷумла unit tests ва APK/AAB builds, муваффақ буданд. NOT VERIFIED — exact HEAD-и ab3f786 ва 1b1ad63: combined statuses холӣ буданд; workflow-run connector танҳо PR-triggered runs-ро бармегардонад, бинобар ин push-run-и main тасдиқ карда нашуд. MainActivityUiTest ва test-ҳои нави refresh policy ҳанӯз PASS эълон карда намешаванд. Local Gradle/Android SDK ва checkout дастрас набуданд; local build/test иҷро нашуд. Санҷиши Keystore дар дастгоҳи воқеӣ ҳам NOT RUN.
- **Ҳисоби commit-и имрӯз — Asia/Dushanbe, 2026-12-02:**
  - **Raw unique SHA:** 27 (snapshot through f3a8a6d; the final ledger-update commit itself is excluded from this snapshot).
  - **Validated useful:** 20 — 18-и handoff-и субҳ + 53b074b, ки diff-и он санҷида ва Android CI-и exact commit PASS шуд + 1d80bc0, ки technical status-ро бо санҷиши ҳуҷҷатӣ дуруст кард.
  - **Rejected / unverified:** 5 — 3f55107 (comment-only), d7d1b23 (IN_PROGRESS бе натиҷаи тасдиқшуда), 5162e94 (ҳуҷҷати Achievement берун аз scope-и SHAHRVAND), 6f8b992 (танҳо сабти IN_PROGRESS) ва f3a8a6d (танҳо ledger/coordination update).
  - **Pending validation:** 2 — 1b1ad63 ва ab3f786; тағйироти воқеӣ доранд, аммо exact-head test/CI тасдиқ нашудааст.
  - **Remaining:** max(0, 201 - 20) = 181.
  - **Саҳми ҳамин навбати нисфирӯзӣ то ин snapshot:** 5 raw commit; 1 validated useful (1d80bc0); 2 excluded from KPI (6f8b992, f3a8a6d); 2 pending (1b1ad63, ab3f786). Commit-ҳои дигар contributor-ҳо ба ин навбат нисбат дода нашуданд.
  - Ҳадафи 201+ ҳанӯз иҷро нашудааст; ягон commit барои пур кардани KPI сохта нашуд.
- **Монеаҳо / вобастагӣ:** CI-и push ба main аз connector-и дастрас тасдиқ карда намешавад; runtime checkout/Gradle/Android SDK надорад; дастгоҳи Android барои Keystore recovery нест; account deletion ба schema/RLS ва cascade-и production вобаста аст; parental-consent ва манбаи иҷозатдодашудаи харитаи Тоҷикистон ҳанӯз мавҷуд нестанд.
- **Супориши навбатӣ / handoff:** (1) run-и Android UI CI-ро барои HEAD-и охирин аз GitHub тасдиқ кун; (2) refresh-и concurrent-ро бо Mutex/single-flight ва regression test ҳал кун; (3) Keystore migration/recovery-ро дар emulator/device бисанҷ; (4) schema, RLS ва cascade-и deployed-ро пеш аз account deletion тасдиқ кун; (5) parental-consent ва retention-ро бо legal/privacy review тарҳрезӣ кун; (6) PR #6/#10/#14 ва дигар PR-ҳои health/nutrition-ро diff-by-diff ва dependency-aware баррасӣ кун, вале stacked/release PR-ро бе CI ба main ворид накун; (7) манбаи иҷозатдодашудаи geodata-и Тоҷикистонро муайян кун.



### [2026-12-02 20:40–20:58 Asia/Dushanbe] — chatgpt-shahrvand-evening-2026-12-02 — Auth refresh reliability and Android CI recovery

- **Платформа / иҷрокунанда:** ChatGPT automation runtime бо GitHub integration; як иҷрокунандаи воқеӣ, бе subagent-и тасдиқшуда.
- **Масъулият:** идомаи аудити SHAHRVAND; барқарорсозии Android CI; concurrency, cancellation ва regression coverage барои Supabase auth refresh.
- **Ҳолат:** COMPLETED — тағйирот ба main commit шуданд. Unit-test/build PASS аст; Compose UI emulator smoke test дар вақти handoff ҳанӯз IN_PROGRESS буд ва бояд аз GitHub тасдиқ шавад.
- **Base:** main @ 3adddff6446354ee619d1fc513a826eb9ebd9f56.
- **HEAD дар анҷом:** main @ 5715cd4a5585ca1b313eef59d672c9de0d170b7f.
- **GitHub permissions:** main protected=false; ruleset-и фаъол ошкор нашуд. Тағйирот мустақиман ба main ворид шуданд; ҳеҷ муҳофизат ё иҷозат bypass нашуд.
- **GitHub state:** PR #1 ва #5–#14 кушода (11 адад); #2–#4 merged. Ягон PR дар ин run merge ё тағйир дода нашуд. Branch-и нав сохта нашуд.

#### Натиҷаи муҳандисӣ

1. **CI root cause:** run 46912657945 нишон дод, ки emulator бо software TCG boot шуд, аммо Compose UI test дар `:app:processPlayDebugAndroidTestManifest` қатъ гардид: `androidx.compose.ui:ui-test-junit4:` version надошт. Сабаб набудани Compose BOM дар configuration-и `androidTest` буд, на нокомии emulator.
2. **Dependency fix:** ба `app/build.gradle.kts` Compose BOM барои `androidTestImplementation` илова шуд — [90eee4e](https://github.com/Khayom1/SHAHRVAND/commit/90eee4ed51d8f57c18e0a55482df60b0f612337f).
3. **Single-flight refresh:** mutex-only serialization ҳангоми хатои refresh метавонист ҳар waiter-ро бо ҳамон refresh token дубора ба сервер фиристад. Coordinator ба `CompletableDeferred` гузаронда шуд, то ҳамаи caller-ҳои ҳамзамон натиҷа ё хатои як кӯшишро муштарак гиранд; caller-и мустақили баъдӣ метавонад retry кунад — [ffb5fda](https://github.com/Khayom1/SHAHRVAND/commit/ffb5fda3d313f3075790488d6eefa334c1568172).
4. **Cancellation cleanup:** cleanup-и `inFlight` дар `NonCancellable` иҷро мешавад, то cancellation coordinator-ро бо deferred-и кӯҳна қулф накунад; regression test илова шуд — [2485f06](https://github.com/Khayom1/SHAHRVAND/commit/2485f06ba30e43da9c89f5f75fcda244a80049b9).
5. **Test correction:** санҷиши хатои муштарак ба навъи exception ва message такя мекунад, на object identity, зеро coroutine stack-trace recovery метавонад wrapper/copy диҳад — [5715cd4](https://github.com/Khayom1/SHAHRVAND/commit/5715cd4a5585ca1b313eef59d672c9de0d170b7f).

- **Файлҳои тағйирёфта:** `app/build.gradle.kts`; `app/src/main/java/tj/shahrvand/app/MainActivity.kt`; `app/src/main/java/tj/shahrvand/app/AuthSessionRefreshCoordinator.kt`; `app/src/test/java/tj/shahrvand/app/AuthSessionRefreshCoordinatorTest.kt`.
- **Санҷишҳои илова/навшуда:** concurrent success shares one refresh and one persistence; concurrent failure is shared instead of retried per waiter; cancellation clears the coordinator for a later retry; valid session skips refresh.

#### CI-и тасдиқшуда

- **PASS, қисман:** [46912657945](https://github.com/Khayom1/SHAHRVAND/actions/runs/46912657945) — unit-test/build қисми step 6 гузашт; тамоми workflow баъдтар дар Compose UI test аз сабаби versionless `ui-test-junit4` FAIL шуд.
- **CANCELLED:** [46917783119](https://github.com/Khayom1/SHAHRVAND/actions/runs/46917783119) — баъди push-и навбатӣ қатъ шуд.
- **FAIL, ислоҳ шуд:** [46918258884](https://github.com/Khayom1/SHAHRVAND/actions/runs/46918258884) — 37 test иҷро шуд, 1 assertion-и identity нодуруст буд; ислоҳ дар 5715cd4.
- **CANCELLED:** [46918855321](https://github.com/Khayom1/SHAHRVAND/actions/runs/46918855321) — баъди test assertion fix қатъ шуд.
- **IN_PROGRESS дар вақти handoff:** [46918936251](https://github.com/Khayom1/SHAHRVAND/actions/runs/46918936251), exact HEAD = 5715cd4. Permission guard PASS; unit tests ва `:app:assembleDirectOptimized`, `:app:assembleUniversalOptimized`, `:app:bundlePlayRelease` PASS. Compose auth UI emulator smoke test ҳанӯз иҷро мешуд; APK/AAB size ва artifact upload ҳанӯз pending буданд. То анҷоми step 7 тамоми workflow-ро PASS нагӯед.
- **NOT RUN:** Android Keystore recovery дар дастгоҳи воқеӣ; screen-reader/contrast/font-scaling аудит дар дастгоҳи воқеӣ.

#### Commit accounting — 2026-12-02, Asia/Dushanbe

- **Raw unique main SHAs:** 34.
- **Validated useful:** 23 — ҳисоби қаблии 20 пас аз санҷиши exact run-и 1b1ad63 ва unit/build validation-и 3adddff ба 21 расид; аз он ду commit-и берун аз scope (`756c628`, `df09d5d`) хориҷ карда шуданд ва се commit-и нави unit/build-tested (`ffb5fda`, `2485f06`, `5715cd4`) validated шуданд; ҳисоб дар натиҷа 23 аст.
- **Rejected / excluded:** 9 — `3f55107` comment-only; `d7d1b23` ва `6f8b992` сабтҳои нопурраи IN_PROGRESS; `5162e94` ва `df09d5d` кори GitHub Achievements берун аз scope; `f3a8a6d`, `11ba4bf`, `5725a81` handoff/ledger-only; `756c628` coordination-и contribution-graph берун аз scope.
- **Pending / unverified:** 2 — `ab3f786` UI smoke test ва `90eee4e` Compose test dependency fix то анҷоми step 7.
- **Remaining:** `max(0, 201 - 23) = 178`.
- Raw count-и repo ҳамаи contributor-ҳоро дар бар мегирад; онро ба саҳми ҳамин run нисбат надиҳед. Ин run 4 commit ба main гузошт: 3-то unit/build validation гирифтанд, 1-то то UI test pending монд. Ҳадафи 201+ иҷро нашуд; commit-и сохта ё сунъӣ истифода нашуд.

#### Маҳдудият ва handoff

- **Security/privacy blockers:** account deletion/retention ва cascade-и production schema/RLS ҳанӯз тасдиқ нашудаанд; parental/guardian consent барои синни 7–17 ба privacy/legal review ниёз дорад; манбаи иҷозатдодашудаи geodata-и Тоҷикистон дар repo нест.
- **Product gaps:** iOS source дар repo нест; харитаи Тоҷикистон дар main нест; nutrition PR-ҳо ба main ворид нашудаанд; MainActivity ҳанӯз калон аст; accessibility coverage ҳоло танҳо smoke test-и auth аст.
- **Навбати оянда:** (1) run 46918936251-ро аз GitHub то анҷом тасдиқ кун; (2) агар step 7 PASS шавад, `90eee4e` ва `ab3f786`-ро ба validated илова карда, ҳисобро нав кун; агар FAIL шавад, logs-ро хонда сабаби дақиқро ислоҳ кун; (3) APK/AAB artifacts ва size-ро санҷ; (4) Keystore recovery/device test; (5) synchronous token persistence-ро аз main thread берун барор; (6) account deletion/retention танҳо баъди schema/RLS proof; (7) guardian consent/legal review; (8) geodata licensing ва PR #6/#8/#10/#14-ро dependency-aware аудит кун; (9) барои docs-only commits CI trigger-ро бо paths-filter беҳтар кун, вале required checks-ро ҳеҷ гоҳ bypass накун.

### [2026-12-06 01:19 Asia/Dushanbe] — Codex — SHAHRVAND 1.0.2

- **Ҳолат:** Тағйироти Android, веб ва сервер барои санҷиши нашр дар main ҷамъ оварда шуданд.
- **Натиҷа:** Нақшаи рӯз ва ҳафта, роҳнамои офлайн бо се забон, ҳисоби дақиқи TJS, сиёсати маҳаллии Health Connect ва нест кардани ҳисоб аз веб. Камера, GPS ва санҷиши ҳаракати кӯҳна аз Android хориҷ шуданд.
- **Supabase:** Версияи 6-и `shahrvand-auth` ва индекси `20261205200319` дар лоиҳаи таъйиншуда фаъоланд.
- **Санҷиш:** Сабти ном, ҷудоии ду ҳисоб, маблағи дақиқ, навсозӣ ва бекор кардани сессия, парол, барқарорсозӣ ва ҳазфи ҳисоб бо ҳисобҳои синтетикӣ санҷида шуданд. Версияи истеҳсолӣ нашр нашуд.
- **Истинод:** Тағйироти Android ва веб дар commit-и ҳамин сабт ва натиҷаҳои GitHub Actions-и он пайгирӣ мешаванд.


### [2026-12-08 11:57 Asia/Dushanbe] — chatgpt-task-01-release-audit

- **Платформа / иҷрокунанда:** ChatGPT GPT-6.2, GitHub/Supabase connectors.
- **Масъулият:** current main, PR #16, CI, database metadata and release documentation.
- **Ҳолат:** BLOCKED — partial audit completed; production release not approved.
- **Base:** `6394613ae7f82c917587f4cb23d637a72a048053`.
- **Branch:** `audit/release-readiness-20261208`.
- **Файлҳо / модулҳо:** `docs/V1_RELEASE.md`, `aiagent_SHAHRVAND.md`; inspected Android Gradle, manifest, Compose test, CI, backend smoke script, website source and live database metadata.
- **Натиҷаи воқеӣ:** obsolete release scope replaced with 1.0.3 evidence and release gates. 15/15 public/private tables have RLS; selected grants for leaderboard and legacy activity/sleep reward RPCs deny app roles; password leak protection disabled. Nine deployed migrations recorded. No production changes or personal-data reads.
- **Commit:** [d8eba41](https://github.com/Khayom1/SHAHRVAND/commit/d8eba410f2d3a6b5737b65d8c6c8c9c24346a780) (release documentation); branch coordination entry cc477bc3e2573c8c9940959b643f1dba1d6631d2.
- **Санҷиш:** previous main run 47608239541 PASS, run 48003332606 CANCELLED; PR #16 head e684613cd3b521adc23bf1d5207afed9303d6ef2 push 48003631881 PASS but PR 48003646078 FAIL: packagedFoodCatalogueSupportsTajikSearchAndGramLogging, IllegalArgumentException: performMeasureAndLayout called during measure layout. Packaging SKIPPED. Local Gradle/device/live website NOT RUN or NOT VERIFIED.
- **Монеаҳо / вобастагӣ:** local checkout DNS unavailable; no Gradle or Android device. CI backend smoke uses app-configured backend and writes synthetic accounts; avoid triggering additional write-based runs until isolated environment is configured. No merge, PR creation, migration or deployment performed.
- **Супориши навбатӣ:** reproduce Compose crash on isolated emulator without weakening tests; isolate backend write tests; verify RLS policies, retention, age/privacy, health feature behavior, signing, candidate artifacts and live Pages. Review all older PRs individually; do not duplicate #16 documentation updates.
