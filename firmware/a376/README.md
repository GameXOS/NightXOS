# SM-A376B/DS Türkiye • Android 17

Hedef yapım numarası `CP2A.260605.016.A376BXXS8BZL5`. [Samsung TUR güncelleme kaydı](https://doc.samsungmobile.com/SM-A376B/TUR/doc.html) ve [paket listesi](https://samfrew.com/download/Galaxy__A37__5G__/mw30/TUR/A376BXXS8BZL5/A376BOXM8BZL5) temel alındı. Beklenen CP ve CSC değerleri katalogdan geliyor. Telefon üzerinden ayrıca doğrulanmalı. OXM birden fazla bölge içerir.

## Salt okunur inceleme

Bu klasörde Python 3.9 veya üzeriyle çalıştırılır. Orijinal ZIP dosyasını depo dışında tutun.

```sh
python3 -B -m unittest -v
python3 -B inventory.py /path/to/SM-A376B_2_20261209043851_v1pm8rw7yb_fac.zip \
  --ap A376BXXS8BZL5 --cp A376BXXS8BZL5 --csc A376BOXM8BZL5
```

Araç AP, BL, CP ve CSC arşivlerinin adlarını kontrol eder. HOME_CSC varsa ayrıca listeler. Bileşenlerin SHA-256 özetlerini ve TAR içerik boyutlarını raporlar. Samsung imzasını, MD5 son ekini veya bölüm uyumunu doğrulamaz. BZK1 kabul edilmez. Testler sentetik arşiv kullanır.

## Tam kurulum öncesi açık kontroller

- Orijinal paketin kaynağı ve bütünlüğü, bölüm düzeni, boot, vendor_boot, super, AVB ve kurtarma yolu doğrulanmalı.
- OneOS misafir imajı ana sistemin çekirdeğine ve cihaz servislerine bağlı. Bağımsız açılış için çekirdek, cihaz ağacı, vendor ve VINTF uyumu incelenmeli.
- Fiziksel cihazda yeniden başlatma, şifreli depolama, çift SIM, arama, mobil veri, Wi-Fi, Bluetooth, GPS, kamera, mikrofon, ses, dokunmatik, parmak izi, USB, şarj, sıcaklık, uyku ve güncelleme sonrası açılış sınanmalı.

Bu kontroller tamamlanmadı. Misafir imajını Odin AP alanına yüklemeyin.

## GitHub Actions ile SamFW incelemesi

`nightxos-oneos` dalında `samfw.py` veya `.github/workflows/samfw-bzl5.yml` değiştiğinde **SamFW BZL5 TUR** çalışır. Depo yöneticisi güncel HTTPS indirme bağlantısını Actions repository secret olarak `SAMFW_BZL5_URL` adıyla ekleyebilir. Süreli bağlantıyı dosya, issue veya iş günlüğüne yapıştırmayın. Yeni bağlantı eklendikten sonra bu özelliği içeren çalıştırmayı **Re-run jobs** ile tekrar başlatın.

Bağlantı tanımlanmazsa SamFW model sayfası kontrol edilir. HTTP 403, doğrulama sayfası veya uygun ZIP bulunmaması durumunda işlem durur. Tarayıcı oturumuna bağlı bir bağlantı başka bir makinede çalışmayabilir.

Çalıştırıcı geçici ZIP dosyasından AP, BL, CP, CSC ve varsa HOME_CSC içeriklerini okur. Başarılı çalıştırmanın herkese açık günlüğünde bu bileşenlerin boyutları ve SHA-256 değerleri bulunur. ZIP ve bileşenler artifact veya release olarak yayımlanmaz. USERDATA incelemeye dahil değildir.
