import hashlib,json
from pathlib import Path
apk=Path("dist/OneOS-0.5.79.4.apk")
data=dict(versionCode=227,versionName="0.5.79.4",bytes=apk.stat().st_size,
          sha256=hashlib.sha256(apk.read_bytes()).hexdigest(),
          apk="https://github.com/GameXOS/NightXOS/releases/download/v0.5.79.4/"+apk.name,
          notes="LineageOS 24 artık uygulamada doğrudan NightXOS GitHub Releases üzerinden indirilir.")
Path('dist/update.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
