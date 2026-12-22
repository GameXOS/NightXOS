# NightXOS 1.8.9 system build

Status: BLOCKED. PixelOS upstream documents branch seventeen, not a verified eighteen build: https://github.com/PixelOS-AOSP/android_manifest . OneOS excludes third-party reuse of OneLineage-derived components: https://github.com/fahadalijaved/OneOS/blob/main/NOTICE . Guest image construction is external to OneOS: https://github.com/fahadalijaved/OneOS .

Required before actual build: reviewed immutable source manifest, authorized runtime, device-specific build target, verified toolchain, licensed inputs, reproducible build logs, output integrity and independent emulator boot evidence. Preserve host kernel and runtime. No image fabrication, installation, release or automatic execution. The CI preflight records blockers only; it is not a ROM compiler.
