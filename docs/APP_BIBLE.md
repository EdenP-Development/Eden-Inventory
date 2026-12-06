# Eden Inventory — App Bible
Version: 0.1 draft | 2026-12-01 | Product identity and design rules, revisable

## Identity
**Product:** Eden Inventory
**Family:** Eden Practical Solutions (EPS)
**Promise:** Organize what you have and what you need, without making inventory management another job.
**Tone:** Clear, practical, dependable, approachable. No artificial enterprise language or grocery-only branding.
**Not:** A mandatory cloud platform, full enterprise ERP, automatic stock detector, budgeting/banking app or meal-plan-only service.

## Foundational design principles
1. **Do the job first:** create a list or item immediately; advanced setup optional.
2. **One foundation, many uses:** household and business are contextual templates, not separate applications or siloed schemas.
3. **Progressive disclosure:** expose additional fields and tools only when useful; avoid intimidating pages.
4. **Local-first ownership:** no mandatory account or internet for core personal tasks; provide understandable recovery/export.
5. **No fictional certainty:** manual stock may be stale; show unknown or estimated clearly.
6. **Explicit actions:** checking a purchase or viewing a recipe never secretly changes stock.
7. **Reliability beats decoration:** accessibility, save preservation, understandable math and responsive screens are essential.
8. **Modular for actual reuse:** use tested Eden toolkit patterns proportionately; don't force identical app UIs.

## Information architecture
- **Home:** lightweight attention/shortcuts; don't require it for quick entry.
- **Inventory:** multiple named inventories, categories/locations, items, count and thresholds.
- **Shopping:** independent quick entries, later multiple lists/templates, procurement semantics according to workspace.
- **Plans (future visible feature):** generic required-material plan, displayed as Recipe, Build, Kit or Plan according to workspace.
- **More/Settings:** optional analytics, import/export, personalization and advanced configurations. Avoid a settings maze.

## Domain language and models (provisional)
- **Workspace/Inventory:** user-named collection with optional template (Household, Business, Custom) and distinct locations/categories. Template can change.
- **Item:** persistent ID, name, optional unit, counted stock, threshold, picture, preferred link, purchase cost, interval and tags. Never use name as identity.
- **List:** persistent ID, name, entries with quantity/unit, checked state and optional linked item ID; free-text first-class.
- **Plan:** persistent ID, name, output/servings/quantity, required materials (item ID, quantity/unit), optional steps and alternatives.
- **Assessment:** Ready / Almost / Needs supplies / Unknown, plus exact shortages and maximum possible complete outputs only when data validates.
- **Transaction (later):** explicit restock/use/purchase history with date and quantities, to support undo, actual costs and audits.
- Keep money types and unit conversions precise; don't mix a pack with an individual item or board feet with inches by guessing.

## Template behavior
- **Household:** pantry, essentials, garage; labels Shopping, Recipes, Meal Prep.
- **Business:** supplies, equipment, materials; labels Purchase List, Build/Kit, Stock.
- **Custom:** minimal categories and user-chosen labels.
Templates populate suggestions or defaults; the same user can have multiple templates, and switching doesn't delete or rewrite data.

## Visual and interaction identity
- Follow EPS attribution and approved branding when it applies; do not assume an app icon/logo already exists.
- Readable light/dark contrast, large touch targets, minimal forced scrolling, clear navigation, visual feedback and reduced-motion respect.
- Green/yellow/red may supplement plan readiness but **labels and shortages are mandatory**; Unknown is a fourth explicit status.
- Friendly empty states and optional examples; no mandatory tutorials, noisy animations or deceptive notifications.
- No pressure to track every household item or business object.

## User safety and data requirements
- Validate and bound names, numeric amounts, unit combinations and imports.
- Stable identifiers, versioned schema, defined migrations, non-destructive upgrades, backup + restore and user-directed export before a trustworthy beta.
- Scope media permissions; never fetch or upload without explicit design and consent.
- Business use expands access, sync and confidentiality risk; a business feature is not 'secure' without threat modeling, tests and operations.
- Avoid regulated health/patient data initially. Product-specific privacy, legal, licensing and release acceptance remain independent.

## Features: current vs envisioned
**Source committed (not build-verified):** native Android Activity, minimal local SQLite with inventories/items/single shopping list, stock adjustment/low flag, basic plan availability engine and unit tests.
**Early targets:** valid build/tests and mobile QA; reliable inventory editing; multiple named shopping lists, linkage and explicit restock; plans available in UI, correct units.
**Later candidates:** reusable lists, weekly/two-week meal prep, recurrences, purchase history and estimates, photos, QR/barcodes, controlled sharing, reports and business roles.

