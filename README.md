# Eden Inventory

An adaptable, local-first inventory and shopping-list application concept from Eden Practical Solutions.

Track supplies and quantities, make quick shopping lists, and eventually compare saved **plans** (recipes, woodworking builds or supply kits) against what is on hand. One flexible foundation for household, workshop and small-business use, with optional templates rather than fixed editions.

**Status (2026-12-05):** Android inventory, shopping lists, SQLite migrations, JSON export/restore, and same-key emulator upgrade regression checks are implemented. PR #18 merged after [successful Android CI](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47495983132), adding independent candidate APK verification to the read-only installed APK preflight. Stable internal signing, physical phone upgrade and file-picker backup/restore acceptance remain pending. Beta 1 is not approved.

- [Android foundation and test workflow](.github/workflows/android.yml)
- [Concept of Operations (CONOPS)](docs/CONOPS.md)
- [App Bible](docs/APP_BIBLE.md)
- [Living development roadmap](docs/ROADMAP.md)
- [Project brief and proposed first usable slice](docs/PROJECT_BRIEF.md)
- [Current development handoff](docs/CONTINUE_HERE.md)
- [Eden Development Standards hub](https://github.com/EdenP-Development/Eden-Development-Standards)
- [Original Inventory brainstorming and research](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/ideas/EDEN_INVENTORY_BRIEF.md)

JSON export and replace-all restore are source-implemented with input validation and transactional rollback, with automated Android emulator tests passing, but **not manually or physically device verified**. Do not rely on them as a proven recovery solution yet.

## Developer checks

- `python3 scripts/verify_shopping_migration.py` — SQL migration rehearsal (does not use Android SQLiteOpenHelper).
- `python3 scripts/verify_list_reuse.py` — shopping-list copy isolation.
- `bash scripts/verify_core_kotlin.sh` — compiles and exercises portable Kotlin stock/plan rules (requires Java + `kotlinc` on PATH).
- Android build and instrumented tests: see [GitHub Actions](https://github.com/EdenP-Development/Eden-Inventory/actions), including the successful PR #18 run linked above.

Passing portable checks is not an APK acceptance or release gate.

Design direction: useful first, simple to operate, no mandatory account, and responsible local data handling. Business-grade security and shared multi-device inventory require separate engineering and acceptance.
