# NightXOS A376B platform roadmap

Status: proposed migration, not a bootable image. Target SM-A376B/DS; verify exact hardware, region, firmware build and partition layout before selecting sources. Use a lawfully sourced PixelOS Android base as a candidate guest platform, not as NightXOS branding. Verify OneOS compatibility independently. Keep existing builds intact until a replacement is validated. Preserve kernel/runtime until a separate reviewed migration is approved.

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

## Current firmware target

[SM-A376B TUR BZL5](../firmware/a376/README.md) supersedes the historical BZK1 target below. Device-reported build CP2A.260605.016.A376BXXS8BZL5. Hardware validation pending.

## Revised target — 2026-12-24
User-reported device metadata: SM-A376B/DS, TUR, Android 17, AP A376BXXS7BZK1, CSC A376BOXM7BZK1, third firmware identifier A376BXXS7BZK1 (field not independently verified), security patch 2026-11-05. These are compatibility inputs, not verified firmware sources.

Review latest upstream OneOS application and corresponding source, release provenance and licenses before adapting a permitted fork. Preserve host Android and existing recovery safeguards. Evaluate repository-backed guest image selection and signed img.gz distribution in isolated emulator tests; do not alter device bootloader, bypass safeguards, suppress stock recovery or flash physical devices. No promise of boot success or absence of crashes. Record boot loops, failures, unsupported hardware and recovery behavior transparently. Emulator results do not establish physical device compatibility.

Prioritize signed OTA channel with anti-rollback, non-destructive update design, rollback-safe recovery and migration tests. Keep all previously planned apps, Night Store, official Google sign-in, NightID/Cloud, iOS-inspired original UI, five-second boot animation, Hello setup, settings and recovery UI prototype. Preserve licensed Play Store installations. Proposed automation cadence: every 30 minutes, through 2027-12-31, serialized changes, verified tests, English commits and Turkish reports. This document does not activate a scheduled task.
