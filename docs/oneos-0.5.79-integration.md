# OneOS integration candidate

Upstream: https://github.com/fahadalijaved/OneOS
Release: v0.5.79 (09593ac), published 2026-12-21.
License: Apache-2.0; retain upstream LICENSE, NOTICE, CREDITS and component-specific terms.

NightXOS must pair its independently built image with the exact image digest, byte size, filesystem format and compatible app/runtime version. The upstream full APK requires matching overlay inputs not distributed in the source repository. Do not substitute overlays from another image or disable validation. The upstream APK is not yet a NightXOS-compatible APK.

CI acceptance: verify source revision, license inventory, APK signature, image digest, and matching compatibility metadata. Test only in isolated build/emulator environments. No physical device deployment or host security changes. Until these checks and guest boot tests pass, mark integration experimental and blocked for release.

## Primary guest base
Use Android 18 developer preview (upstream pixel18 package set, overlays_pixel18_panther_r11) as the primary experimental guest. PixelOS 17 remains an alternative; package sets are not interchangeable. Require the exact licensed guest image and matching runtime overlay hashes before packaging or boot validation.
