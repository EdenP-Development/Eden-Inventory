# Eden Inventory — First physical-device smoke test

This is for **internal debug testing only**. The app is not a released beta. Use fake data. Do not store any irreplaceable inventory records during first device QA.

## Build provenance
- PR #1 verified and merged 2026-12-02.
- Verified merged UI baseline: [PR #14](https://github.com/EdenP-Development/Eden-Inventory/pull/14) (compact **Data & backup** menu), [Actions run 47298698851](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47298698851) passed both Android build and emulator jobs. Its source-linked debug artifact is [15822413611](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47298698851/artifacts/15822413611), retained through 2026-12-18. **This artifact is NOT an approved upgrade to the app already on your phone**; verify signing continuity before any install.
- The older first-device reference ([Actions run 47203178091](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47203178091), artifact [15773472928](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47203178091/artifacts/15773472928)) is historical, not the latest verified code.
- PRs #8–#13 added signer fingerprints, receipt-comparison checks, an opt-in stable-signing workflow and an emulator same-key in-place upgrade rehearsal. The protected internal-signing workflow has passed two consecutive signed builds (100001 and 100002); read [INTERNAL_APK_SIGNING.md](INTERNAL_APK_SIGNING.md).
- For a **fresh disposable device only**, use stable signed build [100001](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47584240692/artifacts/15959802476), then upgrade to [100002](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47584533945/artifacts/15959123349) after creating fake records. Retain both archives and inspect their receipts. These are the accepted signing pair; physical and independent owner key recovery checks remain pending. Do **not** replace, uninstall, or clear the existing phone app merely to use a newer artifact.
- After the provenance workflow passes, the `eden-inventory-debug-apk` artifact also contains `apk-receipt.txt`, recording package ID, version, build commit, APK SHA-256 and signature verification. Check that the receipt's SHA-256 matches the **extracted APK file** (not the outer GitHub ZIP), and record its commit SHA before installing.
- The receipt proves identity/integrity at build time. It does **not** prove manual usability, restore behavior on a physical device, or release readiness.
- **Do not uninstall the existing test app to force a newer APK to install.** Different GitHub CI runs may use different debug-signing certificates, in which case Android blocks in-place upgrades. Keep current test data intact; record the APK receipt and report an install signature mismatch instead. See [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7).
- For APKs built after signer-fingerprint verification lands, compare `sha256_signer_certificate` between the **installed build's receipt** and the new build's receipt. The values must match for Android to accept a signing-compatible update. A matching certificate alone does not prove that an upgrade preserves records; verify data again after install.
- Do not confuse this debug APK with a signed release build. If Android refuses installation, record the message and do not turn off protections to force it.

## Test with invented data
1. Launch with airplane mode on; verify initial **My Inventory** and **Shopping List** appear.
2. Add `Milk` (quantity 2, minimum 1). Increment, decrement, edit, and check low-stock status at 1.
3. Create a second inventory `Workshop` and add `Screws` (quantity 20, minimum 5); verify inventories stay separate.
4. Add a free-text shopping entry `Bread` amount 2. Check/uncheck and remove it.
5. Add stock item `Screws` to the shopping list, amount 3; mark checked. Confirm that stock remains 20 until **Restock inventory** is separately confirmed, then becomes 23. Confirm there is no second restock action.
6. Create a named shopping list `Weekly Essentials`; add 2 entries. Reuse it with a new name and verify copied checkmarks reset, original remains unchanged, and amounts match.
7. Rotate screen and test smaller/narrow screen widths and large text accessibility settings. Note clipped controls or unwanted scrolling.
8. Force-close and relaunch while offline. Confirm stored inventory quantities, entries, and names persist (active tab/list selection may reset).

## Export and restore (disposable records only)
9. Tap **Data & backup** → **Export data**, confirm the unencrypted-data warning, select a safe local folder, and confirm a JSON file is written.
10. Open the file in a text viewer and confirm it includes inventory and shopping names. It is **unencrypted**; do not share files containing real data.
11. Add a temporary item and take note of the current data. Choose **Data & backup** → **Restore data**, select the exported JSON, check preview counts, and cancel first. Confirm cancellation did not change anything.
12. Repeat restore and approve **Replace everything**. Confirm temporary changes disappear and exported entries/quantities return.
13. Try a deliberately invalid JSON file (e.g. `{}`) and confirm restore refuses it without changing saved data.
14. Relaunch and check the restored data again.

## Record findings
- Device model / Android version / screen size:
- Build run and commit SHA:
- Screenshots or description of unexpected layouts:
- Any crashes, missing data, overflow, or confusing text:
- Export/restore success and location of backup:
- Offline restart and rotation success:
- Outcome: **PASS / BLOCKED / FAIL** for each numbered scenario.

**Stop conditions:** Any record loss, unconfirmed stock change, crash in restore, or inability to open export must block broader beta use. Do not upload a real-data backup file to an issue tracker.

## Short owner acceptance path — INV-B1-04
- Preserve any existing legacy install. If present, export its data first and do not remove it merely to test the new signer. Prefer a spare device or separate Android user profile if supported (a separate profile may still share the installed package/signature, so do not assume isolation permits a different signer).
- On a fresh disposable device, establish build 100001, perform steps 1–8, export fake data, then install 100002 in place. Check names, quantities, shopping state and offline restart before testing restore steps 9–14.
- Report device, whether update installed normally, whether data survived, and whether export/restore/cancel/invalid JSON passed. No need for a detailed report unless something fails. Owner key recovery and archive retention are separate checks.
