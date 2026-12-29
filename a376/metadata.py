import hashlib,json
from pathlib import Path
apk=Path("dist/OneOS-0.5.79.1.apk")
data=dict(versionCode=224,versionName="0.5.79.1",bytes=apk.stat().st_size,
          sha256=hashlib.sha256(apk.read_bytes()).hexdigest(),
          apk="https://github.com/GameXOS/NightXOS/releases/download/v0.5.79.1/"+apk.name,
          systems="lineage24-infiniti",notes="Aurora Android 17 · SM-X610 + SM-A376 · Yeni imajı ayrıca seçin.")
Path('dist/update.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
