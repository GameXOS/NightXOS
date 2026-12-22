# NightXOS 1.8.3 — Kernel compatibility

Reviewed 2026-12-22.

| Model | SoC | Upstream evidence |
|---|---|---|
| SM-A376B/DS | s5e8845 | Listed, untested |
| SM-A155F/DS | MT6789 | Other guest systems reported booting; hardware issues reported |
| SM-A566B/DS | s5e8855 | Pixel 9 Pro XL guest boot reported; not PixelOS 18 |

Sources: https://github.com/fahadalijaved/OneOS/blob/main/docs/devices.md and https://github.com/fahadalijaved/OneOS/blob/main/docs/download-images.md and https://fahadalijaved.github.io/OneOS/ . Community reports are not independent verification.

Night Settings reads host kernel release and architecture through Android Os.uname. No root or writes. PixelOS 18 boot compatibility, runtime licensing and exact firmware compatibility remain unverified for all targets. No system installation or release authorized by this report.
