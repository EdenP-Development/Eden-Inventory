# Eden Inventory — Handoff
Updated: 2026-12-01

## Status
Repository ownership verified at `EdenP-Development/Eden-Inventory` (public, main). INV-01 implementation source committed directly on main: Android Gradle scaffold; native Activity for switching/creating inventories, adding items, adjusting quantities, low-stock indicators, independently adding/checking/removing shopping entries; SQLite schema v1 with foreign keys and no drop-on-upgrade; generic plan availability calculator and seven JUnit tests; push/PR GitHub Actions build + test workflow. No successful Gradle build, emulator, physical-device QA, backup/restore, plan UI, or release established yet. No APK delivered. Do not infer a completed Android toolchain or chosen license.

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

## INV-02 incremental implementation — 2026-12-01
- Stock adjustments now reject underflow/overflow rather than silently clamping to zero. Database adjustment uses transaction plus conditional row update.
- Added pure QuantityRules helper and six JUnit test cases covering stock arithmetic and low-stock threshold behavior.
- Added item edit and delete operations; delete requires confirmation. Item editor allows name, quantity and minimum updates.
- **Verification pending:** GitHub combined commit status returned no statuses; Actions run results could not be confirmed. No Android SDK or Gradle executable available in local tool environment, so no actual APK build or emulator test has been performed. UI layout, physical taps, database upgrade/restoration and accessibility are unverified. Do not report tests passing.
- Current UI uses basic Android views and can become cramped with long labels / small screen widths; prioritize layout pass after build is green.

## Planning checkpoint
2026-12-01: living CONOPS, App Bible and roadmap added in this repository. They document agreed direction, provisional choices and staged development; do not override verified source state or imply tests passed.

## Next execution
First inspect actual GitHub Actions results and repair any build/test failure; statuses alone are insufficient. Verify UI on emulator, including small-screen scrolling, rotation, item increments/decrements, and offline persistence. Then add named shopping lists, editing and item-to-list links, followed by plan UI. Establish migration tests and user-exportable backup before upgrades or personal-data reliance. SQLiteOpenHelper is a minimal starting implementation; reassess Room when schema/queries grow. Do not copy the web starter as production Android storage. Preserve owner choices and future upgrades.

## Outstanding
Provisional debug application ID is `com.edenpractical.inventory`; it is not a final signing/release identity. License, release signing, final design, installation/distribution, business security model, on-device backup, and physical QA are not selected/verified. Android backup is disabled until an explicit recovery/export path exists; local app removal can lose data. Schema v1 has no migration yet; never ship destructive migrations. No publication authorized.
