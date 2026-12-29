# NIGHTXOS Aurora 0.2

[Deneysel APK](https://raw.githubusercontent.com/GameXOS/NightXOS/nightxos-oneos/aurora/Aurora.apk)

LineageOS oturumunda APK'yı kurun. Ayarlar → Uygulamalar → Varsayılan uygulamalar → Ana ekran uygulaması altında NIGHTXOS Aurora'yı seçin. Eski başlatıcıyı kaldırmanız gerekmez. Bu seçim yalnızca Android oturumundaki ana ekranı değiştirir. OneOS'un yeniden başlatma davranışını değiştirmez.

- Dock'a uygulama sabitlemek veya kaldırmak için simgeye basılı tutun. Küçük ekranlarda son eklenenler önceliklidir.
- Ctrl + Boşluk ile arama, Ctrl + K ile denetim, Ctrl + M ile ekran seçenekleri açılır. Esc panelleri kapatır. Paneli başlığından sürükleyin.
- TV simgesi sistemin kablosuz yansıtma ayarlarını açar. Bağlı bir sunum ekranı bildirildiğinde o ekranda ayrı bir Aurora penceresi açmayı deneyebilirsiniz. Miracast, video çıkışı ve pencereli uygulamalar işletim sistemi ve donanım desteği gerektirir.
- Denetim → Aurora güncellemeleri yalnızca Aurora sürümünü denetler. APK kurulumu kullanıcı onaylıdır. Bu test sürümünün anahtarı depoda yoktur. Yeni sürümler aynı anahtarla imzalanmalıdır.
- Bu başlatıcı Android uygulamalarını çalıştırır. Windows çalışma ortamı, sistem güncelleyicisi veya ürün yazılımı içermez.

## Derleme

JDK 21, Android platform 35 ve Build Tools 36.0.0 ile ANDROID_HOME ayarlayıp bash build.sh çalıştırın. out/Desktop.apk yerel test anahtarıyla imzalanır. out/debug.jks dosyasını paylaşmayın. Sürüm yayımlarken versionCode ile version.txt aynı olmalıdır.
