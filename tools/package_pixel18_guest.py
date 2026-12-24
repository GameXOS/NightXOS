"""Package local Android 18 guest input; does not modify or certify a ROM."""
import argparse
import hashlib
import json
import re
from pathlib import Path
from package_night_system import package

def digest(path):
    with Path(path).open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()

def validate(metadata, overlay):
    expected = {"base": "Android 18", "package": "pixel18", "runtime": "OneOS 0.5.79", "overlay": "overlays_pixel18_panther_r11"}
    for key, value in expected.items():
        if metadata.get(key) != value:
            raise ValueError("Unexpected " + key)
    for key in ("image_sha256", "overlay_sha256"):
        if not re.fullmatch(r"[0-9a-f]{64}", str(metadata.get(key, ""))):
            raise ValueError("Missing pinned digest: " + key)
    if not isinstance(metadata.get("license_reference"), str) or not metadata["license_reference"].strip():
        raise ValueError("Missing license reference")
    if digest(overlay) != metadata["overlay_sha256"]:
        raise ValueError("Overlay digest mismatch")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    for name in ("metadata", "source", "overlay", "output"):
        parser.add_argument("--" + name, required=True)
    args = parser.parse_args()
    metadata = json.loads(Path(args.metadata).read_text())
    validate(metadata, args.overlay)
    package(args.source, args.output, metadata["image_sha256"])
    print("Guest image packaged; modification and boot compatibility remain unverified.")
