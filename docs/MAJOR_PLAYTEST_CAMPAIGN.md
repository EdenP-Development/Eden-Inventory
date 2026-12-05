# Eden Inventory — Full candidate / major owner playtest campaign
Version 1 | 2026-12-05 | **Plan, not completed acceptance**

## Commander's intent
Develop a useful, broad **personal** Eden Inventory candidate and conduct one coordinated, multi-session owner playtest. Use real feedback to **keep, cut, refine, defer or redesign** features before naming Beta 1. Do not confuse one campaign with one install, one run, or an excuse to postpone automated data-safety verification.

**End state:** an approachable, offline-first tool for household, workshop and flexible personal inventory that covers stock, shopping, and reusable recipes/builds/kits, has understandable readiness and backups, and has a documented test outcome on a real device. No unproven enterprise, automatic-stock, cloud, financial, or regulated-use claims.

## Operating rules
- Ship **small reviewed PRs continuously**; keep Gradle, JVM and emulator regressions green. Never pool dozens of changes into one untestable final merge.
- One **coordinated owner playtest campaign** can include several sessions and restarts, one export/restore and one compatible upgrade **only after safe signing/backup prerequisites have been established**.
- Do not uninstall or clear data in order to update an existing installation. A signer mismatch is a BLOCKED upgrade, not a workaround invitation.
- Keep the current phone app unchanged until the owner deliberately chooses a safe test baseline. Prefer disposable sample records throughout.
- Local-first, no account, no forced cloud, free-text shopping first, explicit restock/consumption, plain wording, accessible controls, and progressive disclosure.
- **Unknown is not zero.** Units must be compatible; never invent conversions. Plans are non-consuming previews.
- No silent migration or destructive restore. Verify schema migration, round-trip backup and app upgrades in CI as they are implemented.
- Never turn feature completion or emulator success into a claim of physical-device acceptance.

## Build-out before the campaign (proposed delivery slices)

| Slice | User outcome | Acceptance to implement before owner playtest |
| --- | --- | --- |
| FC-01 Foundation polish | Inventory and shopping are fast, compact and readable | fix evident mobile issues, empty states, keyboard/dialog validation, touch/accessibility, offline cold/warm restart |
| FC-02 Plans & requirements | Save, edit, rename, remove Recipes/Builds/Kits/Plans, link to an inventory and item IDs, see accurate requirements | schema migration without loss; linked/unlinked/unknown states; duplicate requirement handling; no automatic stock changes; tested editing and deletion |
| FC-03 Readiness & shortages | See Ready / Almost / Needs supplies / Unknown, explain deficits and possible complete outputs when valid | compatible unit behavior; explicit unknown on missing/incompatible stock; zero/overflow tests; correct shortage math |
| FC-04 Shopping integration | Add missing materials from a plan into a selected shopping list only on user request | no duplicate/unintended restock; correct amounts; preserve independent free-text shopping and check state |
| FC-05 Personal usability | Optional category/location labels, useful sorting/search and faster entry if they reduce friction | avoid mandatory setup or excessive scrolling; preserve all existing records and fallback labels |
| FC-06 Reliability | Safe backup/restore, app updates, DB migration and recoverable errors | failure/rollback regression coverage; malformed JSON rejection; unchanged data after crashes; accessibility and privacy review |
| FC-07 Candidate packaging | One traceable, signed candidate with provenance and practical owner guide | stable signer controlled by owner, reproducible source/receipt checks, known device compatibility, accepted test checklist |

**Deliberately not blockers for this candidate:** cloud/sync, business shared editing/roles, encryption claims, QR/barcode, photos, notifications, live pricing, purchasing, full budgeting, advanced analytics, elaborate meal-calendar management. These remain later candidates unless campaign feedback demonstrates essential value.

## One major owner playtest — sessions
Use the same test campaign and candidate version throughout, except for the explicitly controlled upgrade scenario.

1. **Fresh path / no account:** airplane mode; create milk/bread/eggs shopping entries with no inventory setup; check/uncheck, edit/remove, reuse list; note navigation time and confusion.
2. **Household:** create Pantry and Garage, add stock, low thresholds, change counts, edit and delete with confirmations; force-close/restart; verify nothing leaks between inventories.
3. **Workshop:** make a separate Workshop inventory with screws/wood/brackets; exercise very low/zero stock and different labels. Do not assume unit conversions.
4. **Plans:** create a two-ingredient recipe and a multi-material build/kit; edit requirements, duplicate one requirement, test unknown stock and incompatible units; verify Ready/Almost/Needs supplies/Unknown and exact shortages. Verify preview does not consume stock.
5. **Plan shopping:** add shortages deliberately to a chosen list, verify quantity, free-text entries and linked-item behavior; confirm check-off alone never restocks.
6. **Stress/UX:** narrow portrait, landscape, large text, keyboard, navigation, app close/restart, airplane mode, invalid/very long input, accidental taps. Observe clutter and redundant steps.
7. **Backup:** export disposable records through Android file picker; inspect unencrypted JSON privately; alter records; cancel restore and check no change; then intentionally restore, verify original values; test invalid file rejection and restart.
8. **Upgrade, gated:** **only if** installed APK signer is independently identified and candidate identity/receipt verified, do a matching-key in-place install without uninstall, and verify all sample records survive. Otherwise mark BLOCKED and preserve existing data.
9. **Final review:** judge each feature **KEEP / FIX / CHANGE / CUT / DEFER**, record severity, screenshots (no secrets), device info, build receipt and whether the app feels genuinely easier than current alternatives.

## Defect and change triage
- **P0 BLOCKER:** data loss, unsafe restore, unintended stock changes, privacy exposure, corrupt migration, incompatible forced upgrade or app unusable.
- **P1 BEFORE BETA:** wrong quantities/readiness, broken basic workflows, clipped crucial controls, severe accessibility or frequent crashes.
- **P2 FIX IF WORTH IT:** excessive taps, unclear copy, layout nuisance, slow repetitive flow, minor visual polish.
- **P3 PARK:** low-demand cosmetics, speculative complexity, enterprise/cloud/advanced extras.

For each observation capture: scenario, exact build/receipt, expected vs actual, reproduction steps, impact, screenshot if safe, priority, selected action (keep/fix/change/cut/defer), GitHub issue/PR, and **retest result**. A defect isn't closed just because code merged.

## Go/no-go
**GO** only when P0/P1 issues are resolved and retested, backup/restore and in-place update acceptance are demonstrated (or incompatible legacy install is explicitly documented and a separately safe baseline is used), the approved feature set has passing automated checks and real-device acceptance, and privacy/release review is complete. Otherwise **NO-GO / continue candidate development**.

## GitHub record
- Living source of truth: `docs/CONTINUE_HERE.md` and `docs/ROADMAP.md`.
- Owner findings: use a dedicated major-playtest report and individual actionable issues, not massive unstructured comments.
- [Physical backup/restore issue](https://github.com/EdenP-Development/Eden-Inventory/issues/5)
- [Stable signing and safe upgrade issue](https://github.com/EdenP-Development/Eden-Inventory/issues/7)
