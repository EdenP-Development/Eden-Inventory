#!/usr/bin/env python3
"""Read-only ADB inspection of the actually installed Eden Inventory APK.

Requires adb and Android SDK aapt/apksigner. Does NOT install, uninstall,
clear data, access the app database, or modify any files on the device.
"""
import argparse
import hashlib
from pathlib import Path
import re
import subprocess
import sys
import tempfile

from compare_apk_receipts import compare, parse_receipt
from verify_debug_apk import extract_signer_digest, tool

PACKAGE = "com.edenpractical.inventory"


def installed_base_path(output: str) -> str:
    paths = [line[len("package:"):].strip() for line in output.splitlines()
             if line.startswith("package:")]
    # Fail closed for unknown split/multi-APK packaging until explicitly supported.
    if len(paths) != 1 or not paths[0].endswith("/base.apk"):
        raise ValueError("Expected exactly one installed base.apk (split APKs not supported)")
    return paths[0]


def package_identity(badging: str) -> tuple[str, int, str]:
    line = next((x for x in badging.splitlines() if x.startswith("package: ")), "")
    fields = dict(re.findall(r"(?:^|[ ])(name|versionCode|versionName)='([^']*)'", line))
    if set(fields) != {"name", "versionCode", "versionName"} or fields["name"] != PACKAGE:
        raise ValueError("Installed APK package identity could not be verified")
    if not fields["versionCode"].isdigit() or int(fields["versionCode"]) < 1:
        raise ValueError("Invalid installed versionCode")
    return fields["name"], int(fields["versionCode"]), fields["versionName"]


def observed_receipt(apk: Path, badging: str, signer_output: str) -> dict[str, str]:
    package, code, version = package_identity(badging)
    signer = extract_signer_digest(signer_output)
    return {
        "package": package,
        "version_code": str(code),
        "version_name": version,
        "sha256_apk": hashlib.sha256(apk.read_bytes()).hexdigest(),
        "sha256_signer_certificate": signer,
        "signature_verification": "passed",
        "release_approved": "no",
    }



def check_apk_matches_receipt(observed: dict[str, str], receipt: dict[str, str]) -> None:
    # Metadata in a text receipt is not proof that the downloaded APK is that build.
    for field in ("package", "version_code", "sha256_apk", "sha256_signer_certificate"):
        if observed[field].lower() != receipt[field].lower():
            raise ValueError(f"Candidate APK does not match its receipt: {field}")
    if "version_name" in receipt and observed["version_name"] != receipt["version_name"]:
        raise ValueError("Candidate APK does not match its receipt: version_name")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("candidate_receipt", type=Path,
                        help="The verified candidate APK's apk-receipt.txt")
    parser.add_argument("candidate_apk", type=Path,
                        help="The actual, extracted candidate APK file; required")
    parser.add_argument("--installed-receipt", type=Path,
                        help="Optional receipt for the APK believed to be on the phone")
    parser.add_argument("--serial", help="Target adb device serial; required with multiple devices")
    args = parser.parse_args()
    try:
        candidate = parse_receipt(args.candidate_receipt.read_text(encoding="utf-8"))
        if not args.candidate_apk.is_file() or args.candidate_apk.stat().st_size == 0:
            raise ValueError("Candidate APK missing or empty")
        def sdk(*parts: str) -> str:
            return subprocess.run(parts, check=True, text=True, capture_output=True).stdout.strip()
        candidate_observed = observed_receipt(
            args.candidate_apk,
            sdk(tool("aapt"), "dump", "badging", str(args.candidate_apk)),
            sdk(tool("apksigner"), "verify", "--verbose", "--print-certs", str(args.candidate_apk)),
        )
        check_apk_matches_receipt(candidate_observed, candidate)
        args_adb = ["adb"] + (["-s", args.serial] if args.serial else [])
        def run(*parts: str) -> str:
            return subprocess.run(parts, check=True, text=True, capture_output=True).stdout.strip()
        device_path = installed_base_path(run(*args_adb, "shell", "pm", "path", PACKAGE))
        with tempfile.TemporaryDirectory(prefix="eden-apk-inspect-") as directory:
            local_apk = Path(directory) / "installed-base.apk"
            run(*args_adb, "pull", device_path, str(local_apk))
            if not local_apk.is_file() or local_apk.stat().st_size == 0:
                raise ValueError("Unable to retrieve installed APK")
            observed = observed_receipt(
                local_apk,
                run(tool("aapt"), "dump", "badging", str(local_apk)),
                run(tool("apksigner"), "verify", "--verbose", "--print-certs", str(local_apk)),
            )
        if args.installed_receipt:
            prior = parse_receipt(args.installed_receipt.read_text(encoding="utf-8"))
            for field in ("package", "version_code", "sha256_apk", "sha256_signer_certificate"):
                if observed[field].lower() != prior[field].lower():
                    raise ValueError(f"Installed APK does not match alleged old receipt: {field}")
        issues = compare(observed, candidate_observed)
        print(f"Installed package: {observed['package']}")
        print(f"Installed versionCode: {observed['version_code']}")
        print(f"Installed signer SHA-256: {observed['sha256_signer_certificate']}")
        print(f"Installed APK SHA-256: {observed['sha256_apk']}")
        for issue in issues:
            print("BLOCKED: " + issue, file=sys.stderr)
        if issues:
            return 1
        print("PREFLIGHT PASSED: both APK binaries independently checked; candidate matches receipt and upgrade metadata is compatible.")
        print("No APK was installed. This does not prove saved-data preservation or device upgrade success.")
        return 0
    except (OSError, ValueError, RuntimeError, UnicodeError, subprocess.CalledProcessError) as error:
        print(f"BLOCKED: installed APK verification unavailable or incompatible: {error}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
