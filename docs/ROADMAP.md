# Eden Inventory — Living Development Roadmap
Version: 0.2 | 2026-12-05 | Full-candidate buildout and coordinated owner playtest; no promised dates

## Milestone rule
Build the smallest reviewable slice, verify it, protect its data, and progress toward a broader personal candidate for one coordinated major owner playtest. The campaign may span multiple sessions; safety/regression tests still run continuously. 'Committed' is not 'tested' or 'released'. Keep the roadmap in this repo, product handoff as the execution record, and hub records for material cross-portfolio changes.

| Stage | Goal | Entry / exit evidence | Status |
| --- | --- | --- | --- |
| INV-00 | Direction, repo transfer and product brief | Repo under EdenP organization; brief and handoff linked | **Documented** |
| INV-01 | Native foundation: offline inventory and simple shopping | Source, schema, UI and tests committed; Gradle build, unit tests, emulator behavior verified | **CI build, JVM checks and emulator instrumentation passed (PR #1); physical QA pending** |
| INV-02 | Correctness/usability baseline | Passing CI and Android integration tests, app cold/warm start, offline restart persistence, long/narrow screen and touch review; item edits, meaningful errors and basic migration checks | **Automated build/emulator gates passed; manual UI and persistence review pending** |
| INV-03 | Lists and shopping link | Multiple named lists; free-text items, quantities, reusable essentials lists, inventory suggestions, explicit confirmed restock, undo and tests | **Source implemented; emulator database checks passed; physical usability pending** |
| INV-04 | Plans / availability | Save/edit recipe, build or kit; exact requirements and compatible units; Ready/Almost/Needs supplies/Unknown; shortages and purchase list; tests | **Next build-out priority — underlying calculation engine exists; persistence/UI not yet accepted** |
| INV-05 | Personal data reliability beta candidate | Export, independently tested restore, upgrade preservation, recovery UX, accessibility, real-device QA, privacy/release review | **Automated JSON recovery, same-key emulator upgrade and APK identity verification passed (PRs #13/#15/#18); owner-device file-picker recovery, stable signing and upgrade acceptance pending** |
| INV-06 | Useful optional personal tools | Practical labels/search and entry efficiency before campaign if they earn their space; notifications, cost history, photos and full meal calendar are deferred until feedback | **Selective pre-campaign polish; extras deferred** |
| INV-07 | Fast entry and advanced tools | QR/barcode lookup, location/category filters, plan variants, stock history and helpful reports | **Candidate** |
| INV-B1 | Business feasibility pilot | Interview/test 1–2 real workflows, neutral templates, access and local-network design, threat model, concurrency and support costs | **Discovery only** |
| INV-B2 | Business-ready edition/capabilities | Local multi-device sync with conflict resolution, roles, auditable changes, encrypted backup, export/report verification and operational support | **Not committed** |

## Updated release strategy (2026-12-05)
**Owner direction:** build a much fuller personal Eden Inventory before one coordinated major owner playtest, then use those results to keep, fix, redesign, cut or defer. This **replaces** the earlier near-term small Beta 1 acceptance push; the personal Beta 1 gate moves **after** the campaign and the fix/retest cycle. Implementation remains in small reviewable PRs with continuing automated testing and safe migrations.

Execute FC-01 through FC-07 described in [Major Playtest Campaign](MAJOR_PLAYTEST_CAMPAIGN.md); prioritize INV-04 Plans and shortage integration next, then focused usability/recovery readiness and consolidated candidate packaging. The campaign can involve multiple sessions, reboots and a separately gated same-signature upgrade. Do not gamble existing saved records for a single big test. Physical proof remains mandatory prior to Beta 1.

## Legacy foundation backlog (retain for traceability)
1. Inspect GitHub Actions for the current head; make compile/test green before functionality claims (combined commit status alone cannot prove Actions success).
2. Review Android build tooling and pinned versions; fix any incompatibilities without destructive data changes.
3. Run/emulate initial app; test switching inventories and named shopping lists, adding stock, low alerts, rotation, large font and offline restart.
4. Add edit/remove workflows with confirmations and avoid silently clamping errors; clarify quantity units.
5. Execute export/restore Android integration tests and a manual file-picker round-trip; confirm invalid input and write failures leave the existing database untouched before any beta relies on records.
6. Record screenshots, exact tests, known limitations and next checkpoint in CONTINUE_HERE.md.

## Acceptance scenarios that cross milestones
- First-use three-item shopping list without inventory, network or account.
- Two inventories don't leak quantities; switch and restart preserve selection/data.
- Bread/cheese recipe can explain missing quantities and unknown records; workshop build uses the same engine.
- Check-off does not consume/restock stock without confirmation.
- Version upgrade and backup restore preserve records; invalid data rejected safely.
- Business template uses neutral labels and doesn't imply enterprise access/security before those features exist.

## Deferred deliberately
Online price scraping and purchasing, automatic consumption detection, financial account connections, mandatory cloud sync, complex ERP, regulated clinical records and speculative cross-product framework work.

## Links
- [Current handoff](CONTINUE_HERE.md)
- [CONOPS](CONOPS.md)
- [App Bible](APP_BIBLE.md)
- [Project Brief](PROJECT_BRIEF.md)
- [Central Eden standards](https://github.com/EdenP-Development/Eden-Development-Standards)
