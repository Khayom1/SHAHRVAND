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


### [2026-12-02 13:35 Asia/Dushanbe] — chatgpt-shahrvand-midday-2026-12-02 — Midday security and product reliability review

- **Платформа / иҷрокунанда:** ChatGPT automation runtime; як иҷрокунандаи воқеӣ, бе subagent.
- **Масъулият:** санҷиши handoff-и субҳ, auth/session reliability, backend account-deletion feasibility, PR/CI reconciliation ва regression hardening.
- **Ҳолат:** IN_PROGRESS
- **Base:** main @ 53b074b3073dde6dff906c78683ae2586a16b6b9.
- **Мақсад / меъёрҳои қабул:** ҳифзи session ҳангоми хатои муваққатӣ; танҳо далели воқеии credential-и бекоршударо сабаби пок кардани session ҳисоб кардан; regression tests ва CI-и exact HEAD.
- **Файлҳо / модулҳои баррасишуда:** MainActivity.kt; SupabaseAuthRepository.kt; AuthTokenStorage.kt; AuthSessionFailurePolicyTest.kt; AuthTokenStorageTest.kt; AuthErrorCodeParserTest.kt; supabase/functions/shahrvand-auth/index.ts; Supabase migrations; .github/workflows/android-ui.yml; PR #1 ва #5–#14; issue #15.
- **Натиҷаи воқеӣ то ин лаҳза:** handoff-и охирини субҳ ва main HEAD 53b074b тасдиқ шуданд; Android CI run 46809494908 барои exact HEAD PASS аст. Policy-и ҳозира ҳар HTTP 401-ро session-terminal мешуморад; ин метавонад ҳангоми API-key/configuration error session-и корбарро нолозим пок кунад. Тағйир ҳанӯз иҷро нашудааст.
- **Commit:** NOT COMMITTED.
- **Санҷиш:** PASS — GitHub Actions run 46809494908; дигар regression validation баъд аз тағйир иҷро мешавад.
- **Монеаҳо / вобастагӣ:** барои account deletion schema-и пурраи production ва татбиқи migration-ҳо аз runtime дастрас нест; iOS, device-level Keystore test ва харитаи тасдиқшудаи Тоҷикистон ҳанӯз далели дастрас надоранд.
- **Супориши навбатӣ / handoff:** policy-и refresh failure-ро танг кун, тестҳои 401/400/429/503/network-ро нав кун, exact-head CI-ро санҷ ва пас аз он ба reliability/accessibility backlog гузар.
