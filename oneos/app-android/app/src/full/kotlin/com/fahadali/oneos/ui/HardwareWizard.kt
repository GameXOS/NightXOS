package com.fahadali.oneos.ui

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.input.InputManager
import android.hardware.usb.UsbManager
import android.media.AudioManager
import android.os.*
import android.os.storage.StorageManager
import android.provider.Settings
import android.view.InputDevice
import android.widget.*
import com.fahadali.oneos.core.model.Profiles
import java.io.File

/** Read-only Android inventory. Never treats Android features as Windows driver support. */
class HardwareWizard : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var report: TextView
    private var snapshot = ""
    private val poll = object : Runnable {
        override fun run() {
            val text = runCatching { inventory() }.getOrElse { "Tarama hatası · ${it.javaClass.simpleName}" }
            if (text != snapshot) {
                snapshot = text
                report.text = text
            }
            handler.postDelayed(this, 2000)
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val pad = (20 * resources.displayMetrics.density).toInt()
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(14, 22, 42))
            setPadding(pad, pad, pad, pad)
        }
        body.setOnApplyWindowInsetsListener { v, i ->
            val b = i.getInsets(android.view.WindowInsets.Type.systemBars())
            v.setPadding(pad+b.left, pad+b.top, pad+b.right, pad+b.bottom)
            i
        }
        fun label(value: String, size: Float) = TextView(this).apply {
            text = value
            textSize = size
            setTextColor(Color.rgb(219, 235, 255))
            setLineSpacing(4f, 1.12f)
            setPadding(0, pad/2, 0, pad/2)
            body.addView(this)
        }
        label("NIGHTXOS   /   Setup Wizard", 23f)
        label("Android donanım taraması · 2 saniyede bir yenilenir. Windows 11 için UEFI ve sürücüler doğrulanmadı. Kurulum kapalı.", 15f)
        report = label("", 16f)
        fun button(title: String, action: () -> Unit) {
            body.addView(Button(this).apply {
                text = title
                isAllCaps = false
                setOnClickListener { action() }
            })
        }
        button("Ses ayarları") { settings(Settings.ACTION_SOUND_SETTINGS) }
        button("Ekran ve parlaklık") { settings(Settings.ACTION_DISPLAY_SETTINGS) }
        button("Depolama ayarları") { settings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }
        button("Raporu cihaz klasörüne kaydet") {
            runCatching {
                val dir = File(filesDir, "hardware/" + Build.MODEL.replace(Regex("[^A-Za-z0-9_-]"), "_"))
                dir.mkdirs()
                File(dir, "android.txt").writeText(snapshot)
            }.onSuccess { notice("Uygulamanın özel klasörüne kaydedildi") }.onFailure { notice("Kaydedilemedi") }
        }
        button("Raporu USB, SD veya Dosyalar’a aktar") {
            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "text/plain"
                putExtra(Intent.EXTRA_TITLE, "NightXOS-hardware.txt")
            }
            runCatching { startActivityForResult(intent, 17) }.onFailure { notice("Dosya seçici bulunamadı") }
        }
        button("Kapat") { finish() }
        setContentView(ScrollView(this).apply { addView(body) })
    }

    private fun notice(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    private fun settings(action: String) {
        runCatching { startActivity(Intent(action)) }.onFailure { notice("Ayar kullanılamıyor") }
    }

    @Deprecated("System file picker result")
    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (request != 17 || result != RESULT_OK) return
        val target = data?.data ?: return
        runCatching {
            checkNotNull(contentResolver.openOutputStream(target)).bufferedWriter().use { it.write(snapshot) }
        }.onSuccess { notice("Rapor aktarıldı") }.onFailure { notice("Rapor yazılamadı") }
    }

    override fun onResume() { super.onResume(); poll.run() }
    override fun onPause() { handler.removeCallbacks(poll); super.onPause() }

    private fun inventory() = buildString {
        val hit = Profiles.resolve(Build.MODEL, Build.DEVICE, Build.SOC_MODEL, Profiles.RELEASE)
        val profile = hit.profile
        appendLine("01   CİHAZ")
        appendLine("${Build.MODEL} · ${Build.DEVICE} · ${Build.SOC_MODEL}")
        appendLine("Android ${Build.VERSION.RELEASE} · ${Build.SUPPORTED_ABIS.joinToString()}")
        appendLine(profile?.label ?: "Kesin profil eşleşmesi yok")
        if (profile != null) appendLine("OneOS kataloğu · " + profile.images().joinToString { it.name })
        if (hit.mismatches.isNotEmpty()) appendLine(hit.mismatches.joinToString())
        val screen = windowManager.currentWindowMetrics.bounds
        appendLine("Pencere ${screen.width()} × ${screen.height()}")
        appendLine("\n02   USB / OTG")
        val devices = getSystemService(UsbManager::class.java)?.deviceList.orEmpty()
        if (devices.isEmpty()) appendLine("Görünür USB aygıtı yok")
        devices.values.sortedBy { it.deviceId }.forEach { d ->
            val classes = (0 until d.interfaceCount).map { d.getInterface(it).interfaceClass }.distinct()
            appendLine("%04X:%04X · ".format(d.vendorId, d.productId) + classes.joinToString {
                when(it) { 3 -> "HID"; 8 -> "Depolama"; 1 -> "Ses"; else -> "Sınıf $it" }
            })
        }
        appendLine("\n03   GİRİŞ")
        val inputs = getSystemService(InputManager::class.java)
        inputs?.inputDeviceIds?.forEach { id ->
            val d = inputs.getInputDevice(id) ?: return@forEach
            if (!d.isVirtual) {
                val types = listOf(InputDevice.SOURCE_KEYBOARD to "Klavye", InputDevice.SOURCE_MOUSE to "Fare",
                    InputDevice.SOURCE_TOUCHSCREEN to "Dokunmatik", InputDevice.SOURCE_STYLUS to "Kalem",
                    InputDevice.SOURCE_TOUCHPAD to "Touchpad").filter { d.supportsSource(it.first) }
                appendLine(d.name + " · " + types.joinToString { it.second }.ifEmpty { "Diğer" })
            }
        }
        appendLine("\n04   DEPOLAMA")
        getSystemService(StorageManager::class.java)?.storageVolumes?.forEach { v ->
            val kind = if (v.isPrimary) "Birincil" else if (v.isRemovable) "Çıkarılabilir" else "Dahili"
            appendLine("$kind · ${v.getDescription(this@HardwareWizard)} · ${v.state}")
        }
        appendLine("\n05   ANDROID ÖZELLİKLERİ")
        for ((feature, title) in listOf(PackageManager.FEATURE_USB_HOST to "USB host",
            PackageManager.FEATURE_FINGERPRINT to "Parmak izi", PackageManager.FEATURE_FACE to "Yüz",
            PackageManager.FEATURE_TOUCHSCREEN to "Dokunmatik")) {
            appendLine("$title · " + if (packageManager.hasSystemFeature(feature)) "Bildirildi" else "Bildirilmedi")
        }
        val audio = getSystemService(AudioManager::class.java)
        if (audio != null) appendLine("Medya sesi · ${audio.getStreamVolume(3)}/${audio.getStreamMaxVolume(3)}")
        appendLine("Şarj · " + if (getSystemService(BatteryManager::class.java)?.isCharging == true) "Aktif" else "Aktif değil")
    }
}
