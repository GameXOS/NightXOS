# NightXOS 1.8.2 — upstream integration review

Reviewed 2026-12-22. Target: PixelOS 18 guest through OneOS; not a verified bootable system.

## Evidence
- https://github.com/fahadalijaved/OneOS/blob/main/README.md : guest runs on existing host kernel, not an independent kernel. Upstream warns of data loss.
- https://github.com/fahadalijaved/OneOS/blob/main/NOTICE and CREDITS.md : original OneOS code Apache-2.0; OneLineage-derived code has publication-specific permission, not third-party reuse rights.
- MysticGSI is a separate Apache-2.0 project; individual image contents need separate rights review.
- https://github.com/PixelOS-AOSP : public ROM organization. Its older manifest repository is archived on Android 15; this does not establish availability of PixelOS 18.
- https://github.com/fahadalijaved/OneOS/releases : upstream reports PixelOS support on some devices; no verified PixelOS 18 artifact or exact target compatibility established by this review.

## Release gates
Do not copy restricted runtime files or distribute vendor images. Require explicit reuse permission, immutable source revisions, image provenance, redistribution rights and SHA-256 before integration. No physical device writes, security bypass or changes to kernel/runtime.

## 1.8.3 read-only compatibility review
Record exact model, ABI, reported kernel version, Android API and available upstream compatibility evidence. Compare A376B/DS (primary), A155F/DS and A566B/DS (experimental) independently. Unknown capabilities remain unknown; identity match is not boot compatibility. Preserve host protections. Generic emulator tests cover application behavior only; they cannot prove Samsung hardware or guest boot compatibility.

## Status
1.8.1 launcher and boot animation CI passed. 1.8.2 documentation only. PixelOS 18 image, runtime permission, device-specific boot and full system integration remain blocked pending evidence. No image or release produced.
