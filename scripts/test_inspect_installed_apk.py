"""Offline unit tests; no Android device or SDK installation is required."""
import hashlib
from pathlib import Path
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parent))
from inspect_installed_apk import installed_base_path, package_identity, observed_receipt, check_apk_matches_receipt
from compare_apk_receipts import compare

CERT = "f" * 64


class InstalledIdentityTests(unittest.TestCase):
    def test_single_base_apk_path(self):
        self.assertEqual("/data/app/abc/base.apk",
                         installed_base_path("package:/data/app/abc/base.apk\n"))

    def test_no_install_rejected(self):
        with self.assertRaises(ValueError):
            installed_base_path("")

    def test_split_package_rejected(self):
        with self.assertRaises(ValueError):
            installed_base_path("package:/x/base.apk\npackage:/x/split_config.apk")

    def test_non_base_apk_rejected(self):
        with self.assertRaises(ValueError):
            installed_base_path("package:/data/app/evil.apk")

    def test_badging_extracts_package_and_version(self):
        self.assertEqual(
            ("com.edenpractical.inventory", 100012, "0.1.0-dev"),
            package_identity("package: name='com.edenpractical.inventory' versionCode='100012' versionName='0.1.0-dev'"))

    def test_wrong_package_rejected(self):
        with self.assertRaises(ValueError):
            package_identity("package: name='other.app' versionCode='2' versionName='0.1.0-dev'")

    def test_invalid_version_rejected(self):
        with self.assertRaises(ValueError):
            package_identity("package: name='com.edenpractical.inventory' versionCode='0' versionName='0.1.0-dev'")

    def test_observed_apk_fingerprint_and_hash(self):
        with tempfile.TemporaryDirectory() as d:
            file = Path(d) / "base.apk"
            file.write_bytes(b"test APK binary")
            seen = observed_receipt(
                file,
                "package: name='com.edenpractical.inventory' versionCode='1' versionName='0.1.0-dev'",
                "V2 Signer: certificate SHA-256 digest: " + CERT,
            )
            self.assertEqual(hashlib.sha256(b"test APK binary").hexdigest(), seen["sha256_apk"])
            self.assertEqual(CERT, seen["sha256_signer_certificate"])

    def test_candidate_bytes_match_receipt(self):
        metadata = {"package": "com.edenpractical.inventory", "version_code": "2",
                    "version_name": "0.1.0-dev", "sha256_apk": "a" * 64,
                    "sha256_signer_certificate": CERT}
        check_apk_matches_receipt(metadata, dict(metadata, signature_verification="passed"))

    def test_candidate_checksum_mismatch_blocks(self):
        metadata = {"package": "com.edenpractical.inventory", "version_code": "2",
                    "version_name": "0.1.0-dev", "sha256_apk": "a" * 64,
                    "sha256_signer_certificate": CERT}
        with self.assertRaisesRegex(ValueError, "sha256_apk"):
            check_apk_matches_receipt(metadata, dict(metadata, sha256_apk="b" * 64))

    def test_candidate_signer_mismatch_blocks(self):
        metadata = {"package": "com.edenpractical.inventory", "version_code": "2",
                    "version_name": "0.1.0-dev", "sha256_apk": "a" * 64,
                    "sha256_signer_certificate": CERT}
        with self.assertRaisesRegex(ValueError, "sha256_signer_certificate"):
            check_apk_matches_receipt(metadata, dict(metadata, sha256_signer_certificate="b" * 64))

    def test_candidate_version_mismatch_blocks(self):
        metadata = {"package": "com.edenpractical.inventory", "version_code": "2",
                    "version_name": "0.1.0-dev", "sha256_apk": "a" * 64,
                    "sha256_signer_certificate": CERT}
        with self.assertRaisesRegex(ValueError, "version_code"):
            check_apk_matches_receipt(metadata, dict(metadata, version_code="3"))

    def test_signer_mismatch_blocks_upgrade(self):
        old = {"package": "com.edenpractical.inventory", "version_code": "1",
               "sha256_apk": "a" * 64, "sha256_signer_certificate": CERT}
        new = dict(old, version_code="2", sha256_apk="b" * 64, sha256_signer_certificate="0" * 64)
        self.assertTrue(any("Signing certificate" in i for i in compare(old, new)))


if __name__ == "__main__":
    unittest.main()
