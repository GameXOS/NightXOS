"""Bind the dedicated 0.5.79 build to the verified Night PC17 ARM64 artifact."""
import gzip
import hashlib
from pathlib import Path

src = Path("oneos/app-android")
archive = Path("guest/NIGHTXOS-Aurora-Lineage24.img.gz")
def measure(stream):
    h = hashlib.sha256()
    size = 0
    with stream:
        while chunk := stream.read(1024*1024):
            h.update(chunk)
            size += len(chunk)
    return size, h.hexdigest()

size, gz = measure(archive.open("rb"))
length, raw = measure(gzip.open(archive))
assert length == 2327068672
assert (size, gz) == measure(Path("pc17/out/NIGHTXOS-arm64-experimental.img.gz").open("rb"))
assert (length, raw) == measure(Path("pc17/out/Lineage17.img").open("rb"))
old = "f1ce7c1add2dae73c681b29ccb86068864d5f42886bc1c22d249891f3bdf6261"
def change(file, before, after, count=1):
    text = file.read_text()
    assert text.count(before) == count, (file, before)
    file.write_text(text.replace(before, after))

model = next(src.rglob("Images.kt"))
shell = src/"app/src/full/assets/root/oneos_root.sh"
assert '"tab-s9-fe-plus lineage24-infiniti") echo lineage ;;' in shell.read_text()
assert '"a37 lineage24-infiniti") echo lineage ;;' in shell.read_text()
for file in (model,shell,src/"packages/patch-sources.json"):
    change(file, old, raw)
change(model, "1_076_352_597L", f"{size}L")
change(model, "20fdf29d8dae4579b28608b7d94b6355cc720964994a4c130d34bb6568354c33", gz)
change(model, "LineageOS 24, OnePlus 15 build", "LineageOS 24 · NIGHTXOS Aurora A376 + X610 (local)")
change(model, "LineageOS 24 (Android 17) from the OnePlus 15. Experimental. Google apps come from One UI.", "NIGHTXOS ARM64 · Local file only · A376 + X610 boot untested.")
change(model, f'rawSha256 = "{raw}",\n        testedOn = "Galaxy Z Fold8 Ultra",', f'rawSha256 = "{raw}",\n        testedOn = null,')
for file in (model,next(src.rglob("ImagesTest.kt"))):
    key = "OneOS_LineageOS24_OnePlus15.img.gz"
    n = file.read_text().count(key)
    assert n
    change(file,key,archive.name,n)
for file in (src/"app/src/full/res").glob("values*/strings.xml"):
    text=file.read_text().replace('name="app_name">OneOS<','name="app_name">NIGHTXOS A376 + X610<')
    file.write_text(text)
info = f"{archive.name} {size} {gz}\nraw {length} {raw}\n"
Path("lineage-pin.txt").write_text(info)
print(info)
doc = Path("oneos/docs/devices.json")
label = "LineageOS 24, OnePlus 15 build"
change(doc,label,"LineageOS 24 · NIGHTXOS Aurora A376 + X610 (local)",doc.read_text().count(label))
res = src/"app/src/main/res"
change(res/"values/strings_model.xml",
       "LineageOS 24 (Android 17) from the OnePlus 15. Experimental. Google apps come from One UI.",
       "NIGHTXOS ARM64 · Local file only · A376 + X610 boot untested.")
tr = res/"values-tr/strings_model.xml"
line = next(s for s in tr.read_text().splitlines() if 'name="image_desc_lineage24_infiniti"' in s)
change(tr,line,'    <string name="image_desc_lineage24_infiniti">NIGHTXOS ARM64 · İndirilen dosyayı seçin. A376 + X610 üzerinde açılış denenmedi.</string>')

app = src/"app/build.gradle.kts"
change(app, 'versionName = "0.5.79"', 'versionName = "0.5.79.1"')
change(app, "versionCode = 223", "versionCode = 224")
