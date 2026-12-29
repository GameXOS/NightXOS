"""Offline metadata review only; never executes or installs a runtime."""
import unittest

def review(record):
    required = ("source_revision", "reuse_permission", "image_sha256", "device_evidence")
    missing = [key for key in required if not isinstance(record.get(key), str) or not record[key].strip()]
    digest = record.get("image_sha256", "")
    if not isinstance(digest, str) or len(digest) != 64 or any(c not in "0123456789abcdef" for c in digest):
        if "image_sha256" not in missing:
            missing.append("image_sha256")
    return {"missing": missing, "metadata_complete": not missing, "execution_allowed": False}

class ReviewTests(unittest.TestCase):
    def test_empty(self):
        self.assertEqual(len(review({})["missing"]), 4)
    def test_invalid_digest(self):
        self.assertIn("image_sha256", review({"image_sha256": "fake"})["missing"])
    def test_complete_never_authorizes_execution(self):
        result = review(dict(source_revision="test", reuse_permission="test", image_sha256="a"*64, device_evidence="test"))
        self.assertTrue(result["metadata_complete"])
        self.assertFalse(result["execution_allowed"])

if __name__ == "__main__":
    unittest.main()
