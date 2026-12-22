"""Package debug APKs for offline review, not system installation."""
import argparse
import hashlib
import json
import re
import subprocess
import zipfile
from pathlib import Path

PACKAGES = ("launcher", "ui", "cc")

def stage(output, tools, paths):
    records = []
    payloads = []
    for name, path in zip(PACKAGES, paths):
        subprocess.run([str(tools / "apksigner"), "verify", str(path)], check=True)
        badging = subprocess.check_output([str(tools / "aapt"), "dump", "badging", str(path)], text=True)
        match = re.search(r"^package: name='([^']+)'", badging, re.M)
        if not match or match.group(1) != "org.nightx." + name:
            raise ValueError("Unexpected APK identity")
        data = path.read_bytes()
        entry = "payload/" + name + ".apk"
        records.append({"package": match.group(1), "entry": entry, "sha256": hashlib.sha256(data).hexdigest(), "size": len(data)})
        payloads.append((entry, data))
    manifest = {"schema": 1, "debug_only": True, "installation_allowed": False, "privileged_permissions": False, "packages": records}
    with zipfile.ZipFile(output, "x", compression=zipfile.ZIP_STORED) as archive:
        for entry, data in payloads:
            archive.writestr(entry, data)
        archive.writestr("manifest.json", json.dumps(manifest, indent=2))
    with zipfile.ZipFile(output) as archive:
        if archive.testzip() is not None:
            raise ValueError("Corrupt bundle")
        for record in records:
            if hashlib.sha256(archive.read(record["entry"])).hexdigest() != record["sha256"]:
                raise ValueError("Digest mismatch")

if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("output", type=Path)
    p.add_argument("tools", type=Path)
    p.add_argument("apks", nargs=3, type=Path)
    a = p.parse_args()
    stage(a.output, a.tools, a.apks)
