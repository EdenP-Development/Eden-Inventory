# Personal library — intermediate internal playtest

Candidate only after PRs #37–39 merge and integrated CI/signing pass. Existing signed baseline 100004 remains unchanged. Use disposable example records; export actual data before upgrade and never uninstall on signer mismatch.

## Interaction acceptance
1. Open Menu > Personal library; add Fence posts, Wood screws, Plywood, Milk. Attempt duplicate ` FENCE POSTS `; expect duplicate feedback and one entry.
2. Search `wood` and verify Plywood and Wood screws; search nonsense and verify empty result. Remove Wood screws from filtered results; confirm only that suggestion disappears and search stays active. Cancel removal of another entry.
3. Add inventory item Fence posts, quantity 8, minimum 2; select a saved suggestion after typing `fen`. Verify quantity and threshold stay unchanged by selection.
4. Add shopping entry Hardware cloth with Remember this name unchecked; verify no new suggestion. Add Gate brackets with checkbox checked; verify saved name appears in library and autocomplete after reopening forms. Cancel a checked form; verify no new name. Submit invalid quantity with checkbox checked; verify no name saved.
5. Add a plan material using a saved name; verify unlinked availability remains unknown. Add an explicitly linked material; verify its stock identity and quantities remain intact after editing name. No automatic restock or consumption.
6. Repeat remember on an existing name; verify no duplicate. Reopen app offline and confirm saved names and ordinary records persist.
7. Open Menu > Data & backup; export v3, restore in disposable test data, verify names and linked records. Test v2 restore only with disposable data; confirm library clearing warning. Cancel replacement and verify no mutation. Existing physical SAF/upgrade issues remain open until separately evidenced.
8. Inspect narrow portrait, larger font, keyboard open, scrolling, Back and dialog cancellation. Record build code, Android version, exact observed results and failures; screenshots alone do not establish persistence or recovery.

## Stop conditions
Signature mismatch, unexpected record deletion, wrong filtered removal, duplicate stock insertion, silent data loss or failed recovery. Preserve data and report exact behavior. No public release authorized.
