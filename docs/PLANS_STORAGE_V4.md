# Eden Inventory Plans — SQLite v4 storage slice

**Status:** stacked with a proposed JSON v2 export/restore update. No Plans screen is exposed yet; both PRs require green CI before merge.

## Why this migration is separate
The existing Android database is schema v3, and the shipping JSON export format is v1. A new feature must not expose user-created Plans before backup/restore can faithfully preserve them.

This slice adds two tables in a **non-destructive v3→v4 migration**: `plans` and `plan_requirements`. Existing inventories, stock counts and shopping data are not rebuilt. New v4 installations get the same tables.

- Plans belong to one inventory, with a name and `recipe`, `build`, `kit`, or general `plan` kind.
- Requirements have a stable ID, a name, positive amount and normalized unit label. They may optionally refer to an item by its stable ID, but only within the plan's inventory.
- If linked stock is deleted, the requirement remains with its name and amount; its item link becomes `NULL`, so future readiness must report **Unknown** instead of pretending the stock is zero.
- Deleting a plan deletes its own requirements; it must not delete inventory items or shopping lists.
- No implicit unit conversions; require explicit compatibility before displaying Ready.

## Critical follow-on before allowing real Plans
1. Add JSON export format v2 that includes both tables and preserves IDs/links, and restore format v1 compatibility (legacy snapshots restore with no plans). **Implemented in dependent branch, pending Android CI verification.**
2. Add atomic v2 restore validation and bad-input/no-loss migration tests. **Added in dependent branch, pending CI.**
3. Add save/edit/delete Plans UI and tests only **after** JSON round-trip coverage is green.
4. Connect unit-aware availability, explain missing/incompatible units, and add shortages to shopping **on explicit request**.
5. Run actual device backup/restore and upgrade checks as part of the major owner playtest.

The original phone installation remains untouched. This is source-level work, not Beta approval. See [Major Playtest Campaign](MAJOR_PLAYTEST_CAMPAIGN.md) once that planning PR merges.
