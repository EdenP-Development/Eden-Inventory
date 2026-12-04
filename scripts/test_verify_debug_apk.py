"""Regression coverage for Android SDK apksigner output formats (no SDK required)."""
import sys
from pathlib import Path
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parent))
from verify_debug_apk import extract_signer_digest

FINGERPRINT = "e6c68ba04322bdc692899e5ede4313f3e55be9755a213fcd4b587ec2451a1fc3"
OTHER = "a" * 64


class SignerOutputTests(unittest.TestCase):
    def test_v2_signer_format_from_ci(self):
        output = "Verifies\\nNumber of signers: 1\\nV2 Signer: certificate SHA-256 digest: " + FINGERPRINT
        self.assertEqual(FINGERPRINT, extract_signer_digest(output.replace("\\n", "\n")))

    def test_numbered_signer_format(self):
        output = "Signer #1 certificate SHA-256 digest: " + FINGERPRINT.upper()
        self.assertEqual(FINGERPRINT, extract_signer_digest(output))

    def test_repeated_schemes_same_signer(self):
        output = "\n".join([
            "V2 Signer: certificate SHA-256 digest: " + FINGERPRINT,
            "V3 Signer: certificate SHA-256 digest: " + FINGERPRINT,
        ])
        self.assertEqual(FINGERPRINT, extract_signer_digest(output))

    def test_different_signers_rejected(self):
        output = "\n".join([
            "V2 Signer: certificate SHA-256 digest: " + FINGERPRINT,
            "V3 Signer: certificate SHA-256 digest: " + OTHER,
        ])
        with self.assertRaises(RuntimeError):
            extract_signer_digest(output)

    def test_missing_signer_rejected(self):
        with self.assertRaises(RuntimeError):
            extract_signer_digest("Verifies\nNumber of signers: 1")

    def test_invalid_digest_rejected(self):
        with self.assertRaises(RuntimeError):
            extract_signer_digest("V2 Signer: certificate SHA-256 digest: not-a-digest")


if __name__ == "__main__":
    unittest.main()
