# NightXOS A376B platform roadmap

Status: proposed migration, not a bootable image. Target SM-A376B/DS; verify exact hardware, region, firmware build and partition layout before selecting sources. Do not assume PixelOS compatibility. Keep existing builds intact until a replacement is validated. Preserve kernel/runtime until a separate reviewed migration is approved.

## Application suite
Retain NightHome, NightChat, NightGram, NightEngine, NightGraphics, Night Performance Center, Night Files, Night Gallery, Night Music, Night App Center, Night Game Space, Night Desktop and existing modules. Audit repository inventory before adding duplicates. Keep Play Store where already lawfully provided; do not redistribute proprietary Google or Samsung packages without permission.

Implement original Android applications with shared translucent surfaces, accessible typography, original icons, consistent navigation and reduced-motion support. Proposed suite: Phone, Contacts, Messages, Camera, Photos, Files, Browser, Mail, Calendar, Clock, Weather, Notes, Reminders, Maps, Music, Podcasts, Books, Calculator, Voice Recorder, Health (local and optional), Wallet (no fake payments), Settings, App Center, Find Devices (consent only), Setup Wizard and Cloud. Audit actual platform app availability separately; this is not a verified Apple app inventory. Use real Android APIs, permission checks and explicit unsupported states.

## NightID and Cloud
Preserve existing Supabase integration. Verify project endpoint and auth architecture before changes. Use scoped per-user access policies, secure session storage, explicit backup opt-in, encrypted transport, restore preview, deletion/export controls, and no secrets in repository. Do not collect contacts, health, location or media by default. Keep messaging E2EE separate from cloud backups; never claim E2EE without verification. Setup Wizard must support offline setup and optional account sign-in.

## Platform and recovery gates
Inventory official device-specific firmware metadata and applicable source licenses. Record build identifiers, hashes, boot image format, partition topology, AVB and recovery architecture from verified sources. No unlicensed firmware redistribution, fabricated image, security bypass, physical flashing or claimed hardware test. Recovery UI prototype may be developed separately with reboot, diagnostics and backup/restore concepts; destructive operations require explicit confirmation and verified implementation. Hardware key behavior and TWRP compatibility are unverified; do not assume a dedicated recovery partition or a particular key combination. Require reproducible build, image validation, emulator tests where applicable and independent device compatibility review before any experimental release.

## Sequence
1. Finish launcher and lockscreen within Android security boundaries.
2. Shared design tokens and app inventory; migrate one app at a time with tests.
3. NightID, Cloud and Setup Wizard integration.
4. Read-only A376B platform feasibility and licensing review.
5. Recovery prototype and build validation, only after verified platform prerequisites.