## Decision ledger
- **Agreed direction:** cross-domain inventory, templates that don't constrain, shopping independent from catalog, local-first, configurable optional complexity.
- **Provisional:** Android-first implementation; selected debug package; SQLiteOpenHelper vs Room; navigation styling; exact unit system; Plan status classification rules; monetization.
- **Not authorized/verified:** publication, signing, business security claims, HIPAA support, cross-device sync, release APK or completed quality gates.

This document stays concise. Use the CONOPS for actual scenarios, Roadmap for order and verification, and product handoff for current reality.

## Project planning direction — owner input 2026-12-05
Owner wants Plans to support practical home/workshop projects, explicitly including a backyard chicken fence/run: saved dimensions and measurements, material requirements, inventory comparison, estimated prices and simple project budgeting. Use this as a representative acceptance scenario, not a separate app or mandatory project-management mode. Stage after saved-plan persistence/recovery: optional project notes and measurements (explicit units), manually entered material prices with exact integer minor-unit money arithmetic, estimated total and remaining purchase costs, optional budget and clearly labeled variance, explicit shortage-to-shopping actions. Later optional geometry helpers may calculate perimeter/area and suggested quantities with visible assumptions, compatible units, waste and rounding; estimates are not construction specifications. Preserve stock until explicit confirmed actions. No banking integration, automatic price scraping, cloud dependency or large project-management framework. Scope/sequence provisional; no implementation or release claim.

### Flexible project composition — owner clarification 2026-12-05
Projects must be fluid and support simple, complex, irregular and unique builds (owner explicitly notes chicken run will not be rectangular). Start with a named workspace and optional sections, tasks, measurements with explicit units, materials, notes/references and budget estimates. Templates and calculators are optional helpers, never fixed schemas or mandatory workflows. Support arbitrary measured segments and manually entered quantities first; optional later geometry helpers may support irregular boundaries, openings, existing structures, shared endpoints and different materials by section. Do not infer area from perimeter alone, double-count shared materials, guess incompatible units or silently consume stock. Aggregate explicitly selected requirements across sections and reconcile against inventory once to avoid double allocation. Allow overrides with clear provenance and visible assumptions. Consider optional photos/sketches, milestones and actual expenditure after core persistence and recovery; no CAD engine or universal formula builder required for the initial slice. Cost estimates must distinguish unknown prices, total material value, remaining purchase estimate and actual expenditure. This is owner-directed design scope; implementation remains staged and unverified.

### Optional material sourcing and scaled project sketches — owner clarification 2026-12-05
Each material may carry a manually entered supplier/store name (including in-person purchases), product URL, SKU/specifications and price estimate; all optional, independent of inventory linkage, with alternative suppliers a later candidate. No retailer scraping, mandatory accounts or purchase automation. Open user-entered URLs only on explicit action, validate HTTP(S), keep references local and include them in versioned recovery. Optional project sketch tool should feel like digital graph paper: adjustable grid spacing with explicit measurement units, pan/zoom, optional snap, line segments and simple irregular closed boundaries, editable labels and measured lengths. User-entered measurements can override sketch estimates with clear provenance. Validate simple polygon geometry before reporting area; open boundaries have length only; avoid double-counting shared edges or existing structures. Sketches are planning aids, not construction specifications. Start with one lightweight local sketch per project, expand only as usage warrants. Materials and purchase estimates must remain usable without a sketch; transfer computed quantities only by explicit confirmation. Preserve original plan/inventory records and backup compatibility. These are planned capabilities, not implemented acceptance claims.

### Reusable personal library — owner direction 2026-12-05
Reduce repetitive entry across inventory, shopping and projects with optional local saved suppliers, product links, reusable item/material/food names, keywords, aliases, units and specifications. Build on existing records and explicit favorites/reusable references, with local prefix/substring suggestions and recent/frequent entries; allow free-text creation, edit and removal, and optional prefilling of prior values. No mandatory library setup, cloud catalog or AI needed. Distinguish a reusable catalog reference from a stock record, supplier reference and project requirement; do not silently merge inventories or overwrite user data when a suggestion is selected. Prior prices are dated estimates, not live quotes. Preserve stable IDs and include durable library records in backup/recovery. Product direction proposed for owner review: keep Eden Inventory focused on stock, shopping and lightweight material-driven projects; evaluate a separate dedicated project-management app later if real use establishes demand. Share proven concepts/modules only where justified; no rename, new repository, app split or cross-app sync authorized yet.
