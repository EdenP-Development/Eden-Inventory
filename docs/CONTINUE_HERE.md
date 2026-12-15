## INV-04I-D2D-A — Explicit product selection contract
Consolidated #48 passed run 49631782321 and merged at 03786285855f77ca704525f32b944f4e220b178b. #44/#47 closed as superseded, #46 already merged; original branches retained. Combined main push run 49635384081 in progress. Issue #49 defines integration requirements. New pure form-local ProductSelection contract uses stable IDs, prefills blank name only or explicit replacement, unlinks without changing name; no stock, quantity or persistence operations. JVM regression tests added. Next durable plan material product ID first (additive schema, versioned backup, actual upgrade reopening, detach tests), then picker UI and other record families. CI pending; no new APK or integration claim. Build 100005 remains installed baseline.

## INV-04I-D2C — Product management interface
Stacked on #47 exact head 248d6617. Personal library categories include Products; native list/empty state, add/edit with optional supplier spinner mapped to stable IDs, URL/SKU/specifications, explicit browser intent, confirmed removal. Same-name rows distinguish supplier/SKU/specifications and record ID. Product names required; no auto stock association or network requests. Existing item and supplier paths retained. CI and physical UI testing pending; no new schema changes or signed APK. Next D2D explicit product selection in inventory/shopping/plan forms, with durable relationships and recovery reviewed before claiming integration. #45/#46 CI running and #47 queued at inspection; merge in dependency order and reverify exact heads. Build 100005 unchanged. UI-specific tests and polish (row layout, search, accessibility) remain outstanding.

## INV-04I-D2B — Product storage and recovery
Stacked on reconciled #46 head dffed112. Schema v7 additive products table, stable IDs, optional supplier FK ON DELETE SET NULL, validated CRUD, backup v5 with strict prevalidation and transactional replacement, restore v1–v4 compatibility, preview counts and destructive replacement warnings. SQL rehearsal covers v1–v6, verifies actual helper dispatch, and tests detachment; Android instrumentation reconstructs v5 and v6 and reopens actual SQLiteOpenHelper, checks supplier preservation, same-name products, invalid FK, restoration and legacy clearing. CI pending; no product UI yet. #45/#46 primary checks passed; emulator jobs in progress at inspection. Hub ESIP and relevant lessons reviewed at bb883560; reusable migration lesson LL-043 committed 53428491dbdc2dfb78596c6073982d89e6b24940; comprehensive hub revision comparison remains outstanding. Next product management UI only after integration gates. Build 100005 unchanged; no signing request. Original conflicted branches preserved.

## INV-04I-D2A — Clean product integration
Original #44 head f599d476 passed CI 49622532474 but conflicts with corrected supplier ancestry. Exact ProductReference.kt and ProductReferenceTest.kt transferred onto #45 head af434840; original branches preserved. Fresh combined CI required. Product persistence remains next after integration; no signed APK or schema change here.

## INV-04I-D1C — Clean integration branch
Original #43 history conflict remains despite identical corrected migration files. This branch starts at verified supplier-storage merge cf96c219 and carries the exact supplier UI and reconciled handoff from 3ea10ebb. Original branches preserved; no force push. Fresh CI required; supersede #43 only after replacement is recorded. Product contract #44 must follow corrected integration base.

## INV-04I-D1C — Corrected parent reconciliation
PR #42 passed both jobs in 49623134198 and merged at cf96c219d6c8bd0fcc9747ffda4abdb4ac574a6c. PR #43 retargeted to main, copied exact verified migration correction, helper assertion and upgrade test, reconciled handoff preserving both records. Fresh CI required on combined UI head; previous UI success predates corrected migration. #44 must be reconciled after #43. No signed APK requested.

## INV-04I-D1C — Supplier management interface
Stacked on #42 exact head 8e44c3c. Personal library now opens Item names / Suppliers category chooser, existing item-name search retained, back returns to categories. Supplier list and empty state, explicit add/edit with permanent labels and optional website, normalized duplicate feedback, confirmed removal, explicit validated HTTP(S) browser intent with graceful failure. No implicit requests or inventory links. #42 primary verify passed, emulator queued (49620491721); new UI CI and physical interaction checks pending. Supplier search and richer metadata may follow actual use; next D2 product-reference contract. No schema changes beyond parent or new APK. Keep Build 100005 as baseline, physical recovery still open.

## INV-04I-D1B — Upgrade regression correction
During D2B source inspection, found #42 schema v6 onUpgrade omitted createSupplierTable(db) even though onCreate called it and SQL rehearsal manually invoked extracted supplier SQL. Corrected actual upgrade path (1cf7144), added real SQLiteOpenHelper reopen from reconstructed v5 database preserving stock and saved names (bba0fb7), and added helper invocation assertion to SQL rehearsal (b06d6b9). New CI required; no prior green job establishes this fix. Descendant PRs #43/#44 still based on pre-fix source and must incorporate corrected parent before integration and fresh CI. D2B branch created from original #44 head but no product storage edits made; do not build on stale head until parent chain reconciled. Build 100005 unaffected, no new APK. Record reusable migration lesson in hub after verified correction.

## INV-04I-D1B — Supplier storage and recovery
PR #41 supplier contract passed full CI 49377954402 and merged at 954d07427570a07bf6fffa2b8403365ed3d965f4. New branch adds schema v6 supplier table with stable IDs, normalized unique names, optional validated URL, local CRUD; backup v4 with strict supplier validation and atomic replacement, v1–v3 compatibility, supplier count and legacy clearing warnings. Migration rehearsal extended v1–v5 and supplier instrumentation covers CRUD, duplicate rejection, stable IDs, invalid URL rollback and v3 replacement preserving reusable names. CI pending, including older fixtures and actual migration execution; no supplier management screen yet. Same-name suppliers are intentionally one entry at this stage, not separate locations. Next D1C management UI then D2 product references; no APK/signing changes. Build 100005 physical recovery remains open.

## INV-04I-D1A — Supplier reference contract
Branch feat/inv-04i-d1-supplier-contract from owner visual review main 150da6f. Introduces SupplierReference.validated and ReferenceUrl.optional using existing LibraryName normalization; optional HTTP(S) URL, host required, no userinfo, valid port, no embedded whitespace/control, 2048-character cap; no automatic network access. JVM tests for in-person suppliers, preserved URL path/query/fragment, unsupported schemes and malformed links. CI pending. Next D1B additive supplier storage with stable IDs, duplicate policy, v6 migration and versioned backup/atomic recovery in same acceptance gate; D1C management UI; D2 optional material/product references with explicit links and no implicit stock merges. No schema/UI changes or new signed APK in D1A. Prior signing-request foundation run 49337391687 passed both jobs; Build 100005 remains internal baseline, full physical upgrade/restore open. Avoid new signing request until meaningful integrated milestone.

## INV-04I-F — Owner device visual review, 2026-12-14
Six owner screenshots following Build 100005 delivery show app launch, Inventory/Shopping/Plans tabs with single-line labels, shared Menu with Personal library and Data & backup, shopping entry with unchecked Remember this name and native autocomplete suggesting Chicken Tender for `ch`, and library showing Chicken Tender (1 of 1). Scoped visual evidence: saved-name retrieval and suggestion display observed, not proof of suggestion selection, checkbox save, filtered search, deletion, restart persistence, compatible installation-over, SAF restore or actual record preservation. Build number not visible. UI backlog: adaptive library dialog height, dropdown temporarily obscures quantity, consistent Manage/Switch terminology, compact shopping actions, later Eden Practical styling. No release blocker established by screenshots; proceed to supplier/reference development. Existing signing recovery and physical issues #5/#7 remain open.

## INV-04I-F — Stable-signed Build 100005 produced
Signing request commit eca81968785cabb5aeb04e73efe7cb936889e0e2; prior combined main e8a64c095cc906b61374dbcc5ffde6e747abadd1 foundation run 49332740714 passed both jobs. Signing run 49337391612 successful, job 151822840984; artifact 16781423381 (892580 bytes ZIP, expires 2026-12-28 16:39 UTC). CI receipt reports version 100005, APK SHA256 642376112fc679cded634bd19c47c0116f9ecce8bcbc9e36603a819879fd7ab7, signer SHA256 7ee0cdd5f36d25f88dfa8762bb714f817de27d80da44bd4bde540b8919c066e3, matching existing pin. Artifact ZIP SHA256 e016706fbc8365bb0c59b398ea0e9b2de37599b320e4ad782097752fdc65240c. CI receipt/log verification only; no independent downloaded-byte check or physical upgrade claim. Download https://github.com/EdenP-Development/Eden-Inventory/actions/runs/49337391612/artifacts/16781423381 . Signing-request foundation run 49337391687 still running at inspection. Follow docs/LIBRARY_PLAYTEST.md; preserve prior data and never uninstall to bypass signer mismatch. Issues #5/#7 and private key recovery remain open. Next staged supplier/reference development; no public release authorization.

