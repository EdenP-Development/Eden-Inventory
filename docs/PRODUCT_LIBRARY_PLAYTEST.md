# Integrated product library playtest

Status: pending physical acceptance. Do not treat automated test success as a device pass.

## Safe upgrade
- Export the current data before installing the next signed internal build.
- Verify package, signer and version code against the release receipt. Stop on a signing mismatch; do not uninstall or clear data.
- Install over the previous compatible build. Confirm existing inventories, lists, plans and names remain.

## Supplier and product library
- Create a supplier with an optional website; edit and reopen it.
- Create two products with the same name but distinct SKU/specification and optionally different supplier or URL.
- Confirm the two records remain distinct; open links only through explicit actions.
- Favorite and unfavorite one product, checking ordering and persistence after restart.

## Shared product picker
- Test Inventory add/edit, Shopping add/edit and Plan material add/edit.
- Search by name, SKU and specification; check no-match and clear-search states.
- Choose the correct same-name variant. Empty names prefill; manually entered names remain unchanged.
- Cancel after choosing and verify no record or recent-use change.
- Save and verify the product association and recent ranking; unlink and save, preserving names, quantities and independent stock links.
- Check keyboard, narrow screens, long labels and larger system text. Verify list scrolling, selection and dialog cancellation.

## Shopping and project behavior
- Add a linked stock item to Shopping and verify its product prefill.
- Mark purchased; stock must not change until explicit restock. Confirm once; retry must not restock again.
- Reuse list: product references and amounts survive; checked state resets and stock links are omitted.
- Link a plan material to both inventory and a product; verify stock availability and shortage transfer semantics remain unchanged.
- Delete a supplier: product survives with no supplier. Delete a product: stock, shopping and plan records survive, with only sourcing references and preference metadata detached.

## Recovery
- Export format v9, then restore on a disposable test dataset or a separately backed-up installation.
- Confirm product identities, references, favorites and recency survive restart and restore.
- Restore older backup only with explicit confirmation: unavailable newer metadata is cleared, not inferred.
- Invalid backup must not replace existing records.

Record exact build, device/OS, scenario pass/fail, screenshots and blockers. Physical acceptance, signer continuity and release approval are separate gates.
