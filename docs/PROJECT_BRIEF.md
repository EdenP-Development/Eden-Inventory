# Eden Inventory — Project Brief
Status: Discovery / pre-implementation
Date: 2026-12-01

## Purpose
A simple, local-first Android-oriented tool for tracking supplies, shopping, and determining what can be made from available stock. Household and business users share the same core experience, with optional workspace templates and progressive disclosure. Not a full ERP, grocery service, or recipe-only application.

## Example workflows
- Create a quick milk/bread/eggs shopping list without first creating inventory records.
- Track diapers, food, wipers and household essentials with quantities, purchase intervals, links and rough spending estimates.
- Save a meal recipe and compare ingredient needs against a selected pantry inventory.
- Save a woodworking plan and compare lumber, screws and brackets against a workshop inventory.
- Maintain separately named inventories such as Household, Garage, Woodshop and Business Cage.

## Core concepts
- Inventory/workspace: user-named stock collection, category and optional starter template (Household, Business, Custom). Templates set defaults, not permanent restrictions; new inventories can be added at any time.
- Item: stable ID, name, unit and optional quantity, threshold, location, picture, price, link, notes and schedule.
- Shopping list: standalone free-text entries or linked items; reusable lists; manual check-off; separate explicit stock restock action.
- Plan: generic reusable bill of materials with user-facing labels Recipe, Build, Kit or Plan depending on workspace; requires item quantities, optional output/yield and notes.
- Availability: Ready, Almost, Needs supplies, Unknown. Use labels + optional colors, exact shortages and quantity-aware calculations. Untracked is not automatically zero.
- Purchase/spending: transparent estimates separated from recorded purchases.

## Experience rules
- First use should permit 'Make a shopping list', 'Track inventory' or a blank start. No mandatory login or cloud.
- Fast add with name only. More fields appear when requested; accessibility and clarity matter more than number of options.
- Templates adjust categories, example labels and selected screens; never fork data format or trap a user in a personal/business edition.
- No automatic stock deduction from recipe selection or checked shopping item without confirmation.
- Multiple inventories do not mix stock silently. Explicit inventory selection for plan calculations.
- Plan units and conversions must be correct or return Unknown; never guess.
- Local-only does not by itself prove secure business operations.

## Engineering constraints and references
Follow central hub [new-project starter](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/templates/NEW_PROJECT_STARTER.md), [development toolkit](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/DEVELOPMENT_TOOLKIT.md), [brand standard](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/BRAND_IDENTITY.md), and [Inventory discovery history](https://github.com/EdenP-Development/Eden-Development-Standards/blob/main/ideas/EDEN_INVENTORY_BRIEF.md). Web starter is not transactional native storage; evaluate Android Kotlin/Compose with Room, a versioned schema, reliable backup/restore and tests before implementation. Privacy, signing, distribution, CI and release acceptance remain pending.

## Proposed first usable slice
1. Offline creation of two named inventories and item quick-add/search.
2. Standalone shopping list with checking and persistence.
3. Link optional shopping entries to items and confirm restock explicitly.
4. Save one simple Plan and show whether its required stock is sufficient, with exact shortages and Unknown where necessary.
5. Basic tests for quantity math, persistence and inaccessible/invalid units.

Later: meal calendar, advanced budget estimates, QR/barcodes, photos, local network sharing, staff roles, audit trails and business reporting. These are candidates, not promises.
