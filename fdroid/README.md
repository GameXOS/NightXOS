# NightXOS F-Droid repository

Experimental independent repository (not the official F-Droid catalog).

Repository URL after successful deployment:
https://gamexos.github.io/NightXOS/fdroid/repo

## Maintainer setup

- Enable GitHub Pages with GitHub Actions as the source. This workflow owns the Pages deployment; do not run it if an existing site would be replaced.
- Create and securely back up a dedicated persistent repository signing keystore (PKCS12). Configure repository Actions secrets FDROID_KEYSTORE_B64, FDROID_STOREPASS, FDROID_KEYPASS and FDROID_KEYALIAS. Never commit the keystore or passwords.
- Publish a GitHub release containing the complete intended APK catalog (NightHome, NightChat, NightGram when verified). Use production-signed APKs, consistent app signing keys and increasing version codes. Do not include debug APKs.
- Run the Publish NightXOS F-Droid repository workflow with that release tag. Every deployment replaces the previous catalog; include all APK versions intended to remain available.
- After successful deployment, verify the repository signing certificate SHA-256 fingerprint independently and test adding the repository and updating an app in F-Droid.

Repository index signing is separate from APK signing. This workflow does not build or re-sign APKs. It is manually triggered to avoid replacing a site or catalog unintentionally.

Status: implementation added; deployment and client compatibility not yet verified.
