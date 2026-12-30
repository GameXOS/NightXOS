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

## GitHub Actions ve IMG

nightxos-oneos dalındaki firmware/a376 değişiklikleri SamFW BZL5 TUR + OneOS IMG işini çalıştırır. guest.sh, Aurora v0.5.79.2 imajını geçici alanda açar, iki SHA-256 değerini ve ext4 dosya sistemini kontrol eder.

SAMFW_BZL5_URL Actions secret değeri varsa ranged.py doğrudan SamFW bağlantısından 9.698.681.050 baytlık BZL5 TUR ZIP64 arşivinin gerekli aralıklarını 16 MiB bloklarla okur. AP, BL, CP, CSC ve HOME_CSC özetleri önceki incelemedeki değerlerle karşılaştırılır. USERDATA işlenmez. Bağlantıyı depoya veya günlüklere yazmayın. Süresi dolan bağlantı için secret değerini yenileyip işi yeniden çalıştırın.

Secret yoksa Samsung kontrolü atlanır ve özette uyarı görünür. Yeşil sonuç tek başına firmware doğrulaması anlamına gelmez. Samsung bileşenleri misafir imajına eklenmez. Dosyalar yayımlanmaz.