## INV-04I — Core library integration accepted at PR level
PR #39 search (49209559950) and #40 playtest documentation (49210304323) both completed successfully and merged; integrated main 43c4e5214ad11943267191ef20f98bda72442c46. Prior #37/#38 already merged after full CI. Core library source now complete for intermediate playtest. See docs/LIBRARY_PLAYTEST.md. Fresh combined-main verification required before requesting stable signing via .github/internal-apk-request.txt; expected next version 100005 subject to signing run number. No new signing request or APK yet. Physical interaction, SAF recovery and compatible upgrade remain open. Supplier/product-reference work follows intermediate candidate.

## INV-04I-C2B — Library search
Stacked on #38 exact head 3bc9b916. Native searchable list with literal case-insensitive substring filter, count and empty states, confirmation of the actual filtered name, query retained after removal. JVM search tests added. Existing autocomplete remains prefix-based. No schema changes. Parents #37/#38 CI running at inspection. Exact-head CI and physical keyboard/large-font review pending; next integrate parents in order, verify actual remember/search interactions and request intermediate signed candidate before supplier expansion.

## INV-04I-C2A — Remember names during normal entry
Stacked on #37 exact head ea732645. Added unchecked Remember this name option to inventory item create/edit, shopping entry create/edit and plan material create/edit. Optional save occurs only after successful primary record write; duplicate names are harmless, optional failure reported separately to avoid retrying committed record. No schema changes, automatic stock linking or quantity changes. Parent verify job passed, emulator running (49208081619). New exact-head CI and physical checkbox/dialog acceptance pending; next C2B library search and interaction regression, then integrated signed candidate before suppliers. No new APK.

## INV-04I-C1 — Native dialog verification correction
Run 48234940737 verify passed; emulator failed again finding visible Data & backup through accessibility windows. Replaced unreliable window lookup with retained current native AlertDialog reference, cleared on dismissal by identity; test opens real header Menu, selects backup via actual list adapter/item-click callback, verifies second dialog showing and exact Export/Restore actions. Production menu presentation refactored without intended user-facing behavior change. Direct dialog test is not proof of physical touch/accessibility behavior. Await fresh CI before merge. Main remains 52743dcb; next C2 search and remember-as-you-go. No signed APK requested.

## INV-04I-C1 — Dialog verification retry
PRs #34, #35 and #36 merged after their exact-head CI passed; main 52743dcb. PR #37 retargeted to main. Original backup header selector failed after intentional Menu move; revised active-window-only check also failed (48229781200, Missing dialog action: Data & backup). Updated test polls visible app-owned accessibility nodes across interactive windows for up to 15 seconds, restores automation flags, retains actual click and export/restore assertions. Hypothesis is window visibility/timing, not yet confirmed. No production change or weakened gate. Await exact-head CI; next C2 remember/search, no new signed APK.

## INV-04I-C1 — Personal library management
Stacked on #36. Compact shared Menu opens Personal library or existing Data & backup. Library lists explicitly saved names, supports validated addition with duplicate feedback and confirmed removal without changing inventory/shopping/plan records. Existing autocomplete consumes saved names when forms reopen. Management search and in-form remember action remain follow-up (C2); no suppliers/favorites yet. CI and physical dialog/keyboard checks pending; review existing UI selectors for moved backup action. Parents #34–36 still undergoing CI. No new APK.

## INV-04I-B — Shared smart entry
Stacked on #35. Native AutoCompleteTextView used for stock item create/edit, shopping create/edit and plan material create/edit. Single adapter filter per dialog, local snapshot, literal bounded LibraryName matching, free text remains valid. Choosing a name changes text only, not quantities, stock IDs or links. Explicit user-facing library save/remove screen is next (C); until then suggestions require seeded library data. CI and actual keyboard/dropdown interaction pending. Parent #34/#35 verify jobs passed; emulator checks still running at inspection. No signed candidate or release.

## INV-04I-A2/A3 — Local storage and recovery
Stacked on PR #34. Additive v5 library_names table and explicit PersonalLibrary save/remove/list/suggest; export v3 includes names, restore v1–v3 validates normalized uniqueness before atomic replacement, warns older backups clear library. Migration rehearsal extended v1–v4; instrumentation added for round trip, duplicates and legacy replacement. CI pending; inspect older fixtures for version assumptions and verify before merge. No autocomplete UI or signed build yet. Build 100004 additional emulator retry passed both jobs (47868960720); physical full acceptance remains open.

## INV-04I-A1 — Library name contract
First implementation slice: LibraryName NFC display normalization, locale-independent lowercase key, deterministic literal prefix suggestions, duplicate filtering and bounded results. JVM regression fixtures added. No persistence/UI/schema changes yet. Next A2: additive schema v5 library table, explicit save/remove, migration rehearsal v1–v4, export v3 with validated library entries and atomic restore accepting v1/v2 (explicit legacy replacement warning), recovery and upgrade tests. Do not ship persisted library before backup support. Suggestions are labels only; never infer stock links or merge quantities. CI pending.

## Build 100004 — owner physical visual checkpoint
Owner screenshots show single-line equal-height Inventory/Shopping/Plans tabs, compact header, accessible backup menu, permanent inventory/shopping field labels, Manage inventory entry and secondary plan rename/delete menu. Scoped visual evidence only: no proof of populated-plan summary, successful rename/delete, stock preservation across upgrade, SAF round-trip or full physical acceptance. Follow-up polish: consistent Manage/Switch language, grouped shopping entry, nonduplicative hints and future settings/library placement. Proceed with INV-04I personal library foundation; defer cosmetic overhaul. Emulator retry status at inspection: Android emulator database checks: in_progress/null; verify: completed/success.

## INV-UI-04 — Build 100004 provisional receipt
Integrated UI main ab0e912c passed both jobs in 47698393679. Signing request 45c48e934d7f04e2632822c64dab01987e977100; signed run 47868960745 passed, artifact 16079819451 (expires 2026-12-21), version 100004, APK SHA256 33975844140a4dfe35b15694be558b1eb00cccae5205850f4c450560cb712f09, signer SHA256 7ee0cdd5f36d25f88dfa8762bb714f817de27d80da44bd4bde540b8919c066e3. Receipt verified from CI logs, not independent downloaded bytes. Request-only commit foundation run 47868960720 verify passed; emulator aborted with INSTRUMENTATION_ABORTED: System has crashed after partial execution. Failed job retry requested; no test bypass. Physical UI, upgrade and SAF restore acceptance outstanding. Next INV-04I staged local library; preserve optional entry and explicit stock links.

## INV-UI-03 — Compact Plans layout
PR #32 accepted and merged (661622e2), both CI jobs green. Plans now groups creation choices in Add material, puts rename/delete behind Options, shows readiness/shortage/unknown counts and on-demand availability details, compacts requirement controls. Existing explicit stock links, scaling, shortage transfers and confirmation retained. Added UI regression assertions. CI and physical visual checks pending; after acceptance request consolidated stable signed UI build from main. No schema or signing changes. Next reusable personal library after UI playtest candidate.

## INV-UI-02 — Inventory management
PR #31 persistent field labels merged after both CI jobs passed (da647c9f). Inventory selector now indicates current selection, offers creation and management options, rename preserves IDs and references, deletion limited to empty non-final inventories with explicit confirmation and atomic DB predicate. Added instrumented regression for stock, linked shopping and plan preservation. No schema or signing changes. Pending CI and physical acceptance; next Plans visual hierarchy and consolidated signed UI playtest. Existing build 100003 unchanged.

## INV-UI-01B — Persistent field labels
PR #30 merged after green CI (ef5b895c). Inventory create/edit, shopping create/edit and plan material create/edit now use persistent labels associated with generated input IDs and scrollable form containers. Existing validation, quantities, links and storage behavior unchanged. CI and physical keyboard/large-text checks pending. Next: inventory management and Plans visual hierarchy. No new signed build yet.

## INV-UI-01A — Navigation and header correction
Applied hub LL-015 narrow-layout guidance: mixed-case equal-height 52dp tabs, smaller padding and bounded text autosizing, retained semantic descriptions, 48dp minimum action height, compact header backup action. Added narrow 90dp per-tab measurement test for line count, ellipsis and width; exact-head CI and physical visual review pending. No schema or signing change. Remaining: persistent input labels, plan visual hierarchy, safer inventory management and larger-font header review. Build 100003 is prior signed candidate, not this correction.

