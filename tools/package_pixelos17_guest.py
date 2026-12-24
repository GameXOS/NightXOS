"""Package a verified local PixelOS 17 guest image, without modifying runtime."""
import argparse
import json
import re
from pathlib import Path
from package_night_system import package

def validate(metadata):
    if metadata.get("base") != "PixelOS 17" or metadata.get("runtime") != "OneOS 0.5.79":
        raise ValueError("Unexpected guest base or runtime")
    if metadata.get("overlay") != "overlays_pixelos_onyx_r13":
        raise ValueError("Unexpected overlay package")
    for key in ("image_sha256", "overlay_sha256"):
        if not re.fullmatch(r"[0-9a-f]{64}", str(metadata.get(key, ""))):
            raise ValueError("Missing pinned digest: " + key)
    if not isinstance(metadata.get("license_reference"), str) or not metadata["license_reference"].strip():
        raise ValueError("Missing license reference")

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--metadata", required=True)
    parser.add_argument("--source", required=True)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()
    metadata = json.loads(Path(args.metadata).read_text())
    validate(metadata)
    package(args.source, args.output, metadata["image_sha256"])
    print("Guest image packaged; runtime compatibility and boot remain unverified.")
