#!/usr/bin/env python3
"""Verify the exact internal debug APK and create a source-linked test receipt.

The receipt is for build traceability, NOT evidence of physical-device usability.
Requires Android SDK build-tools (aapt and apksigner) on PATH or ANDROID_HOME.
"""
import hashlib
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys

EXPECTED_PACKAGE = "com.edenpractical.inventory"
EXPECTED_VERSION = "0.1.0-dev"
EXPECTED_CODE = os.environ.get("EDEN_INTERNAL_VERSION_CODE", "1")


def tool(name: str) -> str:
    found = shutil.which(name)
    if found:
        return found
    home = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if home:
        dirs = sorted((Path(home) / "build-tools").glob("*"), reverse=True)
        for directory in dirs:
            candidate = directory / name
            if candidate.is_file():
                return str(candidate)
    raise RuntimeError(f"Missing Android SDK build tool: {name}")


def run(*args: str) -> str:
    proc = subprocess.run(args, check=True, text=True, capture_output=True)
    return proc.stdout.strip()


def main() -> None:
    apk_dir = Path("app/build/outputs/apk/debug")
    apks = sorted(apk_dir.glob("*.apk"))
    if len(apks) != 1:
        raise RuntimeError(f"Expected exactly one debug APK in {apk_dir}; found {len(apks)}")
    apk = apks[0]
    badging = run(tool("aapt"), "dump", "badging", str(apk))
    package_line = next((line for line in badging.splitlines() if line.startswith("package: ")), "")
    fields = dict(re.findall(r"(?:^|[ ])(name|versionCode|versionName)='([^']*)'", package_line))
    if fields != {"name": EXPECTED_PACKAGE, "versionCode": EXPECTED_CODE,
                  "versionName": EXPECTED_VERSION}:
        raise RuntimeError(f"Unexpected APK package/version identity: {fields!r}")
    signature_details = run(tool("apksigner"), "verify", "--verbose", "--print-certs", str(apk))
    signer_digests = {
        line.split("certificate SHA-256 digest:", 1)[1].strip().lower()
        for line in signature_details.splitlines()
        if "Signer" in line.split("certificate SHA-256 digest:", 1)[0]
        and "certificate SHA-256 digest:" in line
    }
    # apksigner may label signers by number or by supported SDK range.
    # Multiple signature schemes for one certificate are acceptable.
    if len(signer_digests) != 1:
        raise RuntimeError(
            f"Expected one unique signer certificate SHA-256; found {len(signer_digests)}. "
            f"apksigner output: {signature_details[:1000]!r}"
        )
    signer_digest = signer_digests.pop()
    if not re.fullmatch(r"[0-9a-f]{64}", signer_digest):
        raise RuntimeError("Invalid signer certificate SHA-256 fingerprint")
    expected_signer = os.environ.get("EDEN_EXPECTED_SIGNER_SHA256", "").strip().lower().replace(":", "")
    if expected_signer and signer_digest != expected_signer:
        raise RuntimeError("APK signing certificate does not match the approved internal signer")
    with apk.open("rb") as apk_stream:
        digest = hashlib.file_digest(apk_stream, "sha256").hexdigest()
    source = os.environ.get("GITHUB_SHA", "local-unverified")
    run_number = os.environ.get("GITHUB_RUN_NUMBER", "local")
    receipt = "\n".join([
        "Eden Inventory internal Android debug APK verification",
        f"source_commit={source}",
        f"workflow_run_number={run_number}",
        f"filename={apk.name}",
        f"package={fields['name']}",
        f"version_code={fields['versionCode']}",
        f"version_name={fields['versionName']}",
        f"sha256_apk={digest}",
        f"sha256_signer_certificate={signer_digest}",
        f"size_bytes={apk.stat().st_size}",
        "signature_verification=passed",
        "release_approved=no",
        "physical_device_qa=not_established",
        "",
    ])
    output = Path("app/build/verification/apk-receipt.txt")
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(receipt, encoding="utf-8")
    print(receipt)


if __name__ == "__main__":
    try:
        main()
    except (RuntimeError, OSError, subprocess.CalledProcessError) as exc:
        print(f"APK identity/signature verification failed: {exc}", file=sys.stderr)
        sys.exit(1)
