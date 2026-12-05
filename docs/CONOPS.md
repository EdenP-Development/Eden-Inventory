# Eden Inventory — Concept of Operations (CONOPS)
Version: 0.1 draft | 2026-12-01 | Living document, not a locked specification

## Mission
Give individuals, families and small teams a straightforward, local-first way to know **what they have**, **what they need**, and **what they can make/do** with available supplies. Use the minimum effort needed for each user's situation. A shopping checklist must remain useful without inventory setup; a business inventory should never feel like a grocery-only app.

## Operating environments and actors
- **Casual shopper:** creates and checks off an ad hoc list with zero catalog setup.
- **Household organizer:** maintains independently named stores (pantry, essentials, garage), low-stock levels and recurring purchase needs.
- **Maker/contractor:** tracks lumber, parts and materials; plans builds against available quantities.
- **Small business (future):** tracks stock, equipment, kits and purchases across local devices with restricted roles and auditability.
- **Manager (future):** obtains exportable purchasing and inventory reports.

## Representative operations
1. **Quick errand:** open Shopping, add milk/bread/eggs, check off purchases offline. No inventory record required and check-off does not alter stock.
2. **Household replenishment:** record packages, threshold and optional reorder interval; see clearly explained low-stock/due reminders; add selected items to shopping; confirm restocked quantities.
3. **Meal planning:** save a plan with required item quantities (e.g. grilled cheese). Compare selected inventory: Ready / Almost / Needs supplies / Unknown, with exact gaps and number of complete portions possible where valid. Add missing quantities to shopping. Cooking never silently consumes stock.
4. **Workshop build:** save a wooden shelf plan requiring lumber, brackets and screws. Same availability engine, workshop-specific labels/units, optional build-confirmed consumption later.
5. **Multiple inventories:** separately named household, garage, business cage or workshop inventories. Switch explicitly; never merge stock silently.
6. **Business purchasing (future):** authorized staff locate stock, request supplies and export controlled reports from business-owned data; multi-user sync needs engineered conflict handling.

## Information flow
User entry -> validated local records -> stock/readiness calculations -> shopping/purchase actions -> explicit user confirmation -> optional export/backup. Remote service and mandatory login are not prerequisites for personal core workflows. Data must not be exposed simply because the device is on a local network.

## Conditions, limitations and safeguards
- Offline quantities reflect manual updates, **not automatic consumption detection**. Unknown quantities stay Unknown.
- Prices and recurrence produce *estimates*, distinct from actual recorded purchases. No account/bank integration planned.
- Readiness is quantity-aware and unit-aware; incompatible units cannot be guessed. Color is paired with labels/text.
- User chooses optional features; Household/Business/Custom templates set defaults and terminology, not locked editions.
- On-device storage alone is not security certification. Business shared data, permissions, encryption, backup, recovery and audit require separate validation.
- Initial scope excludes regulated patient records, payment processing, online ordering and comprehensive ERP.

## Success measures (proposed; evaluate during usability tests)
- First-use quick three-item shopping list without account or inventory configuration.
- Add an inventory item with only a name; quantity/threshold optional.
- Identify shortages with correct units; avoid false Ready for untracked items.
- Keep lists and inventory after restart and non-destructive upgrades, with verified restore before real reliance.
- Small-screen operation, accessible targets and understandable terminology.
- Business workflow uses neutral/workshop terminology without changing the underlying data model.

## Operational stages
- **Prototype:** individual local Android device; manual entry, inventory and shopping.
- **Full personal candidate:** robust item edits and named lists, recovery, saved recipes/builds/kits, unit-aware readiness and explicit shortage-to-shopping actions. Build in small verified slices before a coordinated multi-session owner playtest; fix or cut on evidence before Beta 1.
- **Extended personal:** reminders, reusable templates, photos, spending summaries and optional scans.
- **Business evaluation:** separately validated local sharing, roles, exports, audit, concurrent edits and support obligations.

## Current owner playtest strategy (2026-12-05)
Build out a useful, broader personal candidate before one coordinated major owner playtest, then triage findings to keep/fix/change/cut/defer. Continue incremental CI checks and preservation-safe migrations while building. See [Major Playtest Campaign](MAJOR_PLAYTEST_CAMPAIGN.md). This is not authorization to bypass physical backup, signing, upgrade or privacy acceptance gates.

## Reference and change policy
[App Bible](APP_BIBLE.md) governs concepts; [Roadmap](ROADMAP.md) tracks priorities and evidence; [handoff](CONTINUE_HERE.md) reflects actual source/test status. Material changes should be updated here, not written as invented completion. Follow Eden Development Standards and the Ten Principles of Eden.
