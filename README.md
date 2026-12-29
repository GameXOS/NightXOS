# NIGHTXOS · OneOS tabanlı deneysel dal

Bu bağımsız dal NightXOS e36481c kaynakları ile [OneOS 9c8fb94](https://github.com/fahadalijaved/OneOS/tree/9c8fb943bc66fb1c1ef8a6d5259b36e3eb9dec09) ağacını içerir. OneOS lisansı ve atıfları oneos/ içinde korunmuştur. Ana uygulama, Probe ve misafir uygulamasının görünen adı NIGHTXOS olarak değişti. Paket kimlikleri aynı olduğundan farklı imzalı OneOS kurulumuyla çakışabilir. Profil ve güvenlik kontrolleri, sistem düzenleri ve imajlar değişmedi. NightXOS uygulamaları misafir imajlarına henüz entegre edilmedi. Bu daldan açılış doğrulanmadı.

- [Derleme ve bağımlılıklar](oneos/app-android/README.md) · [Cihaz ve imaj eşleşmeleri](oneos/docs/download-images.md)
- [İmaj kataloğu](guest-images/) içinde 23 kaynak kaydı bulunur. listed alanı güncel rehberdeki 20 imajı belirtir. Arşiv kayıtları cihaz desteği anlamına gelmez.
- Linux üzerinde Python 3.11+, curl ve e2fsprogs ile normal kullanıcı olarak çalıştırın. Büyük bir diskte proje kökünden `python3 guest-images/extract.py OneOS_LineageOS24_OnePlus15` komutu tek bir imajı işler. Tümü için klasör adının yerine `all` kullanılır. Sıkıştırılmış arşiv, ham imaj ve dosyalar ayrı tutulur. Yalnız Hugging Face arşivleri 102,5 GB tutar.
- Araç SHA-256 denetimi yapar ve ext dosya sistemini debugfs ile okur. root/ yalnızca inceleme içindir. Android sahipliği, SELinux etiketleri ve özel dosyalar korunmayabilir. Yeniden paketlemek için kullanmayın. Ham dosyalar Git kapsamı dışındadır.
- [LineageOS inceleme kaydı](guest-images/OneOS_LineageOS24_OnePlus15/inspection.json) ve [dosya listesi](guest-images/OneOS_LineageOS24_OnePlus15/files.sha256) gerçek çıkarma işleminden üretildi. Diğer 22 klasörde yalnızca kaynak bilgileri var.

## Ana daldan aktarılan proje açıklaması

# NightXOS

## 1.0 Experimental candidate

NightXOS currently provides Android application-level prototypes, not a bootable operating system image.

- Night Launcher: app grid, folders, dock, search, widgets, appearance controls and battery island.
- Night Settings: launcher preferences, local device diagnostics and update metadata checks.
- Separate lock screen preview, Control Center and Night UI applications.
- Boot animation asset.

Primary target: Samsung SM-A376B/DS. Primary guest base: Android 18 developer preview (OneOS pixel18 package set). PixelOS 17 remains an alternative. Owner reports successful guest boots through OneOS; native ROM compatibility, exact image digest, kernel/runtime integration and system-wide lock screen replacement remain unverified. Preserve the host kernel and recovery.

## Verification

Use GitHub Actions artifacts from successful runs only. The launcher workflow checks update policy, builds the debug APK, verifies its signature and package name, and prints SHA-256 checksums. Debug APKs are not production-signed releases.

Before publishing an experimental release, verify the candidate build, relevant companion app workflows and emulator smoke tests. Document any untested functionality. Do not publish an unverified system image or claim physical device compatibility.

## Roadmap

1.1 file manager, 1.2 gallery, 1.3 music, 1.4 App Center, 1.5 Game Space, 1.6 desktop mode, 1.7 update security, 1.8 experimental A15 compatibility, 1.9 emulator testing, 2.0 Experimental.

