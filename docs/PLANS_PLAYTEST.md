# INV-04F — Integrated Plans internal playtest

Status: checklist only; no signed candidate or physical acceptance yet. Use invented data and the existing stable signer. Preserve legacy installations; never uninstall to bypass signature mismatch. See FIRST_DEVICE_SMOKE_TEST.md and INTERNAL_APK_SIGNING.md.

## Short acceptance sequence

1. Create inventory stock: Posts 8, Cloth 1, Screws 150. Create a named shopping list Project supplies.
2. Create plan Chicken run with linked Posts 12, Cloth 3, Screws 50 and unlinked Gate 1. Confirm shortages 4 and 2, screws ready, gate unknown. Stock unchanged.
3. Increase outputs to 2; verify Posts 16 missing, Cloth 5 missing, Screws ready. Return to 1.
4. Add a second requirement linked to Posts; verify aggregated demand and no double-counted stock. Remove extra requirement.
5. Add 2 linked Posts to Project supplies first. Transfer confirmed shortages, select that list and confirm. Expect total linked pending Posts 4 and Cloth 2. No Gate entry. Repeat transfer; no duplicate pending demand.
6. Check a shopping entry; stock must remain unchanged until explicit restock. Return to Plans; after explicit restock, verify live quantity changes. No automatic reservation or consumption.
7. Rename plan, edit a material, rotate, restart offline. Confirm plan and materials persist; output multiplier may reset after cold launch.
8. Export disposable data; verify v2 plan counts in restore preview, cancel, then test replacement after a temporary edit. Verify all data returns. Test v1 legacy backup only on disposable records; plans are empty after replacement by design.
9. On a disposable plan, delete a linked inventory item; requirement must survive with unknown availability. Delete that plan; other plans, stock and shopping remain unchanged.
10. Check narrow phone, tablet if available, large text and rotation for clipped controls or confusing navigation.

## Candidate gates

- PRs 27, 28, 29 accepted in dependency order with successful CI and retained evidence.
- Trigger stable signed APK from reviewed main via existing request file.
- Verify version increase, package, pinned signer and APK digest; retain archive/receipt.
- Physical upgrade from compatible signer only; issues #5 and #7 remain open until tested.
- Owner report can be brief: device, build, pass/fail, any confusing behavior. No new public beta approval implied.
