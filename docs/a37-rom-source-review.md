# Galaxy A37 ROM source review

Status: experimental, not a validated build target.

- SM-A376B / a37x / s5e8845: community device report at https://github.com/tiann/iDroid/discussions/680.
- OneOS lists SM-A376 as untested: https://github.com/fahadalijaved/OneOS/blob/main/docs/download-images.md.
- Related A55 device tree: https://github.com/exynos1480/android_device_samsung_a55x (reference only, not interchangeable).
- PixelOS manifest: https://github.com/PixelOS-AOSP/android_manifest, seventeen-qpr2.

No matching A37 PixelOS device tree, kernel configuration, vendor dependencies or product makefile has been verified. Do not substitute A55 sources or mark the A37 as bootable. Obtain exact licensed device sources and verify their dependencies, VINTF, partition layout and security configuration before compiling a device build. Dedicated runner availability and API 37 SDK remain unresolved. No physical flashing or release is authorized by this review.