## Build 100003 — owner screenshot feedback / INV-UI-01
Stable signed run 47670147724 and foundation run 47670147748 passed. Artifact 15996332942, version 100003, signer matches prior pinned identity. Owner screenshots show app launches, three tabs, inventory chooser with newly named inventory, shopping add dialog, and saved plan with unlinked wood correctly shown as unknown. Not proof of upgrade preservation, restore or full physical acceptance; #5/#7 remain open. Visible defects: INVENTORY wraps final Y, unequal nav heights, bulky persistent backup button, filled input labels disappear, repetitive availability/material presentation, prominent destructive controls. Prioritize responsive navigation and compact visual hierarchy before advanced feature expansion; inventory rename/delete and persistent labels are follow-up candidates. Preserve native Android/local storage and existing behavior; no new framework or signing changes.

## Shared troubleshooting and lessons learned — portfolio operating practice

Before investigating a material issue, search the [Eden shared lessons learned library](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/LESSONS_LEARNED.md). This project owns recording reusable issues, meaningful failed attempts, verified fixes, workarounds and prevention lessons in the hub as they occur or at normal milestones. Link exact source/test evidence and distinguish confirmed causes from hypotheses. Keep detailed logs here; sanitize public hub entries and keep private data/locators out of public Git. If hub access is unavailable, record the pending lesson in this handoff and synchronize when authorized access returns. No duplicate reports, trivial-bug logging, or extra release gate.

## INV-04E — Shopping transfer
Transactional transfer of confirmed linked-stock shortages, selected destination and explicit confirmation. Existing unchecked linked entries offset demand; checked/unlinked entries do not. Repeat transfers avoid adding the same pending demand; this is a per-list target, not allocation or reservation across projects. Unknown requirements excluded. No stock mutation. Instrumented regression added; pending parent PRs and CI. No signed candidate yet.

## INV-04D — Live availability
Saved-plan adapter and Android availability summary implemented: explicit stock IDs, grouped shared stock, unknown distinct from zero, adjustable output count, overflow feedback, no stock writes. Output count is temporary UI state (preserved on recreation, reset when opening plan). Added JVM regression tests. Pending exact-head CI and parent PR #27 acceptance; shopping transfer not implemented. PR #26 merged after green CI.

## INV-04C — Plans interface
Plans tab, named plan list/detail, create/rename/delete, free-text and explicit inventory-linked material entry, edit/remove, and saved-instance selection implemented. Added emulator navigation/recreation test using disposable seeded records. No availability or shopping transfer yet. Stacked PR targets INV-04B branch until parent is accepted; do not merge into main before parent and exact-head CI pass. Physical acceptance and key recovery remain open.

## INV-04B — Saved plans foundation
Schema v4 adds plans and material requirements, optional item FK SET NULL, cascade plan deletion. Named empty plans allowed; local CRUD only. Export v2 and restore v1/v2 include validated plan data and preview counts; legacy restore replaces plans with empty set by design. Added instrumented roundtrip, deleted-link, restart and legacy/invalid reference tests. No plan UI yet. CI pending; verify migration/backup regression before merge. Physical #5/#7 remain open.

## INV-04A — Plan quantity assessment (2026-12-05)
Extend existing portable PlanAvailability with optional positive requested output count (default 1). Aggregate duplicate requirements, check scaled integer bounds even when stock unknown, compute shortages/status for requested outputs while possibleBuilds remains total complete single outputs. Unknown stays unknown; no stock mutation, conversion, database, UI or save format changes. Six new JVM tests. CI pending; next INV-04B saved plan model and migrations after green review. Physical Beta 1 issues #5/#7 and key recovery remain open. No release authorization.

