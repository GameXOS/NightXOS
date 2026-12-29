# NightXOS

## 1.0 Experimental candidate

NightXOS currently provides Android application-level prototypes, not a bootable operating system image.

- Night Launcher: app grid, folders, dock, search, widgets, appearance controls and battery island.
- Night Settings: launcher preferences, local device diagnostics and update metadata checks.
- Separate lock screen preview, Control Center and Night UI applications.
- Boot animation asset.

Primary target: Samsung SM-A376B/DS. Primary guest base: Android 18 developer preview (OneOS pixel18 package set). PixelOS 17 remains an alternative. Owner reports successful guest boots through OneOS; native ROM compatibility, exact image digest, kernel/runtime integration and system-wide lock screen replacement remain unverified. Preserve the host kernel and recovery.

## Verification

Use GitHub Actions artifacts from successful runs only. The launcher workflow checks update policy, builds the debug APK, verifies its signature and package name, and prints SHA-256 checksums. Debug APKs are not production-signed releases.

Before publishing an experimental release, verify the candidate build, relevant companion app workflows and emulator smoke tests. Document any untested functionality. Do not publish an unverified system image or claim physical device compatibility.

## Roadmap

1.1 file manager, 1.2 gallery, 1.3 music, 1.4 App Center, 1.5 Game Space, 1.6 desktop mode, 1.7 update security, 1.8 experimental A15 compatibility, 1.9 emulator testing, 2.0 Experimental.

