# Galaxy A37 ROM source review

Status: experimental, not a validated build target.

- SM-A376B / a37x / s5e8845: community device report at https://github.com/tiann/iDroid/discussions/680.
- OneOS lists SM-A376 as untested: https://github.com/fahadalijaved/OneOS/blob/main/docs/download-images.md.
- Related A55 device tree: https://github.com/exynos1480/android_device_samsung_a55x (reference only, not interchangeable).
- PixelOS manifest: https://github.com/PixelOS-AOSP/android_manifest, seventeen-qpr2.

No matching A37 PixelOS device tree, kernel configuration, vendor dependencies or product makefile has been verified. Do not substitute A55 sources or mark the A37 as bootable. Obtain exact licensed device sources and verify their dependencies, VINTF, partition layout and security configuration before compiling a device build. Dedicated runner availability and API 37 SDK remain unresolved. No physical flashing or release is authorized by this review.

## Owner-reported guest compatibility (2026-12-24)
The project owner reports successful PixelOS 17 and 18 boots through OneOS on SM-A376B/DS. This is user-reported guest compatibility, not independent native ROM validation. Prefer preserving the host kernel and existing runtime; require exact guest image hashes, runtime version and reproducible logs before promoting support. Community report identifies Android 17 kernel 6.1.162; Samsung evaluation confirms 6.1 family: https://www.commoncriteriaportal.org/nfs/ccpfiles/files/epfiles/st_vid11711-vr.pdf . Exact firmware kernel source remains unverified; official source portal: https://opensource.samsung.com/ .
