#!/usr/bin/env python3
"""Conservative preflight for two Eden Inventory internal APK receipts.

This checks metadata only. It DOES NOT install an APK, verify the installed
phone app's signature, or demonstrate preserved records after an upgrade.
"""
import argparse
from pathlib import Path
import re
import sys

REQUIRED = (
    "package", "version_code", "sha256_apk", "sha256_signer_certificate",
    "signature_verification", "release_approved"
)


def parse_receipt(text: str) -> dict[str, str]:
    fields: dict[str, str] = {}
    for raw in text.splitlines():
        if "=" not in raw:
            continue
        key, value = raw.split("=", 1)
        key, value = key.strip(), value.strip()
        if key in fields:
            raise ValueError(f"Duplicate receipt field: {key}")
        fields[key] = value
    absent = [key for key in REQUIRED if not fields.get(key)]
    if absent:
        raise ValueError(f"Missing receipt fields: {', '.join(absent)}")
    for key in ("sha256_apk", "sha256_signer_certificate"):
        if not re.fullmatch("[0-9a-fA-F]{64}", fields[key]):
            raise ValueError(f"Invalid {key}")
    if fields["signature_verification"] != "passed":
        raise ValueError("Signing verification did not pass")
    if fields["release_approved"] != "no":
        raise ValueError("Not an internal testing receipt")
    try:
        code = int(fields["version_code"])
    except ValueError as error:
        raise ValueError("Invalid version_code") from error
    if code < 1:
        raise ValueError("Invalid version_code")
    return fields


def compare(old: dict[str, str], new: dict[str, str]) -> list[str]:
    issues: list[str] = []
    if old["package"] != new["package"]:
        issues.append("Application package differs")
    if old["sha256_signer_certificate"].lower() != new["sha256_signer_certificate"].lower():
        issues.append("Signing certificate differs; Android cannot update this installation in place")
    if int(new["version_code"]) <= int(old["version_code"]):
        issues.append("New APK version code does not increase")
    if old["sha256_apk"].lower() == new["sha256_apk"].lower():
        issues.append("APK checksum is unchanged; this is the same build")
    return issues


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("installed_build_receipt", type=Path)
    parser.add_argument("candidate_build_receipt", type=Path)
    args = parser.parse_args()
    try:
        old = parse_receipt(args.installed_build_receipt.read_text(encoding="utf-8"))
        new = parse_receipt(args.candidate_build_receipt.read_text(encoding="utf-8"))
        issues = compare(old, new)
    except (OSError, UnicodeError, ValueError) as error:
        print(f"BLOCKED: {error}", file=sys.stderr)
        return 1
    if issues:
        for issue in issues:
            print(f"BLOCKED: {issue}", file=sys.stderr)
        return 1
    print("Receipt comparison PASSED: matching package and signer, increasing version code.")
    print("Not device verification. Back up disposable records and verify in-place installation and persistence.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
