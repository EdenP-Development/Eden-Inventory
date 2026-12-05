# Stable internal APK signing — setup and upgrade procedure

**Status:** Configuration groundwork only. A stable-signed APK has NOT been built or installed yet. Never uninstall the existing test app to force an upgrade.

## Why this is separate from ordinary CI
The regular `android.yml` PR workflow uses runner-generated Android debug keys and tests compilation/emulator behavior. Fresh runners may use different keys, so those artifacts may not be compatible with the APK already installed on a phone.

`internal-apk.yml` is a manually dispatched, separate workflow for an internal-test-only signing identity. It never publishes to app stores, never commits a private key, and refuses to build if secrets are missing.

## One-time owner-side setup (use TUBER)
1. First check the organization/repository secret names and owner-controlled vault for an existing Inventory internal key; recover and verify it if present. Only if no dedicated identity was established, create a *new dedicated internal-testing keystore* on a secure computer outside the repository with `keytool -genkeypair -v -keystore eden-internal-test.jks -alias eden-internal-test -keyalg RSA -keysize 3072 -validity 3650`. Use strong, distinct passwords and keep the original in an encrypted owner vault, credentials in a password manager and an independent encrypted recovery copy. Restore each separately and confirm original certificate plus private-key signing operation on a disposable fixture before persistent distribution. **Do not upload the keystore, passwords, or raw Base64 output to chat or a Git commit.**
2. Obtain its certificate SHA-256 using `keytool -list -v -keystore eden-internal-test.jks -alias eden-internal-test`; identify the SHA256 fingerprint. This public certificate fingerprint is not the private key.
3. Base64-encode the **file bytes** locally without line breaks (PowerShell: `[Convert]::ToBase64String([IO.File]::ReadAllBytes("eden-internal-test.jks"))`), then privately set the following five [organization Actions secrets](https://github.com/organizations/EdenP-Development/settings/secrets/actions), using **Selected repositories → Eden-Inventory only** for each. Check [repository Actions secrets](https://github.com/EdenP-Development/Eden-Inventory/settings/secrets/actions) for availability and conflicting same-name overrides. Do not overwrite or delete existing credentials until their identity and use are understood. The workflow already consumes these names:
   - `EDEN_INTERNAL_KEYSTORE_BASE64` — Base64-encoded keystore bytes
   - `EDEN_INTERNAL_KEYSTORE_PASSWORD` — store password
   - `EDEN_INTERNAL_KEY_ALIAS` — `eden-internal-test` (or your chosen alias)
   - `EDEN_INTERNAL_KEY_PASSWORD` — key password
   - `EDEN_INTERNAL_SIGNER_SHA256` — expected SHA-256 certificate fingerprint
4. In GitHub Actions, run **Build stable-signed internal test APK** via manual **Run workflow**, selecting **`main` only**. The signing job now refuses to run on a different Git ref. Keep `main` protected through normal review and CI checks; the workflow's branch check does not protect against an authorized contributor changing workflow code or accessing repository secrets. The workflow fails closed if any secret is absent, builds and unit-tests the APK, verifies its signer and identity, and uploads the ZIP containing an APK and receipt.
5. Dispatch two separate runs (not a rerun of the same run number), download both original ZIPs and receipts, verify exact APK bytes, signer, package, increasing version code and source, and preserve the archives independently of expiring Actions storage. Retain a secure copy of the keystore. **A new key is not interchangeable with an old key**, even if the package name is identical. Only the owner should manage the secrets and encrypted backup.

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
- The manual signing job is scoped to `refs/heads/main`; a run selected from another branch will be skipped. This helps prevent accidental builds from unreviewed work but **is not a complete secret isolation boundary**: someone with sufficient permissions to edit or run workflows may still endanger repository-accessible secrets. Use protected-branch review and narrow GitHub Actions permissions, and consider a protected environment with restricted branches and required owner approval before enabling the signing secrets.
- Do not use a new internal signing key to overwrite a phone installation signed with a different legacy debug key. Preserve the existing installation and data; first prove/export a safe backup via the real device.

## Boundaries
- Internal builds keep package `com.edenpractical.inventory` and `0.1.0-dev` display version. A dedicated workflow sets code to `100000 + GitHub workflow run number`, monotonically increasing **within this workflow**, to permit future updates of the same signing series.
- Regular PR debug APKs still use the default version code 1 and runner debug key; **do not treat them as upgrades** of the protected internal-signed series.
- The keystore must remain private. The fingerprint is public; certificate fingerprints, source commit, version and APK checksums are included in the artifact receipt.
- Not a production release-signing policy or security certification.
