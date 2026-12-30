"""Bind OneOS to the existing v0.5.79.2 Aurora image."""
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
assert size == 1149144012
assert gz == "b1cacfc9990daa32ea7b2817837620c6981f081dfa25209be85934fc2f97b344"
assert raw == "dd1d3e8c8a9907d2d21b1f745efc28543083e2e0f2b25e648eb29688fae119d2"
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
change(model, "LineageOS 24, OnePlus 15 build", "NIGHTXOS · Aurora · Android 17")
change(model, "LineageOS 24 (Android 17) from the OnePlus 15. Experimental. Google apps come from One UI.", "NIGHTXOS ARM64 · NightXOS GitHub Releases · A376 + X610 boot untested.")
change(model, f'rawSha256 = "{raw}",\n        testedOn = "Galaxy Z Fold8 Ultra",', f'rawSha256 = "{raw}",\n        testedOn = null,')
change(model, 'downloadUrl = SHARED_FOLDER_URL,\n        sdk = 37,\n        buildId = "CP2A.260605.016",\n        gzName = "OneOS_LineageOS24_OnePlus15.img.gz"', 'downloadUrl = DownloadSources.AURORA_URL,\n        sdk = 37,\n        buildId = "CP2A.260605.016",\n        gzName = "OneOS_LineageOS24_OnePlus15.img.gz"')
for file in (model,next(src.rglob("ImagesTest.kt"))):
    key = "OneOS_LineageOS24_OnePlus15.img.gz"
    n = file.read_text().count(key)
    assert n
    change(file,key,archive.name,n)
for file in (src/"app/src/full/res").glob("values*/strings.xml"):
    assert 'name="app_name">OneOS Switch<' in file.read_text()
info = f"{archive.name} {size} {gz}\nraw {length} {raw}\n"
Path("lineage-pin.txt").write_text(info)
print(info)
doc = Path("oneos/docs/devices.json")
label = "LineageOS 24, OnePlus 15 build"
change(doc,label,"NIGHTXOS · Aurora · Android 17",doc.read_text().count(label))
res = src/"app/src/main/res"
change(res/"values/strings_model.xml",
       "LineageOS 24 (Android 17) from the OnePlus 15. Experimental. Google apps come from One UI.",
       "NIGHTXOS ARM64 · NightXOS GitHub Releases · A376 + X610 boot untested.")
tr = res/"values-tr/strings_model.xml"
line = next(s for s in tr.read_text().splitlines() if 'name="image_desc_lineage24_infiniti"' in s)
change(tr,line,'    <string name="image_desc_lineage24_infiniti">NIGHTXOS ARM64 · NightXOS GitHub Releases üzerinden indirilir. A376 + X610 üzerinde açılış denenmedi.</string>')

app = src/"app/build.gradle.kts"
change(app, 'versionName = "0.5.79"', 'versionName = "0.5.79.5"')
change(app, "versionCode = 223", "versionCode = 228")

# Keep the storage key, package set, and verified guest URL stable across updates.
change(model, 'name = "LineageOS 24"', 'name = "NIGHTXOS"')
change(model, 'shortName = "OnePlus 15"', 'shortName = "NIGHTXOS"')
tests = next(src.rglob("ImagesTest.kt"))
change(tests, '"LineageOS 24", Images.LINEAGE24.name', '"NIGHTXOS", Images.LINEAGE24.name')
change(tests, 'OnePlus 15', 'NIGHTXOS', tests.read_text().count('OnePlus 15'))
compat = next(src.rglob("CompatEvaluatorTest.kt"))
change(compat, 'LineageOS 24', 'NIGHTXOS', 2)
change(Path('oneos/switcher/assets/boot_status.sh'), "oneos_boot_name='LineageOS 24'", "oneos_boot_name='NIGHTXOS'")
for locale, description in {
    'ru': 'NIGHTXOS Aurora · Android 17 · Экспериментальная система',
    'b+zh+Hans': 'NIGHTXOS Aurora · Android 17 · 实验性系统',
    'b+zh+Hant': 'NIGHTXOS Aurora · Android 17 · 實驗性系統',
}.items():
    translated = res/f'values-{locale}/strings_model.xml'
    line = next(s for s in translated.read_text().splitlines() if 'name="image_desc_lineage24_infiniti"' in s)
    change(translated,line,f'    <string name="image_desc_lineage24_infiniti">{description}</string>')
