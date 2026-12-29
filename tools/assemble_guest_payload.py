"""Create a staging tree from independently built NightXOS components."""
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import zipfile

FILES = {
    "launcher": "app/NightLauncher/NightLauncher.apk",
    "ui": "app/NightUI/NightUI.apk",
    "cc": "app/NightControlCenter/NightControlCenter.apk",
    "boot": "media/bootanimation.zip",
}

def assemble(inputs, output):
    for name in FILES:
        with zipfile.ZipFile(inputs[name]) as archive:
            if archive.testzip() is not None:
                raise ValueError("Corrupt archive: " + name)
            required = "desc.txt" if name == "boot" else "AndroidManifest.xml"
            if required not in archive.namelist():
                raise ValueError("Missing archive entry: " + required)
    output.mkdir(parents=True, exist_ok=False)
    records = []
    for name, relative in FILES.items():
        dest = output / "system" / relative
        dest.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(inputs[name], dest)
        records.append({"path": str(dest.relative_to(output)), "sha256": hashlib.sha256(dest.read_bytes()).hexdigest()})
    (output / "manifest.json").write_text(json.dumps({"files": records, "staging_only": True, "image_modified": False, "installation_allowed": False}, indent=2))

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    for name in FILES:
        parser.add_argument("--" + name, required=True, type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = vars(parser.parse_args())
    output = args.pop("output")
    assemble(args, output)
