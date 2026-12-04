"""Offline tests for the internal APK receipt update preflight."""
import sys
from pathlib import Path
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parent))
from compare_apk_receipts import parse_receipt, compare

A = "a" * 64
B = "b" * 64
C = "c" * 64

def receipt(code="100001", signer=A, apk=B, package="com.edenpractical.inventory"):
    return ("Eden Inventory internal Android debug APK verification\n"
            f"package={package}\nversion_code={code}\n"
            f"sha256_apk={apk}\nsha256_signer_certificate={signer}\n"
            "signature_verification=passed\nrelease_approved=no\n")


class ReceiptPreflightTests(unittest.TestCase):
    def test_matching_signer_and_higher_code_passes(self):
        self.assertEqual([], compare(parse_receipt(receipt()), parse_receipt(receipt(code="100002", apk=C))))

    def test_signer_mismatch_blocks(self):
        issues = compare(parse_receipt(receipt()), parse_receipt(receipt(code="100002", signer=B, apk=C)))
        self.assertTrue(any("Signing certificate" in x for x in issues))

    def test_same_version_blocks(self):
        issues = compare(parse_receipt(receipt()), parse_receipt(receipt(code="100001", apk=C)))
        self.assertTrue(any("version code" in x for x in issues))

    def test_lower_version_blocks(self):
        self.assertTrue(compare(parse_receipt(receipt()), parse_receipt(receipt(code="1", apk=C))))

    def test_different_package_blocks(self):
        issues = compare(parse_receipt(receipt()), parse_receipt(receipt(code="100002", apk=C, package="other.app")))
        self.assertTrue(any("package" in x for x in issues))

    def test_same_apk_checksum_blocks(self):
        self.assertTrue(compare(parse_receipt(receipt()), parse_receipt(receipt(code="100002"))))

    def test_missing_signer_blocks_old_legacy_receipt(self):
        with self.assertRaises(ValueError):
            parse_receipt(receipt().replace("sha256_signer_certificate=" + A, ""))

    def test_duplicate_field_blocks(self):
        with self.assertRaises(ValueError):
            parse_receipt(receipt() + "package=com.other.app\n")

    def test_invalid_hash_blocks(self):
        with self.assertRaises(ValueError):
            parse_receipt(receipt(signer="1234"))

    def test_unverified_signature_blocks(self):
        with self.assertRaises(ValueError):
            parse_receipt(receipt().replace("signature_verification=passed", "signature_verification=failed"))


if __name__ == "__main__":
    unittest.main()