## INV-B1-03 — Consecutive signing acceptance (2026-12-05)
Both explicit main build requests succeeded: run 47584240692 / artifact 15959802476 / code 100001 / source f1d381b6a18e3db607cfcee0160aa818af3400c2; run 47584533945 / artifact 15959123349 / code 100002 / source 71d5f5f76479d6fed31c03136c06edb75551a269. Both original ZIP archives downloaded and independently SHA-256 checked against provider digests; APK bytes checked against embedded receipts. Same package com.edenpractical.inventory and certificate 7ee0cdd5f36d25f88dfa8762bb714f817de27d80da44bd4bde540b8919c066e3. APK SHA-256 respectively 6f734a6634c802d9965d1d7c3f023dc73521f591112c13f482a18e9792b8e001 and e159cc0cc95e83c62a0bdbc8922c5ed7e39e3780b6dbac7b62360bdb42b4ce3a. Workflow signatures passed. Archives available in conversation; durable owner retention still pending. Next: independent encrypted key recovery and physical export/restore and upgrade acceptance (#5/#7). Existing handset signer unknown: preserve installation/data, no uninstall or clear. Public Beta 1 remains unapproved. No Codex required. Build requests use .github/internal-apk-request.txt only.

## INV-B1-03 — Explicit build requests (2026-12-05)
Owner approved removing manual build clicks. A reviewed change to `.github/internal-apk-request.txt` on main requests one internal APK; ordinary commits and PRs do not trigger signing. Manual dispatch remains supported. Main-only signing, two secrets, pinned certificate, version numbering, tests and receipt remain unchanged. The first request is included in this PR; a second distinct request follows successful verification. No public release or physical acceptance implied. Independent encrypted recovery remains pending.

## INV-B1-02 — Two-secret signing alignment (2026-12-05)
- Owner confirms both Inventory-specific organization secrets created: EDEN_INVENTORY_INTERNAL_KEYSTORE_BASE64 and EDEN_INVENTORY_INTERNAL_KEYSTORE_PASSWORD. Scope intended Eden-Inventory only; actual GitHub access not independently inspected.
- Original generated PKCS12 keystore and supplied Base64 bytes matched; password opened the keystore and alias eden-inventory-internal was verified. Public certificate SHA-256: 7ee0cdd5f36d25f88dfa8762bb714f817de27d80da44bd4bde540b8919c066e3. Credential delivery through conversation attachments is an internal-only custody limitation; independent encrypted owner recovery not yet verified.
- Workflow now references the two secrets, fixed alias, same store/key password and pinned public certificate. Gradle environment contract unchanged. Main-only manual signing preserved. This supersedes earlier five-secret instructions; no runtime feature changes.
- Next merge reviewed PR #23 after exact-head CI, then manually dispatch stable signing on main twice. Keep #5/#7 open; no handset changes or public release. ChatGPT/GitHub primary; Work if necessary; Codex only as owner-approved last resort.

## INV-B1-02 — Organization signing setup checkpoint (2026-12-05)
- Reviewed Codex's original artifact evidence below; three historical code-1 CI APKs have different signers. No repeat local inspection needed. Installed handset identity is still unknown.
- Use organization Actions secrets restricted to Eden-Inventory only, following the updated signing guide on this branch. The existing manual workflow already references the five expected names; no workflow/runtime changes required for organization scope. Connector cannot enumerate secret names or dispatch a new run; owner must confirm availability/overrides and configure values privately. Neither absence nor setup is independently verified.
- Hub [PR #2](https://github.com/EdenP-Development/Eden-Development-Standards/pull/2) proposes signing planning at new-project inception and verified dedicated internal identity/recovery before first persistent Android test distribution. No existing identity rotation.
- Next: confirm existing key/secret status, recover or provision privately on TUBER if needed, verify independent encrypted recovery, dispatch two separate main builds and verify/archive both. USB debugging is not a signing prerequisite. Issues #5/#7 remain open; no handset changes or release authorization.

## INV-B1-02 — TUBER artifact and device-preflight checkpoint (2026-12-05)

- TUBER has synchronized clean `main` working copies of [Eden Inventory at `1dca775e`](https://github.com/EdenP-Development/Eden-Inventory/commit/1dca775e459e69f25092f0f73871299f9e4feb62) and [Eden Development Standards at `8f1e4cef`](https://github.com/EdenP-Development/Eden-Development-Standards/commit/8f1e4cefa73babfbefb236d976272bc46bf6b81c). Existing Java/keytool 17, Python 3.12, Android platform-tools and build-tools 36 handled the preflight. No local Android compilation was needed for this checkpoint. The existing local SDK has platform 36 and Inventory's build specifies platform 35 and Gradle 8.9. Set those up only if local compilation becomes necessary.
- GitHub Actions reports success for both jobs in [run 47495983132](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47495983132). On TUBER, the three original CI ZIPs below were retained outside the source checkout and checked against GitHub's archive SHA-256 values. Each extracted APK matched its receipt's APK SHA-256. Android build-tools verified the same package (`com.edenpractical.inventory`) and version (`0.1.0-dev`, code `1`) for all three. The source SHAs are the PR test merge commits resolved in GitHub.
- The debug signers differ across runs. TUBER's `compare_apk_receipts.py` run rejected artifacts `15822413611` → `15922203345` for both certificate mismatch and unchanged version code. Any match to the installed APK remains unknown.

| Original GitHub ZIP | Receipt source SHA | APK SHA-256 | Observed signer certificate SHA-256 |
| --- | --- | --- | --- |
| [15773472928](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47203178091/artifacts/15773472928) | `3ecbf38fe3570cfd2d4b8a858a7e820cf7813940` | `51fb4c378ddff7789379b4a43ea5003bb4f8a049dbab179384ecc11ccd308ef7` | `dd9fe63910f2d1dd38c5305e26e9e99353f76596fa8d671539f3c4e0dd8d39af` |
| [15822413611](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47298698851/artifacts/15822413611) | `d465dfff68ad31efd8146f44a5e6083884bb6d05` | `ca2f40c441251a9d9070d24f640df21054bbadb1041d0b1c46d795b3e8384b9b` | `2cccbde4351412f770edbe5c14823bdf094a12acc97483332282080ce53de246` |
| [15922203345](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47495983132/artifacts/15922203345) | `4a76e3284b2be202723340cfed96ffa916e5ba7f` | `70b672097310a9fbdbbd80776f508664c6cc4b31209e6ff5d88aacff40c670e6` | `0ec9c630a373eea2a5b3e2dbc9092d37e7cacadb5f9e566260969802c5eb8227` |

The hub's [Inventory registry entry](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/APP_REGISTRY.json) lists the five expected `EDEN_INTERNAL_*` secret names and records dedicated internal signer setup and independent backup as pending. The owner also believes Inventory's secrets have yet to be created. Confirm which secret names GitHub Actions makes available to Eden Inventory and use the existing organization process for an Inventory-specific internal key. Follow [the hub's key-custody standard](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/SIGNING_KEY_MANAGEMENT.md). Once the credentials are in place, run the existing stable internal workflow twice on `main` and verify both original artifacts. GitHub signing and artifact verification can proceed independently of USB debugging.

For the existing handset, use the original install artifact or receipt if the owner can identify it. ADB is an optional way to confirm the exact installed APK when provenance is uncertain. TUBER's ADB device list was empty at this checkpoint. Keep the existing app and records in place. If the installed signer is unknown or incompatible, get owner approval for an isolated test baseline before using it for acceptance. Physical export/restore [#5](https://github.com/EdenP-Development/Eden-Inventory/issues/5), stable signing and in-place preservation [#7](https://github.com/EdenP-Development/Eden-Inventory/issues/7), and Beta 1 approval remain pending.

## INV-B1-01 — Hub registration and owner acceptance sequence (2026-12-05)
- Central [APP_REGISTRY.json](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/APP_REGISTRY.json) now records Eden Inventory at hub commit [6aac8260](https://github.com/EdenP-Development/Eden-Development-Standards/commit/6aac8260fe6eecb931b6dee1de72da78819c8cd3): ordinary CI debug and stable internal test channels use provisional package com.edenpractical.inventory; public Beta 1 identity, signer and accepted artifacts remain unverified.
- Owner sequence on TUBER: (1) retain existing installation and records; complete a disposable-data file-picker export/restore test on an appropriate test installation before relying on backup; (2) inspect existing APK signer and package read-only before assuming compatibility with a new key; (3) configure and independently back up dedicated internal signing key privately per [signing guide](INTERNAL_APK_SIGNING.md); (4) manually run stable internal workflow on main twice and retain both original APK ZIPs/receipts; (5) verify candidate and installed APK with the preflight, establish a separately approved disposable-data baseline if old signer differs, then test in-place update and persistence; (6) complete [first device smoke test](FIRST_DEVICE_SMOKE_TEST.md), including actual document-picker recovery and visual checks.
- Never uninstall, clear data or bypass a signer mismatch to force an update. No signing credentials, device access, stable-signed artifact, physical test or release approval obtained in this checkpoint. Issues #5 and #7 remain open. No runtime changes; defer overlapping engineering until physical evidence identifies a concrete gap.

## PR #18 merged — candidate APK integrity preflight (2026-12-05)
- [PR #18](https://github.com/EdenP-Development/Eden-Inventory/pull/18) **merged** into `main` at `87357069390375296943e16532ba9cdbcb7ad1e9` after both Android build/test and emulator jobs passed in [Actions run 47495983132](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47495983132).
- Preflight `scripts/inspect_installed_apk.py` now requires **both** the candidate receipt and actual downloaded APK, validates the APK's exact package/version/signing certificate/hash against its receipt, and compares against the APK actually installed on the phone (ADB read-only). Its new unit tests passed in CI.
- **Current acceptance boundary:** no protected internal signing identity has yet been configured; no cross-run signed APK series created; no ADB test on the owner's device and no actual phone in-place update or Android file-picker JSON roundtrip. [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7) and [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) remain open, Beta 1 not approved. Do not uninstall existing test APK or clear its data.
- Immediate next action: owner-side signing secret setup and read-only device identity check on TUBER; keep keystore/password/base64 out of chat, commits and screenshots.

## PR #18 — verify candidate APK binary before phone preflight (2026-12-05)
- [PR #17](https://github.com/EdenP-Development/Eden-Inventory/pull/17) was merged after green CI; its read-only ADB inspection checks the APK *actually installed* on the phone but has not been run on a physical device.
- [PR #18](https://github.com/EdenP-Development/Eden-Inventory/pull/18) hardens that inspection: require **both** candidate `apk-receipt.txt` and actual extracted APK, independently inspect certificate/package/version/checksum via Android build-tools, compare the binary to the receipt, then assess the installed APK for upgrade compatibility. Four mismatch/positive tests added. The owner-side command becomes `python scripts/inspect_installed_apk.py candidate-apk-receipt.txt candidate.apk`.
- [PR #18 CI run 47495983132](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47495983132) was in progress at this checkpoint. Do not merge or claim a pass before both jobs finish.
- No real phone was accessed, no signing secrets configured, no signing-compatible cross-run APK generated, and no physical in-place upgrade or file-picker export/restore accepted. Issues #5 and #7 remain open and Beta 1 is not approved.

## PR #16 merged; PR #17 read-only installed APK preflight (2026-12-04)
- [PR #16](https://github.com/EdenP-Development/Eden-Inventory/pull/16) **merged** at `88a1ed21e9a9d55e2016daf129153960b6ce5939` after both jobs in [Actions run 47304150380](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47304150380) succeeded. The manual internal signing job now requires `refs/heads/main`; this does not replace branch protection, approval and secret controls.
- [PR #17](https://github.com/EdenP-Development/Eden-Inventory/pull/17) **merged** at `4be4fc6a1cf8e7c3bc09b90356793743c1542ffe` after both Android jobs in [Actions run 47423538231](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47423538231) succeeded. Adds read-only `scripts/inspect_installed_apk.py` for ADB retrieval of the installed phone APK, with actual package/version/signer/checksum verification against a candidate receipt and optional old receipt matching, plus nine offline tests and TUBER instructions. The tool has NOT yet been exercised on a physical phone.
- No signing secrets supplied and no stable-signed internal artifact or physical phone testing performed. Keep Issues #5 and #7 OPEN. No uninstall or forced upgrade workarounds.

## PR #15 merged — validated JSON backup recovery (2026-12-04)
- [PR #15](https://github.com/EdenP-Development/Eden-Inventory/pull/15) merged to `main` at `f3e011d95ba9e47e73ae60133f1e4248b2fd6787` after both jobs in [Actions run 47299877598](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47299877598) succeeded. Its new `ExportRestoreRoundTripTest.kt` uses a disposable on-emulator SQLite DB to export, modify data, reject malformed JSON without changing the DB, restore and reopen to verify inventories, quantities, minimum thresholds, checked linked shopping entries and removal of temporary data.
- This verifies the core database JSON recovery flow, **not** actual Android Storage Access Framework document-picker interactions on the owner's phone. [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) remains OPEN; Beta 1 not approved.
- Combined with merged PR #13, both same-key in-place emulator upgrade preservation and core JSON backup/restore are automated; [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7) still requires stable cross-run signing secrets and real phone acceptance.

## PR #14 merged — compact Data & backup menu (2026-12-04)
- [PR #14](https://github.com/EdenP-Development/Eden-Inventory/pull/14) merged into `main` at `48fd3af5b02b28921a2b6386bef3cbf6a94590b6` after Android build/unit/APK checks and emulator tests passed in [Actions run 47298698851](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47298698851).
- The prominent permanent Export/Restore header buttons have been replaced by one `Data & backup` action; its dialog offers the same Export/Restore entry points and existing warnings/file picker. No SQLite schema or JSON format changes. The first-device checklist was updated for the new menu.
- **Important:** Android emulator automation verifies navigation, not successful owner-device SAF file export/restore. [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) remains open, physical phone proof not obtained.
- [PR #15](https://github.com/EdenP-Development/Eden-Inventory/pull/15) separately adds SQLite JSON export/restore and invalid-file rollback regression coverage. Linux build green in [run 47299877598](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47299877598); emulator check still in progress when last checked. Do not merge without final test result; if main has advanced check merge compatibility.
- Signed internal-build owner secrets and real in-place upgrade acceptance remain pending in [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7). Don't uninstall the installed app to force a testing APK update.

## Compact backup entry — UI branch (2026-12-04)
- Branch `ui/backup-actions-menu`: the prominent top-level Export/Restore pair is replaced with one labeled `Data & backup` button; tapping opens an Android dialog listing `Export data` and `Restore data`. Existing Android SAF file picker flows, warnings, atomic restore, database, and backup format remain unchanged.
- Added Android first-use instrumentation asserting that `Data & backup` is enabled and the two full-width header actions no longer occupy the primary screen. **Phone accessibility, actual file picker export/restore and visual fit still require manual testing.**
- Review and merge only after Android build/emulator CI passes. Physical export/restore [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) remains open.

## PR #13 merged — emulator in-place upgrade preserved SQLite records (2026-12-04)
- [PR #13](https://github.com/EdenP-Development/Eden-Inventory/pull/13) merged into `main` at `6f4c06f4f476f0907292870d3c630f13713d1013` after both [Actions run 47295721023](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47295721023) jobs passed.
- In a disposable Android emulator, `scripts/rehearse_emulator_upgrade.sh` installs a version-code-1 APK, seeds inventory quantities/minimums and checked shopping records, builds version-code-2 with the **same runner signing key**, and uses `adb install -r` followed by explicit assertions that the SQLite records survived. The test fails CI if stage assertions or in-place install fail.
- Instrumentation evidence retained as `eden-inventory-android-test-reports` artifact ID `15822206081` on that run; expires 2026-12-18.
- **Scope boundary:** this proves a same-runner/same-key emulator upgrade, not two GitHub-runner builds or a real owner phone. Private stable signing secrets/manual workflow remain unconfigured/unverified, and **existing phone app must not be uninstalled to force an upgrade**. [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7) stays open.
- JSON export/restore full file-picker roundtrip on owner phone still not performed. [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) stays open; Beta 1 not approved.

## Emulator in-place upgrade rehearsal — PR candidate (2026-12-04)
- On `test/emulator-inplace-upgrade`, added opt-in guarded Android instrumentation seeding two inventories, distinct quantities/minimums, and checked shopping entries, followed by a separate verification after `adb install -r` upgrades app `versionCode=1` to `2` using the **same runner's debug signing identity**.
- Added `scripts/rehearse_emulator_upgrade.sh`, wired to macOS emulator workflow after ordinary instrumentation. Stages verify actual test counts and installed version code, failing CI if upgrade or stored records fail.
- This is **not** proof that two independent CI runs use the same signer or that the owner's physical device can install an update. Owner-side protected signing workflow and physical device acceptance remain pending (Issue #7), as does JSON export/restore manual test (Issue #5).
- Treat rehearsal as unverified until the branch passes GitHub Actions. The existing phone installation remains untouched.

## PR #12 merged — signed APK compatibility preflight (2026-12-04)
- **PR #12 merged** into `main` at `ac9deb216ef3b527bd6bf53b85b910e4b138c60e` after both jobs in [Actions run 47289371716](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47289371716) passed.
- PR #12 reconciled the conflicts with already-merged PR #10 and includes both: six signer parsing fixtures and ten APK receipt comparison tests; the Android build and emulator checks were verified on the combined source.
- Run `python3 scripts/compare_apk_receipts.py old-apk-receipt.txt new-apk-receipt.txt` when BOTH receipts are for builds independently proven to be the installed and candidate APKs. It checks matching package/signing certificate, increased version code and changed APK bytes. **A pass is not installation/saved-data proof**.
- PR #11 was closed as superseded, not merged. PRs #10 and #12 are now merged.
- Owner-controlled protected GitHub signing secrets still must be configured before the dedicated stable-signed internal workflow can run. No owner phone upgrade has occurred. Issue #7 remains OPEN and **do not uninstall current test app to bypass a signing mismatch**.
- Physical export/restore still only visually explored; Issue #5 remains OPEN and blocks Beta 1 acceptance.

## PR #10 merged and PR #12 combined compatibility preflight (2026-12-04)
- **PR #10 merged** into `main` at `43facf721b08cd5b911190e7754cf441f0801ba1` after both jobs in [Actions run 47282296685](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47282296685) succeeded. Six signer parser fixture tests are now in main, checked by CI.
- PR #11 initially passed its independent build/emulator tests on [Actions run 47283230404](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47283230404) but **could not merge** because it and PR #10 edited the same Android workflow file. PR #11 was closed as superseded, not merged.
- [PR #12](https://github.com/EdenP-Development/Eden-Inventory/pull/12) reintroduces the conservative APK receipt compatibility tool and ten regression tests on a branch based on merged PR #10. The Android workflow retains both suites. Fresh combined-source verification [run 47289371716](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47289371716) was **in progress** when checked; PR #12 must not merge without successful build/emulator checks.
- Receipt comparison checks package, signer fingerprint, increasing version code, and different APK checksum; it is not evidence that the installed phone app matches the prior receipt or that data survives an in-place upgrade.
- Owner-side stable signing secrets, protected workflow execution, two-build physical upgrade and JSON export/restore remain unexecuted. Do not uninstall phone test app or claim Beta 1 ready. [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7) and [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) remain open.

## PR #9 merged — stable internal-signing groundwork (2026-12-04)
- [PR #9](https://github.com/EdenP-Development/Eden-Inventory/pull/9) merged into `main` at `1195807c0d3fc025723d5b82ef76233ca65974e1` after both Linux build/unit/APK checks and macOS emulator instrumentation passed on [Actions run 47268694722](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47268694722).
- Added manually dispatched `.github/workflows/internal-apk.yml`, an opt-in consistent internal signer in `app/build.gradle.kts`, expected certificate comparison, incrementing internal `versionCode`, and [private signing setup guide](INTERNAL_APK_SIGNING.md).
- **Important scope:** CI passed in its ordinary runner-debug-signing mode. The separate protected-secret manual workflow remains **unconfigured and untested**; signing key/secrets and phone installation are owner-side tasks. Do not report an upgrade-safe signed APK as delivered yet.
- Earlier phone testing APK may have different signer from future internal build. **Do not uninstall**, force-update, or clear phone app data to bypass signature mismatch. Safe migration/backup and actual in-place upgrade testing are still tracked in [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7).
- Physical JSON export/restore test still unexecuted per [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5). Beta 1 remains not approved.

## PR #8 merged and stable internal signing implementation proposed (2026-12-03)
- PR #8 merged into main at `d0a4aadebbc90e40745dc18a10154a7c7697a126` after both jobs succeeded in [Actions 47252806647](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47252806647). APK receipts now report the signing certificate SHA-256 as well as APK SHA-256.
- Branch `ci/stable-internal-signing` introduces an **opt-in, manually triggered** dedicated internal-test APK workflow and Gradle signing configuration. Ordinary PR builds retain runner debug signing; no keystore or passwords are committed. Explicitly requires owner's private GitHub Actions secrets before it can produce a stable-signed APK.
- [Signing setup and safe-upgrade instructions](INTERNAL_APK_SIGNING.md) include owner-side secure key creation, a failed-closed build, and saved-record upgrade acceptance. A newly created key cannot update the previous ephemeral-key APK: **do not uninstall the existing test app to force an upgrade.**
- This branch is not proven until PR build/emulator CI runs, and protected-secret manual workflow plus data-preserving phone upgrade remain unexecuted. [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7) stays open. [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) for physical export/restore remains open.

## PR #6 merged — compact shopping actions (2026-12-03)
- Merged [PR #6](https://github.com/EdenP-Development/Eden-Inventory/pull/6) to `main`, merge commit `fdc3b6063dc5d55008cc37a1d615d623e2b79926`.
- [Actions run 47251129138](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47251129138): Android build/APK identity checks **passed** and emulator instrumentation **passed**.
- Shopping items now show **Edit**, **Got it/Undo**, **Remove** together in a compact row. Added regression test asserting the three controls share a row and checked state survives undo. Original inventory/shopping schema unchanged.
- **Phone QA still pending for this layout**, especially narrow screen and larger text. Do not claim real-device review of the new row until a new signed compatible APK is installed.

## Signing continuity investigation — Issue #7 / PR #8 (2026-12-03)
- Identified risk: fresh GitHub-hosted CI debug builds may have different signing certificates; incompatible APKs may be refused as updates. **Do not uninstall the installed testing app to force an upgrade** or clear test records.
- [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7) tracks persistent internal signing plus actual in-place upgrade and saved-data preservation acceptance.
- [PR #8](https://github.com/EdenP-Development/Eden-Inventory/pull/8) adds public signer certificate SHA-256 to the APK provenance receipt. First run failed due to unexpected apksigner signer output syntax; parser was improved to accept SDK-range signer labels. New run `47252632063` was **in progress when checked**. **PR #8 not merged.** Recording signer certificates does not yet solve signing continuity.
- Physical JSON export and restore were only visually checked, not executed. [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5) remains open and blocks Beta 1 acceptance.

## PR #4 merged — physical-phone UI corrections (2026-12-03)
- **PR #4 merged** into `main` at `5ab653adf24ff1c20bf0b924c6c15e5be06cfcdb`.
- Successful [GitHub Actions 47248910862](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47248910862): Android build/JVM/SQL/APK verification **passed**; Android emulator instrumentation **passed**.
- Source-linked internal debug APK artifact `eden-inventory-debug-apk`, ID `15798775268`, expires 2026-12-18, includes checksum receipt. Source commit for that artifact: PR head `8988ef11c99bc5c79b2fe489b215f482be67c875`, not the merge commit.
- Implements Android 15 status-bar inset and icon-contrast correction, plus high-contrast selected tabs and selection assertions. **Visual re-test on owner phone still required**; emulator success does not prove system-bar layout on their hardware.
- Owner explicitly confirmed they only opened export/restore dialogs—no actual save or recovery round-trip. Tracked in [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5); keep as Beta 1 blocker until executed with disposable records.
- Older entries below are historical; PR #4 is merged.

## Physical Android screenshots — first UX findings (2026-12-03)
- Owner provided ten phone screenshots showing Add item form, inventory quantity change (20, 14, low at 4), Shopping empty/checked/unchecked, and Export/Restore warning dialogs. **These are visual observations, not proof of successful JSON export/restore.** No completed save/recovery round-trip yet.
- Confirmed UI defect: app title intrudes into the system status-bar region on target-35 phone; status icons are low contrast. Fix branch `fix/phone-ui-insets-tabs` adds Android 15 system-bar padding and dark status-bar icon styling. Physical re-test required.
- Confirmed UI defect: current selected tab was rendered disabled (grey text) while inactive tab looked stronger. Fix uses distinct active green/high-contrast tab and keeps both controls enabled; added Android instrumentation selection assertions.
- Remaining UX opportunities (not yet implemented): Export/Restore controls occupy prominent Home space; warning dialogs are text-heavy; shopping rows use large full-width edit buttons and wasted vertical space; item status currently only plain `LOW` text. Consider a compact toolbar/settings area, clearer card hierarchy, and richer yet restrained low-stock treatment after first two fixes are verified.
- Avoid claiming first physical QA complete. Screenshots do support that navigation and stock quantity changes were possible on the phone, but do not establish persistence after restart, real device restore correctness, accessibility, or release readiness.
- PR for fixes must pass Android build and emulator tests before merge. Preserve existing SQLite data schema and export/restore logic.

## PR #3 merged — verified debug APK receipt (2026-12-03)
- **Merged PR #3** into `main` at merge commit `b934fa1f7d99f6d2d5d9f12e113d6efc54080100`.
- PR-head GitHub Actions run [47203178091](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47203178091): Linux Android build/JVM/SQL job **SUCCESS**, macOS emulator instrumented job **SUCCESS**. APK verification step confirmed package `com.edenpractical.inventory`, version `0.1.0-dev` / code 1, and valid APK signing signature, generating a SHA-256 + source-commit receipt.
- Debug archive `eden-inventory-debug-apk`, artifact ID `15773472928`, expires 2026-12-17. Download the ZIP from the Actions run's Artifacts; extract both APK and `apk-receipt.txt`. Receipt source commit is PR head `2677627600f4a71051e858001abaaf8ae8b28756`, not later merge/documentation commits. Confirm extracted APK SHA-256 against receipt before testing.
- The build is **internal debug only**; no physical-phone/Fire Tablet acceptance, manual export/restore file-picker verification or Beta 1 release approval. Test with invented data using `docs/FIRST_DEVICE_SMOKE_TEST.md`.
- Earlier entries below document troubleshooting as historical checkpoints; PR #3 is no longer open. Retain the source-linked receipt with any recorded device feedback.

## PR #2 merged — Android first-use smoke tests (2026-12-03)
- **Merged PR #2** to `main` at `2c9c47eeedaf7e1313e4c34638cdeda85795746b` after green head CI.
- Final PR-head GitHub Actions run `47071217160`: both `verify` and macOS Android emulator `instrumented` jobs **SUCCESS**. Previous run `47071176868` also green. Android test report artifact `15701614524`; debug APK archive artifact `15700428822` retained temporarily in Actions.
- Two focus-independent Activity view-tree UI tests merged: Shopping tab without initial stock setup; Inventory/Shopping navigation and stock quantity persistence after activity recreation. The existing database/instrumentation tests also passed as part of the same job.
- Coverage limitation: these smoke tests do **not** fill entry forms, confirm dialogs, drive document pickers, inspect layout visually, or cover a real physical device. Those remain Beta 1 acceptance blockers.
- The PR's historical triage entries below document previous failed runs but **do not** describe current status. Treat verified source as merged, not an open PR. On any subsequent development change, require fresh CI for that commit.
- Next: perform manual physical-device smoke checklist `docs/FIRST_DEVICE_SMOKE_TEST.md` using disposable records; capture screenshots or issue notes; do not release Beta 1 before export/restore and usability checks.

# Eden Inventory — Handoff
Updated: 2026-12-01

## Status
Repository ownership verified at `EdenP-Development/Eden-Inventory` (public, main). INV-01 implementation source committed directly on main: Android Gradle scaffold; native Activity for switching/creating inventories, adding items, adjusting quantities, low-stock indicators, independently adding/checking/removing shopping entries; SQLite schema currently v3 with versioned non-destructive migration paths and foreign keys; generic plan availability calculator and seven JUnit tests; push/PR GitHub Actions build + test workflow. Gradle Android build and macOS emulator integration tests passed; physical-device QA, independent manual backup/restore checks, plan UI and release remain pending. No APK delivered. Do not infer a completed Android toolchain or chosen license.

## Owner direction
Build practical, easy-to-understand software. Household and business uses share a configurable engine without forcing grocery-centric language. Multiple inventories; shopping lists usable independently; optional generic Plans for recipes, builds, kits; color + label readiness indicators; local-first and no mandatory account. Keep effort proportional and do not make maintaining inventory a second job.

## Canonical reading
- [CONOPS: operating scenarios and boundaries](CONOPS.md)
- [App Bible: product identity and design decisions](APP_BIBLE.md)
- [Roadmap: milestones, verification and scope](ROADMAP.md)
- [Project brief](PROJECT_BRIEF.md)
- [Hub Inventory discovery brief](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/ideas/EDEN_INVENTORY_BRIEF.md)
- [Hub project starter](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/templates/NEW_PROJECT_STARTER.md)
- [Hub reusable toolkit](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/DEVELOPMENT_TOOLKIT.md)

## PR #2 emulator test rewrite — 2026-12-03
- GitHub runs `47065878442` (retry) and `47066784766` both completed with successful build jobs but Android emulator **failures**: same 2 of 14 tests, `FirstUseUiTest` Espresso `RootViewWithoutFocusException`; 12 other Android database tests passed. Unlocking the emulator alone did not solve the test focus problem.
- Replaced the two focus-dependent Espresso tests with Android Activity view-tree smoke checks. New checks validate switching Inventory ↔ Shopping with no inventory setup, real button dispatch, visible item quantity after switching tabs, Activity recreation and persisted SQLite quantity. Removed redundant Espresso dependency. Production code unchanged.
- **Coverage change:** new tests no longer automate adding/editing items via dialogs, marking entries complete, or filling forms. Those flows remain required in manual on-device acceptance and should get dedicated automated coverage later with a stable UI harness.
- Latest change commits: `5462366` (test rewrite) and `f68ed26` (dependency removal). **Await GitHub CI passing for this exact branch head before merging PR #2**; no success claim for new tests yet.

## PR #2 UI-test failure triage — 2026-12-03
- Original PR run `47023193391`: build/JVM and existing database tests passed; emulator completed 14 instrumented tests with **12 passed, 2 failed**. Both newly added Espresso UI tests failed with `RootViewWithoutFocusException` on macOS emulator. No evidence of failing inventory calculations or database persistence.
- Updated `.github/workflows/android.yml` on `test/first-use-ui` to wake/unlock the emulator and extend display timeout before executing `connectedDebugAndroidTest`; source feature code unchanged. Commit `76e099a`.
- Follow-up run `47065878442` initially failed during Gradle artifact resolution due to Maven Central **HTTP 429**, not source compilation. A retry of failed jobs was requested successfully; the build/JVM job passed and the emulator job was **in progress at last observation**. Inspect job result and XML/HTML test reports before merging PR #2.
- PR #2 remains open/unmerged. Physical-device UI, large-font, file-picker export/restore checks remain pending.

## UI smoke coverage PR #2 — 2026-12-02
- Opened [PR #2](https://github.com/EdenP-Development/Eden-Inventory/pull/2), branch `test/first-use-ui`, adding Espresso test dependency and `FirstUseUiTest.kt`.
- Two automated user-flow scenarios: (1) shopping list used with no inventory setup, entry quantity 2, check/uncheck and switch tabs; (2) add an inventory item with quantity/minimum and verify it survives Android Activity recreation. Uses disposable test data.
- GitHub workflow run `47023193391` was started for PR #2. **Do not claim build or UI checks passed until the run is completed successfully.**
- Manual phone/Fire Tablet acceptance, document picker export/restore UX, large-font and narrow-screen review remain outstanding. This test is not equivalent to real user QA.
- After green CI, merge PR #2 and update the first-device checklist with exact coverage.

## PR #1 merged — verified Android baseline (2026-12-02)
- **Merged PR #1 to `main`** with merge commit `56207cfae427e8130b7d9ac84b0223c1853c25f5`.
- PR head `348218e` GitHub Actions run `46858698907`: **both jobs succeeded** — Android build/JVM + SQL checks and macOS Android emulator instrumentation. Prior successful run `46858647091` retained debug APK artifact `15593236384` and Android test reports `15593602282`.
- This is the first verified full CI/emulator checkpoint. GitHub-hosted Android test passing does **not** prove usability or data safety on the owner's physical phone or Fire tablet. Still require manual first-use navigation, rotation, narrow UI, and document-picker export/restore test on disposable data.
- All PR fixes and regression tests now live on main; future docs should not say PR #1 remains open or that no Android build has succeeded. Chronological entries below preserve earlier history.
- Do not publish as Beta 1 yet. Next practical task: obtain/install internal debug APK, do a reproducible on-device smoke checklist, and capture screenshots/feedback before adding new features.

## Emulator CI root cause — 2026-12-02
- GitHub run `46856407434`: `verify` job **passed**, produced debug APK artifact `15591861140`. `instrumented` job **failed before any tests ran**: Ubuntu 26.04 runner reported no hardware acceleration; emulator `emulator-5554` never appeared and runner timed out waiting for boot. Not an app assertion failure.
- On `verify/android-build-gate`, switched only the emulator job to `macos-15-intel` to run x86_64 Android emulator with host acceleration. The build/unit job remains on Linux. macOS hosted job consumes more runner minutes; reevaluate after tests and avoid idle retries.
- New emulator job still needs confirmation. Do not merge PR #1 or say Android instrumented tests passed until actual job results are inspected. Debug APK is internal test-only.

## Verified Android build breakthrough — 2026-12-02
- **Actual GitHub Actions evidence:** PR #1 run `46856407434`, commit `ac2f339`. Job `verify` **SUCCEEDED**: Kotlin/Android build `:app:assembleDebug`, Android instrumentation APK compilation `:app:assembleDebugAndroidTest`, JVM tests `:app:testDebugUnitTest`, migration SQL and reusable-list SQL checks all finished successfully.
- First confirmed debug APK workflow artifact: `eden-inventory-debug-apk` (artifact ID `15591861140`, SHA-256 archive digest `bfca3be7c2690a343db1861190853692f9efabc732cf745a15cfbbc208b4e716`), retained until approximately 2026-12-16. Obtain through [Actions run](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/46856407434); no sandbox/downloaded APK verified in this conversation.
- Prior actual failures and resolutions: run `46797593414` failed in deprecated SDK package installation by `setup-android@v3`; next run `46856283151` failed in optional diagnostic because `sdkmanager` wasn't on PATH. Removed SDK setup action and made diagnostic optional; the following build passed.
- **Remaining checks:** as observed when recording, emulator job `instrumented` was still in progress; no connected Android database tests reported passing yet. Physical install, UI QA and file-picker export/restore remain unverified; PR remains OPEN/unmerged.
- Verify latest PR-head CI after any new documentation commits rather than assuming a previous commit's success applies automatically.

## PR #1 actual CI failure and fix — 2026-12-02
- **Verified real failure:** PR commit `d3700f7` GitHub Actions run #66 (`46797593414`) failed in `android-actions/setup-android@v3` before Gradle started. Job log: sdkmanager attempted obsolete package `tools`; "Failed to find package 'tools'". Android emulator job was skipped. This was CI setup, not a proven app build failure.
- Removed `android-actions/setup-android@v3` from both jobs on `verify/android-build-gate` so GitHub Ubuntu runner's installed Android SDK can be used. Follow-up run status not yet confirmed. Inspect next job before claiming compilation/tests pass.
- PR #1 is still open and unmerged. No verified debug APK yet.

## PR verification checkpoint — 2026-12-01 evening
- Opened [PR #1](https://github.com/EdenP-Development/Eden-Inventory/pull/1) on branch `verify/android-build-gate` instead of committing verification changes directly to main. This provides a pull-request-triggered CI path and preserves reviewability.
- Workflow PR changes: manual `workflow_dispatch`, report installed Gradle/Android SDK information, and retain Gradle unit-test diagnostics even on failure.
- Found and fixed a JSON restore validation edge case: before this PR, a string with over 100 characters but short trimmed content could pass the length rule; restore now validates full stored length. Added an Android regression test asserting rejection and unchanged existing data.
- Queried connector pull-request workflow runs for both early and latest PR commits; **no run records were returned**. This is not a pass or a failure determination. No APK, emulator test or Android build result verified.
- PR remains OPEN/unmerged. Do not report PR source changes as merged into `main`; verify CI, inspect logs if available, then merge after checking. If GitHub Actions are paused/exhausted, keep source reviewable and use TUBER's local Android tooling as the fallback.

## Independent verification checkpoint — 2026-12-01
- Confirmed latest `main` source remains the existing inventory/shopping/export/restore implementation; no APK or successful Android build was retrieved. Public GitHub Actions page/API inaccessible from this environment, and connector commit status does not expose workflow job results.
- **Local Kotlin check PASS:** compiled production-equivalent `PlanAvailability.kt` and `QuantityRules.kt` with the Kotlin command-line compiler; seven smoke assertions passed (increase, underflow, overflow, low-stock, complete meals, unknown stock, repeated requirements). A reproducible `scripts/verify_core_kotlin.sh` was added to compile the repository's actual source files; checked-in script execution in CI remains unverified.
- **Local SQLite logic checks PASS:** reproduced migration SQL from v1 and v2 to v3, plus reusable-list insertion; prior quantities/entries preserved, copied checkmarks cleared and source list left intact. These checks are NOT actual Android/SQLiteOpenHelper tests. The check scripts remain in `scripts/`.
- **Blockers persist:** Android Gradle compilation, GitHub Actions workflow execution, Android instrumentation, APK installation and manual SAF export/restore round-trip are unverified. No production or user-data reliance authorized.
- Next action when build evidence is available: inspect failing job logs, fix the first concrete error, rerun, then use disposable emulator/phone for upgrade and restore tests. Avoid feature expansion until a verified Android build exists.

## INV-05 restore source checkpoint — 2026-12-01
- Added `InventoryRestore.kt` for JSON v1 **replace-all** restore with bounded UTF-8 input, format/version/type/ID/quantity checks, uniqueness and relationship validation, and an explicit preview before any database modification. Invalid or unsupported files are rejected.
- Replacement is a single SQLite transaction: delete child records, reinsert parents/children with original IDs, verify foreign keys, commit only after the entire operation succeeds; a database exception must roll back to the previous state.
- Android UI now has **Restore data** using the system open-document picker, file preview with counts, and a separate destructive-replacement confirmation. Export remains user-controlled; exported JSON is unencrypted and should be stored safely.
- Added Android instrumented tests for export -> modify -> restore round-trip, malformed references, duplicate IDs, unsupported export version, and an injected database trigger failure that must roll back. Existing migration and restock tests remain in the suite.
- **Important: code and tests committed, NOT build or device verified.** No Android CI success, emulator test result, phone QA, safe-release review, or APK confirmed. Do not rely on the new restore feature with real records until actual tests pass and exported files have been restored on a disposable device.
- Current export format is `eden.inventory.export` v1; schema version is 3. Restore is REPLACE, not merge. No historical purchase data or user preferences are currently part of the export; future fields require migration and compatibility policy.
- Next gate: verify Android compilation + connected instrumented tests and a physical/virtual file-picker round trip, including cancellation, invalid files, provider failure, rotation, large dataset, and replacement safety. Confirm downloadable debug APK only after green checks.
  
## INV-05 export foundation — 2026-12-01
- Added `InventoryExport.kt`: versioned `eden.inventory.export` JSON format v1 with all named inventories, stock items, shopping lists and shopping entries, stable IDs and optional item links. Export is a read-only consistent SQLite transaction.
- Added **Export local data** in the Android interface using Android's system create-document picker. User chooses destination. File is **plain JSON, not encrypted**. Explicit on-screen warning explains that import/restore is not yet implemented.
- Added Android integration test covering export format/version, multiple inventories/items/lists, quantities and links; **test execution remains unverified**.
- This is not a verified usable backup/recovery solution yet: no import/restore implementation, no round-trip validation, no independent file-integrity check, no full-device run or export-size/performance review. Do **not** treat a generated file as restorable until round-trip tests pass.
- Build status: available public Actions page could not be retrieved in this session; environment lacks Android build tools and GitHub workflow execution evidence. No successful APK or emulator execution claimed.
- Next hard gate: successful CI build + instrumented tests, manual SAF file inspection and tested import/restore with non-destructive failure handling before personal beta.

## Verification checkpoint — 2026-12-01 (latest)
- GitHub workflow now has two jobs: `verify` compiles debug app + Android test APK and runs JVM/SQLite scripts; `instrumented` uses Android Emulator Runner (API 35) to execute `connectedDebugAndroidTest` and retain test reports. This is a **workflow configuration**, not proof it passed.
- Android instrumented tests now include: initial restock requires checked entry; restock is single-use; source vs copied list independence; v1/v2 database upgrades; rejected overflow restock preserves stock/link; deletion of linked stock preserves the shopping entry.
- Independently ran a *local Python SQLite-equivalent rehearsal* of the v1->v3 and v2->v3 migration SQL including FK SET NULL; both returned PASS. This did not run the checked-in Python scripts verbatim or use Android/Gradle.
- Combined GitHub commit statuses are empty for current commit, which does **not** imply CI pass or fail. Full Actions run details are not retrievable from the available connector in this session.
- No compiled/downloadable APK, emulator screenshots or actual instrumentation pass verified. Before asking anyone to use this with real data, verify Actions, complete UI QA and add usable backup/restore.
- Current app database schema is **v3** (old chronological notes below may refer to past v1/v2). Initial Android implementation is still provisional, not beta/release-ready.

## INV-03/INV-05 verification foundation — 2026-12-01
- Added Android instrumentation tests under `app/src/androidTest`: fresh install and explicit one-time restock; reused-list independence; real SQLiteOpenHelper upgrades v1->v3 and v2->v3 with preserved legacy entries and inventory.
- Added AndroidX test dependencies and CI step to compile `assembleDebugAndroidTest` alongside `assembleDebug` and JVM unit tests. The tests are **not executed** by this build step; running instrumentation requires an emulator/device.
- Added CI artifact retention of the debug APK for 14 days when preceding build/test steps pass. No APK has been downloaded, installed, or verified in this session.
- CI status via available repository status interfaces is insufficient to confirm workflow success; owner can inspect `https://github.com/EdenP-Development/Eden-Inventory/actions`. Do not claim green CI, compiled APK, successful Android migration or release.
- Next: confirm workflow completes successfully; if not, inspect failing job logs and repair. Then execute instrumented tests on disposable emulator, review screens in narrow/large-font conditions, and implement tested user-controlled export/restore before storing real household or business data.
- Do not distribute current debug build as a stable beta or rely on it for production records; Android backup is disabled and there is no in-app export/restore yet.

## INV-03 reusable list increment — 2026-12-01
- Added **Reuse list** to make a new named shopping list from a selected existing list, resetting checked states, copying quantities, preserving the source, and intentionally omitting inventory links. This supports weekly essentials as reusable source lists without a new template schema or forced recurring calendar.
- Added **Rename** for lists and **Edit item** for shopping entries (name and positive integer amount).
- Kept schema v3, so this change does not introduce another database migration.
- Added `scripts/verify_list_reuse.py` as a focused source-SQL SQLite rehearsal and a CI step invoking it. **Execution of that committed script and Android build/test success are not confirmed in this session.**
- Open limitations: no dedicated template badge/manager, no recurring scheduling, no shopping-entry undo history, no business multi-user capability. Copied entries intentionally do not retain item links and must be manually relinked if restocking is wanted.
- Next: obtain actual green Android build plus screenshot/device checks, then improve list usability and introduce user-controlled backup before releasing test builds.

## INV-03 quantity/link/restock increment — 2026-12-01
- Database schema v3 adds positive whole-number shopping quantities and nullable links to a stock item. Free-text shopping stays supported.
- Shopping UI now allows entering quantity, selecting a linked item across inventories, and explicitly confirming a stock increase for a checked linked entry. Checking off never changes stock automatically.
- Confirmed restock runs in a database transaction, checks amount/overflow/item existence and unlinks the entry after success to prevent accidentally applying it again. Deleting a catalog item makes linked shopping entries ordinary free-text entries via foreign-key SET NULL.
- Upgrade v1->v3 and v2->v3 SQL rehearsals both passed against local in-memory SQLite fixtures (preserved entry IDs/check marks/amount defaults, checked FK behavior). Repository script and CI workflow updated; the committed script itself still needs CI execution confirmation.
- **Not yet implemented:** editing shopping entries/amount after creation, fraction/unit conversion, recurring templates, historical purchase ledger, multi-device sync, backup/restore. Restock is integer stock counts only.
- **Verification still needed:** Android build/test job, instrumented upgrade and restock tests, emulator UI and physical device. Do not claim working APK.

## INV-03 incremental checkpoint — 2026-12-01
- **Implemented, not build-verified:** multiple named shopping lists, switching and creating lists in the Android screen, separate entry queries per list, and restoration of active list across ordinary Activity recreation.
- **Schema v2:** existing v1 shopping entries are moved transactionally into the default "Shopping List", retaining IDs and checked states. Added SQL migration rehearsal script and a GitHub Actions step that executes it before Gradle. Local SQLite rehearsal of equivalent SQL succeeded (three old entries, foreign keys and independent new list). The committed script still needs CI evidence, and Android SQLiteOpenHelper upgrade is not device-verified.
- **Small-phone source adjustment:** inventory and shopping controls placed beneath labels to avoid single-row crowding; actual visual/device acceptance remains pending.
- **Unchanged limits:** one quantity per item, no named-list renaming/deletion, no list templates or purchase quantities, no confirmed restock integration, no backup/restore UI. Do not claim an APK or passing Android build.

## INV-02 incremental implementation — 2026-12-01
- Stock adjustments now reject underflow/overflow rather than silently clamping to zero. Database adjustment uses transaction plus conditional row update.
- Added pure QuantityRules helper and six JUnit test cases covering stock arithmetic and low-stock threshold behavior.
- Added item edit and delete operations; delete requires confirmation. Item editor allows name, quantity and minimum updates.
- **Verification pending:** GitHub combined commit status returned no statuses; Actions run results could not be confirmed. No Android SDK or Gradle executable available in local tool environment, so no actual APK build or emulator test has been performed. UI layout, physical taps, database upgrade/restoration and accessibility are unverified. Do not report tests passing.
- Current UI uses basic Android views and can become cramped with long labels / small screen widths; prioritize layout pass after build is green.

## Planning checkpoint
2026-12-01: living CONOPS, App Bible and roadmap added in this repository. They document agreed direction, provisional choices and staged development; do not override verified source state or imply tests passed.

## Next execution
First inspect actual GitHub Actions results and repair any build/test failure; statuses alone are insufficient. Verify UI on emulator, including small-screen scrolling, rotation, item increments/decrements, and offline persistence. Named shopping lists and basic item editing are source-implemented. Next verify CI/Android runtime and instrumented upgrades/restocking, then refine shopping-entry editing and list templates before plan UI. Establish migration tests and user-exportable backup before upgrades or personal-data reliance. SQLiteOpenHelper is a minimal starting implementation; reassess Room when schema/queries grow. Do not copy the web starter as production Android storage. Preserve owner choices and future upgrades.

## Outstanding
Provisional debug application ID is `com.edenpractical.inventory`; it is not a final signing/release identity. License, release signing, final design, installation/distribution, business security model, on-device backup, and physical QA are not selected/verified. Android backup remains disabled; export and restore are source-implemented but unverified, and app removal can lose data if no independently validated export exists. Schema v3 includes migrations from v1/v2. Continue testing migrations and never ship destructive upgrades. No publication authorized.
