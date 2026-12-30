import hashlib,json
from pathlib import Path
apk=Path("dist/OneOS-0.5.79.5.apk")
data=dict(versionCode=228,versionName="0.5.79.5",bytes=apk.stat().st_size,
          sha256=hashlib.sha256(apk.read_bytes()).hexdigest(),
          apk="https://github.com/GameXOS/NightXOS/releases/download/v0.5.79.5/"+apk.name,
          notes="NIGHTXOS kartı, telefon ve tablet görselleri ve sistem başlığı yenilendi. Mevcut imaj korunuyor.")
Path('dist/update.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n')
