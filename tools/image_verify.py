"""Read-only image integrity checks; never authorizes installation."""
import hashlib
import gzip
import re
import unittest
import io

def inspect_stream(stream, limit=32*1024**3):
    size = 0
    header = b""
    while True:
        chunk = stream.read(1024*1024)
        if not chunk:
            break
        size += len(chunk)
        if size > limit:
            raise ValueError("Image exceeds size limit")
        header = (header + chunk)[:4096]
    kind = "unknown"
    if header[:4] == bytes.fromhex("3aff26ed"):
        kind = "android-sparse"
    elif header[1080:1082] == bytes.fromhex("53ef"):
        kind = "ext-family"
    elif header[1024:1028] == bytes.fromhex("e2e1f5e0"):
        kind = "erofs"
    return {"size": size, "format_hint": kind, "boot_verified": False}

def inspect_image(path, expected_sha256):
    if not re.fullmatch("[0-9a-f]{64}", expected_sha256):
        raise ValueError("Invalid expected SHA-256")
    with open(path, "rb") as raw:
        digest = hashlib.sha256()
        for chunk in iter(lambda: raw.read(1024*1024), b""):
            digest.update(chunk)
        if digest.hexdigest() != expected_sha256:
            raise ValueError("SHA-256 mismatch")
        raw.seek(0)
        if str(path).endswith(".img.gz"):
            with gzip.GzipFile(fileobj=raw) as stream:
                result = inspect_stream(stream)
        elif str(path).endswith(".img"):
            result = inspect_stream(raw)
        else:
            raise ValueError("Unsupported extension")
    if result["format_hint"] == "unknown":
        raise ValueError("Unrecognized image header")
    return dict(result, sha256=expected_sha256, installation_allowed=False)

class Tests(unittest.TestCase):
    def test_unknown(self):
        self.assertEqual(inspect_stream(io.BytesIO(b"not an image"))["format_hint"], "unknown")
    def test_limit(self):
        with self.assertRaises(ValueError):
            inspect_stream(io.BytesIO(b"abc"), 2)
    def test_header_hint_only(self):
        self.assertFalse(inspect_stream(io.BytesIO(bytes.fromhex("3aff26ed")))["boot_verified"])
    def test_bad_digest(self):
        with self.assertRaises(ValueError):
            inspect_image("unused.img", "bad")

if __name__ == "__main__":
    unittest.main()
