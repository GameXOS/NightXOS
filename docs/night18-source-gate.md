# Android 18 source gate

Status: blocked pending a verified Android 18 source revision and redistribution review.

Official references:
- https://source.android.com/docs/setup/download
- https://source.android.com/docs/setup/start
- https://source.android.com/docs/devices/cuttlefish/get-started

The OneOS v0.5.79 source license does not establish redistribution rights for the Pixel factory image or every overlay binary. Keep upstream notices. Do not publish a modified proprietary image without component-level permission.

For a native virtual build, use a verified AOSP manifest revision, record repo manifest -r, select the corresponding Cuttlefish product, integrate vendor/nightx/night_apps.mk via the product configuration, and build with m. Confirm Android 18 from actual build metadata, verify installed NightLauncher and NightBranding, retain license notices and package actual system and product outputs using tools/package_night_system.py. Use host tools from the same build for virtual testing. This path is separate from OneOS guest compatibility.

Do not substitute Android 17, disable SELinux or alter verified boot/recovery. Do not publish until source and artifact provenance, redistribution rights and virtual boot checks pass. No physical device compatibility is implied.

## Verified guest input

CI https://github.com/GameXOS/NightXOS/actions/runs/51642414729 passed download, SHA-256 and gzip checks for OneOS_Pixel7_Android18_DP21.img.gz. Published digest: ee241b04ddaf599c4a4f0458279fd810d87d129377bc33a0019896ac2cdba95e. This is an upstream guest image, not a native Cuttlefish build. No redistribution clearance or boot result is implied.
