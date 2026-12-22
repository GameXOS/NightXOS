"""Report missing build evidence without executing external build commands."""
import json
import unittest

REQUIRED = ("source_manifest", "runtime_permission", "device_target", "toolchain_review", "input_license_review")

def preflight(evidence):
    missing = [k for k in REQUIRED if not isinstance(evidence.get(k), str) or not evidence[k].strip()]
    return {"missing": missing, "metadata_complete": not missing, "build_authorized": False, "release_authorized": False}

class Tests(unittest.TestCase):
    def test_missing(self):
        self.assertEqual(preflight({})["missing"], list(REQUIRED))
    def test_blank(self):
        self.assertIn("runtime_permission", preflight({"runtime_permission": " "})["missing"])
    def test_metadata_cannot_authorize(self):
        result = preflight(dict.fromkeys(REQUIRED, "test reference"))
        self.assertTrue(result["metadata_complete"])
        self.assertFalse(result["build_authorized"])
        self.assertFalse(result["release_authorized"])

if __name__ == "__main__":
    print(json.dumps(preflight({})))
    unittest.main()
