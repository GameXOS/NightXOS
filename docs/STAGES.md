# NightXOS staged release gates

Status: Experimental — Boot Not Verified. Target: SM-A376B/DS, TUR, Android 17, A376BXXS7BZK1 / A376BOXM7BZK1 / A376BXXS7BZK1, 2026-11-05 security patch. Target is not a verified runtime; README currently identifies Android 18 preview as the primary guest.

Baseline: 8d079b5da3a868ea8fef164cee614b3a3b47161b; 13 push workflows reported success on 2026-12-31. This is not evidence of native boot or production signing.

| Stage | Gate | Status |
|---|---|---|
| 1 OTA | Signed release, trusted key, digest, downgrade rejection, data preservation evidence | In progress |
| 2 Recovery | Diagnostics and repair review; stock recovery preserved | Pending |
| 3 Boot | Five-second animation validation | Pending |
| 4 Setup | Hello, official Google sign-in, NightID, NightCloud | Pending |
| 5 Store | Real catalog and verified packages | Pending |
| 6 Settings | Functional settings | Pending |
| 7 Launcher | UI and gesture regression | Pending |
| 8 Applications | Built-in app integration | Pending |
| 9 Cloud | Backup, restore and sync tests | Pending |
| 10 Companion projects | Compatibility regression | Pending |
| 11 Play Store | Preserve licensed installations | Pending |
| 12 Quality | Performance, security and crash regression | Pending |

Stage 1: read-only verifier checks Ed25519, SHA-256, model and increasing version. Production signing, trusted key provisioning, end-to-end data preservation and target ROM boot remain unverified. OneOS and OneLineage LICENSE files were accessible and identify Apache-2.0. However, OneOS NOTICE (reviewed 2027-01-02) describes its OneLineage-derived session scripts as subject to a separate permission limited to OneOS. Do not infer NightXOS redistribution rights from that permission. Record the upstream revision, component-level license, attribution and scope of the owner-reported separate NightXOS permission before importing affected files. See https://github.com/fahadalijaved/OneOS/blob/main/NOTICE and https://github.com/WeWaffles/OneLineage/blob/main/LICENSE. The conflicting upstream statements require clarification; do not mark the source gate complete. No physical flashing or security bypass. Record commit, CI run links and test scope before advancing. Do not equate application emulator tests with native device boot.
