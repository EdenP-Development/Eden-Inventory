# Eden Inventory — Living Development Roadmap
Version: 0.1 | 2026-12-01 | Planning priorities, no promised dates

## Milestone rule
Build the smallest working slice, verify it, protect its data, then expand only when usage proves valuable. 'Committed' is not 'tested' or 'released'. Keep the roadmap in this repo, product handoff as the execution record, and hub records for material cross-portfolio changes.

| Stage | Goal | Entry / exit evidence | Status |
| --- | --- | --- | --- |
| INV-00 | Direction, repo transfer and product brief | Repo under EdenP organization; brief and handoff linked | **Documented** |
| INV-01 | Native foundation: offline inventory and simple shopping | Source, schema, UI and tests committed; Gradle build, unit tests, emulator behavior verified | **CI build, JVM checks and emulator instrumentation passed (PR #1); physical QA pending** |
| INV-02 | Correctness/usability baseline | Passing CI and Android integration tests, app cold/warm start, offline restart persistence, long/narrow screen and touch review; item edits, meaningful errors and basic migration checks | **Automated build/emulator gates passed; manual UI and persistence review pending** |
| INV-03 | Lists and shopping link | Multiple named lists; free-text items, quantities, reusable essentials lists, inventory suggestions, explicit confirmed restock, undo and tests | **Source implemented; emulator database checks passed; physical usability pending** |
| INV-04 | Plans / availability | Save/edit recipe, build or kit; exact requirements and compatible units; Ready/Almost/Needs supplies/Unknown; shortages and purchase list; tests | **Planned** |
| INV-05 | Personal data reliability beta candidate | Export, independently tested restore, upgrade preservation, recovery UX, accessibility, real-device QA, privacy/release review | **Automated JSON recovery, same-key emulator upgrade and APK identity verification passed (PRs #13/#15/#18); owner-device file-picker recovery, stable signing and upgrade acceptance pending** |
| INV-04G | Practical project planning | Optional sections, arbitrary measured segments and custom requirements, notes, manually priced materials, inventory-adjusted purchase estimate and simple project budget; irregular chicken-run reference scenario; recovery, no double allocation and exact money tests | **Candidate — owner direction recorded** |
| INV-04H | Optional sourcing and visual planning | Manual supplier/store and product references; optional scaled graph-paper sketch with irregular segments, measurements and explicit quantity transfer; local persistence and recovery tests | **Candidate — owner direction recorded** |
| INV-04I | Reusable personal library and fast entry | Local saved suppliers, item names/aliases, product references, recent/favorite suggestions and optional prefills; no automatic stock merges; persistence and recovery coverage | **Candidate — owner direction recorded** |
| INV-06 | Useful optional personal tools | Purchase intervals/notifications, price records/clearly labeled cost estimates, photos, reusable 7/14-day meal planning as earned by feedback | **Candidate** |
| INV-07 | Fast entry and advanced tools | QR/barcode lookup, location/category filters, plan variants, stock history and helpful reports | **Candidate** |
| INV-B1 | Business feasibility pilot | Interview/test 1–2 real workflows, neutral templates, access and local-network design, threat model, concurrency and support costs | **Discovery only** |
| INV-B2 | Business-ready edition/capabilities | Local multi-device sync with conflict resolution, roles, auditable changes, encrypted backup, export/report verification and operational support | **Not committed** |

## Immediate INV-01/02 backlog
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
