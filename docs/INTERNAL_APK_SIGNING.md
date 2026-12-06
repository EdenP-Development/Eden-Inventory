# Stable internal APK signing — setup and upgrade procedure

**Status:** Owner reports two organization secrets configured; local keystore identity verified, two consecutive signed workflows passed; physical acceptance and independent owner recovery pending. Never uninstall the existing test app to force an upgrade.

## Why this is separate from ordinary CI
The regular `android.yml` PR workflow uses runner-generated Android debug keys and tests compilation/emulator behavior. Fresh runners may use different keys, so those artifacts may not be compatible with the APK already installed on a phone.

`internal-apk.yml` is a separate main-only workflow triggered by manual dispatch or explicit changes to `.github/internal-apk-request.txt` for an internal-test-only signing identity. It never publishes to app stores, never commits a private key, and refuses to build if secrets are missing.

## One-time owner-side setup
Use the dedicated Inventory PKCS12 keystore with alias `eden-inventory-internal` and a single password for store and key. Do not regenerate an established identity. Owner reported both organization secrets created on 2026-12-05; actual workflow access verified by runs 47584240692 and 47584533945.

- `EDEN_INVENTORY_INTERNAL_KEYSTORE_BASE64` — encoded original keystore bytes.
- `EDEN_INVENTORY_INTERNAL_KEYSTORE_PASSWORD` — store and key password.

Configure at [organization Actions secrets](https://github.com/organizations/EdenP-Development/settings/secrets/actions), selected repositories: Eden-Inventory only. No separate alias, key password or fingerprint secrets needed. The workflow pins public certificate SHA-256 `7ee0cdd5f36d25f88dfa8762bb714f817de27d80da44bd4bde540b8919c066e3`. The alias is fixed in the workflow. Keep private values out of Git and logs; owner retains the encrypted original and independent encrypted recovery copy. Credential delivery occurred through conversation attachments; treat this as internal-only, not production custody. Independent owner recovery remains pending.

Two separate main workflows passed: [100001](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47584240692/artifacts/15959802476) and [100002](https://github.com/EdenP-Development/Eden-Inventory/actions/runs/47584533945/artifacts/15959123349). Receipts, APK and archive checksums matched; signer unchanged and version increased. Durable owner retention and physical upgrade remain pending. For future builds update `.github/internal-apk-request.txt` on reviewed main; no manual click required. Do not distribute as a persistent test build until required recovery and signing checks pass. Ordinary PR CI remains disposable.

## Compare two build receipts before installing
After both internal builds are verified, retain their `apk-receipt.txt` files locally. Run:

```bash
python3 scripts/compare_apk_receipts.py previous-apk-receipt.txt candidate-apk-receipt.txt
```

This fails when package names or signing certificates differ, the candidate version code is not higher, checksums are identical, or the receipt is malformed. **The previous receipt must belong to the build actually installed on the phone**; merely choosing any older GitHub artifact is not proof of the installed signer. Old receipts without a signer fingerprint will be rejected rather than guessed.

A passing comparison is a preflight only: it does not install the APK, verify that the phone's installed build matches the old receipt, or prove inventory survives. Continue with the physical in-place update acceptance below. Never uninstall to bypass a rejection.

## Read-only inspection of the installed phone APK
Before attempting any upgrade, connect the phone to TUBER with USB debugging authorized and install Android SDK platform-tools (`adb`) and build-tools (`aapt`, `apksigner`). With the candidate build's original `apk-receipt.txt` **and the exact APK file extracted from the downloaded artifact**:

```powershell
python scripts/inspect_installed_apk.py candidate-apk-receipt.txt candidate.apk
```

If multiple Android devices are connected, use `--serial SERIAL`. Optionally include `--installed-receipt previous-apk-receipt.txt` to also prove the pulled installed APK exactly matches the claimed old build's SHA-256, signer, package and version.

The script uses read-only `adb shell pm path` and `adb pull` to obtain the *installed APK binary*, validates it using Android build-tools, then independently verifies the *candidate APK file* against its receipt (package, signer, version, checksum) before checking upgrade compatibility with the APK currently installed on the phone. It makes **no installation or phone-data changes**. It refuses unknown split-APK layouts, inaccessible APKs, unexpected identities, signature mismatches, and non-increasing version codes. Some devices can deny access to the installed APK; in that case stop and record the failure rather than force an install or uninstall.

A pass means only the **upgrade identity preflight** passed, including validation of the candidate APK binary against its receipt. It does not prove that the update will install, or that stored data will survive. The existing app remains untouched until you explicitly undertake a separate backup and upgrade acceptance test.

## Safe phone upgrade acceptance — required before reliance on test data
- A prior GitHub CI debug APK may be signed with a **different ephemeral key**. A newly created stable key cannot update that installed copy. Do not uninstall, clear storage, or use force-install workarounds. If you have only disposable data, decide deliberately whether to export and start a new isolated internal-signing baseline; that is a separate manual decision, not an automated upgrade.
- Verify package ID, signer SHA-256, version code, source commit, and APK SHA-256 in the ZIP receipt. Ensure the currently installed version is from the **same stable-signed series** and the new version code is higher.
- Perform a real in-place upgrade on a disposable-data phone, **without uninstalling**, then verify inventories, quantities, shopping items, and completion state survive reboot/relaunch.
- Test export/restore separately per `docs/FIRST_DEVICE_SMOKE_TEST.md` and [Issue #5](https://github.com/EdenP-Development/Eden-Inventory/issues/5). A correct signature never proves restore correctness.
- Stop if Android reports signature mismatch, APK install failure, missing data or unexpected record changes. Record actual results in [Issue #7](https://github.com/EdenP-Development/Eden-Inventory/issues/7).

## Owner-key security boundary
- Keep private keys and all secrets out of issues, chat, screenshots, commit history and public Actions artifacts. Only key fingerprints belong in receipts.
- The signing job is scoped to `refs/heads/main`; a run selected from another branch will be skipped. This helps prevent accidental builds from unreviewed work but **is not a complete secret isolation boundary**: someone with sufficient permissions to edit or run workflows may still endanger repository-accessible secrets. Use protected-branch review and narrow GitHub Actions permissions, and consider a protected environment with restricted branches and required owner approval before enabling the signing secrets.
- Do not use a new internal signing key to overwrite a phone installation signed with a different legacy debug key. Preserve the existing installation and data; first prove/export a safe backup via the real device.

## Boundaries
- Internal builds keep package `com.edenpractical.inventory` and `0.1.0-dev` display version. A dedicated workflow sets code to `100000 + GitHub workflow run number`, monotonically increasing **within this workflow**, to permit future updates of the same signing series.
- Regular PR debug APKs still use the default version code 1 and runner debug key; **do not treat them as upgrades** of the protected internal-signed series.
- The keystore must remain private. The fingerprint is public; certificate fingerprints, source commit, version and APK checksums are included in the artifact receipt.
- Not a production release-signing policy or security certification.
