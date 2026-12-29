$ErrorActionPreference = "Stop"
$root = $env:ANDROID_HOME
if (!$root) { $root = "$env:LOCALAPPDATA\Android\Sdk" }
$adb = "$root\platform-tools\adb.exe"
$emu = "$root\emulator\emulator.exe"
$sdk = "$root\cmdline-tools\latest\bin\sdkmanager.bat"
$avd = "$root\cmdline-tools\latest\bin\avdmanager.bat"
$pkg = "system-images;android-37.0;google_apis_playstore;x86_64"
$name = "NightPC17"
if (!$env:ANDROID_AVD_HOME) { $env:ANDROID_AVD_HOME = "$env:USERPROFILE\.android\avd" }
New-Item -ItemType Directory -Force -Path $env:ANDROID_AVD_HOME | Out-Null
if (!(Test-Path $sdk)) { throw "Install Android SDK Command-line Tools (latest) in Android Studio." }
& $sdk "platform-tools" "emulator" $pkg
if ($LASTEXITCODE) { throw "Android 17 Play image installation failed." }
if (!((& $emu -list-avds) -contains $name)) {
  "no" | & $avd create avd -n $name -k $pkg
  if ($LASTEXITCODE) { throw "AVD creation failed" }
}
Add-Type -AssemblyName System.Windows.Forms
$area = [System.Windows.Forms.Screen]::PrimaryScreen.WorkingArea
$w = 2*[Math]::Floor($area.Width*0.44)
$h = 2*[Math]::Floor($area.Height*0.42)
$port = 5566
if (Get-NetTCPConnection -LocalPort $port,($port+1) -ErrorAction SilentlyContinue) { throw "Emulator port busy" }
$serial = "emulator-$port"
$proc = Start-Process $emu -ArgumentList "-avd $name -port $port -no-snapshot -skin ${w}x${h}" -PassThru
for ($i=0; $i -lt 180; $i++) {
  if ((& $adb -s $serial shell getprop sys.boot_completed 2>$null) -eq "1") { break }
  Start-Sleep 2
}
if ($i -eq 180) { throw "Android boot timed out" }
if ((& $adb -s $serial shell getprop ro.build.version.sdk) -ne "37") { throw "Unexpected API" }
& $adb -s $serial shell wm size "${w}x${h}"
& $adb -s $serial shell wm density 160
& $adb -s $serial install -r "$PSScriptRoot\out\Desktop.apk"
if ($LASTEXITCODE) { throw "APK installation failed" }
& $adb -s $serial shell cmd package set-home-activity org.nightxos.desktop/.Desktop
& $adb -s $serial shell am start -W -n org.nightxos.desktop/.Desktop
