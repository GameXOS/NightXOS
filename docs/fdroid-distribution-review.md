# NightXOS F-Droid distribution review

Upstream: fahadalijaved/OneOS at 9c8fb943bc66fb1c1ef8a6d5259b36e3eb9dec09.

Apache-2.0 covers the main work. Upstream NOTICE explicitly excludes OneLineage-derived scripts from its general permission. Confirm separate written redistribution permission for NightXOS and audit bundled payloads and dependencies. Preserve LICENSE, NOTICE, credits and modification notices.

Target manager application ID: `com.gamexos.nightxos`. Keep source namespace initially; audit manifest authorities, intents, explicit package names, scripts, guest/host return paths and package checks before changing the application ID. Preserve runtime safety gates. Verify release APK and emulator launch after migration. Existing installations under the upstream package ID will not receive an in-place update.

Public distribution remains blocked until the review is complete and the new package is verified. The existing signed index is a private test only.
