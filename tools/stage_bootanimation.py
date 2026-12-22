"""Create a review-only payload, never modify a guest or host filesystem."""
import argparse
import hashlib
import json
import zipfile
from pathlib import Path
from build_bootanimation import validate

def stage(source, output):
    validate(source)
    data = source.read_bytes()
    manifest = {
        "schema": 1,
        "candidate_guest_path": "/system/media/bootanimation.zip",
        "sha256": hashlib.sha256(data).hexdigest(),
        "size": len(data),
        "guest_path_verified": False,
        "installation_allowed": False
    }
    if source.resolve() == output.resolve():
        raise ValueError("Output must differ from input")
    with zipfile.ZipFile(output, "x", compression=zipfile.ZIP_STORED) as archive:
        archive.writestr("payload/bootanimation.zip", data)
        archive.writestr("manifest.json", json.dumps(manifest, indent=2))
    with zipfile.ZipFile(output) as archive:
        if archive.testzip() is not None or hashlib.sha256(archive.read("payload/bootanimation.zip")).hexdigest() != manifest["sha256"]:
            raise ValueError("Payload integrity failure")
    return manifest

if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("source", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    print(json.dumps(stage(args.source, args.output), indent=2))
