"""Review metadata only; no update, rollback or device writes."""
import re
from collections.abc import Mapping
import unittest

MODELS = {"SM-A376B", "SM-A376B/DS", "SM-A155F", "SM-A155F/DS", "SM-A566B", "SM-A566B/DS"}

def review(model, installed, candidate, backup):
    if not isinstance(model, str) or not all(isinstance(record, Mapping) for record in (installed, candidate, backup)):
        return {'issues':['invalid metadata structure'], 'metadata_consistent':False,
                'signature_verified':False, 'installation_allowed':False,
                'recovery_execution_allowed':False}
    errors = []
    if model not in MODELS or installed.get("model") != model or candidate.get("model") != model:
        errors.append("model mismatch")
    old, new = installed.get("version"), candidate.get("version")
    if type(old) is not int or type(new) is not int or not 0 < old < new:
        errors.append("invalid version progression")
    for record in (installed, candidate, backup):
        if not re.fullmatch(r"[0-9a-f]{64}", str(record.get("sha256", ""))):
            errors.append("missing digest")
    if backup.get("model") != model or backup.get("version") != old or backup.get("sha256") != installed.get("sha256"):
        errors.append("recovery metadata mismatch")
    return {"issues": errors, "metadata_consistent": not errors,
            "signature_verified": False, "installation_allowed": False,
            "recovery_execution_allowed": False}

class Tests(unittest.TestCase):
    def setUp(self):
        self.model = "SM-A376B"
        self.old = dict(model=self.model, version=1, sha256="a"*64)
        self.new = dict(model=self.model, version=2, sha256="b"*64)
    def test_consistent(self):
        r = review(self.model, self.old, self.new, self.old)
        self.assertTrue(r["metadata_consistent"])
        self.assertFalse(r["installation_allowed"])
        self.assertFalse(r["recovery_execution_allowed"])
    def test_downgrade(self):
        self.assertIn("invalid version progression", review(self.model,self.new,self.old,self.new)["issues"])
    def test_wrong_model(self):
        self.assertIn("model mismatch", review("SM-A155F",self.old,self.new,self.old)["issues"])
    def test_wrong_installed_model(self):
        installed = dict(self.old, model="SM-A155F")
        self.assertIn("model mismatch", review(self.model, installed, self.new, self.old)["issues"])
    def test_equal_version(self):
        self.assertIn("invalid version progression", review(self.model, self.old, self.old, self.old)["issues"])
    def test_malformed_metadata(self):
        for args in [([], {}, {}, {}), (self.model, None, {}, {}),
                     (self.model, {}, [], {}), (self.model, {}, {}, 'bad')]:
            with self.subTest(args=args):
                result = review(*args)
                self.assertIn('invalid metadata structure', result['issues'])
                self.assertFalse(result['metadata_consistent'])
                self.assertFalse(result['installation_allowed'])
                self.assertFalse(result['recovery_execution_allowed'])
    def test_missing_backup(self):
        self.assertFalse(review(self.model,self.old,self.new,{})["metadata_consistent"])

if __name__ == "__main__":
    unittest.main()
