import hashlib,json
from pathlib import Path
apk=Path("dist/OneOS-0.5.79.3.apk")
data=dict(versionCode=226,versionName="0.5.79.3",bytes=apk.stat().st_size,
          sha256=hashlib.sha256(apk.read_bytes()).hexdigest(),
          apk="https://github.com/GameXOS/NightXOS/releases/download/v0.5.79.3/"+apk.name,
          notes="OneOS Switch artık tek simgeyle açılıyor. Mevcut Aurora imajı değişmedi.")
Path('dist/update.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
