# OneLineage Android 17 compatibility review

Source: https://github.com/GameXOS/OneLineage

Reviewed README blob `678cc1627d0e10b4885ed8be821174d193178e75`, manifest blob `7361a6279b3077451ed34b51f396b1ce993be4e9`, NOTICE blob `7f6626e0c63e5cfef6e7a5f20220556b1486c8ba`.

- OneLineage 5.7 targets SDK 34, minimum SDK 29. Its documented guest is LineageOS 23.2 / Android 16. APK compatibility is distinct from guest compatibility.
- NightXOS targets PixelOS 17 on SM-A376B/DS, SM-A155F, SM-A566B and SM-A566B/DS. No target guest boot evidence is established by this review.
- Existing framework, services, permission controller and audio binaries are version-specific; do not transplant them into Android 17. Review API/ABI, APEX, binder, graphics and audio compatibility in an isolated emulator using matching licensed sources.
- Preserve host security, credential isolation and data boundaries. No host security changes, physical device writes or privileged runtime execution in CI.
- Apache-2.0 source licensing is documented; third-party binaries and image redistribution require separate review.

Status: documentation review complete; runtime integration, Android 17 guest boot and release remain unverified. No installation authorized.
