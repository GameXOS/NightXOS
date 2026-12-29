# NightX Cloud 1.0 backend setup

1. Create a Supabase project under your authorized account.
2. In the SQL editor, apply the six files in supabase/migrations in ascending filename order to a new test project. Review each result before continuing. Do not rerun already applied migrations blindly.
3. Enable email authentication and email confirmation. Configure signup and recovery templates to include the six-digit {{ .Token }}. Configure SMTP and rate limits before public signup.
4. Set the site URL to https://gamexos.github.io/NightXOS/ and allow only intended redirect URLs.
5. Enable TOTP MFA. The security migration requires aal2 for NightX data access; enroll and verify before using storage.
6. Copy the project HTTPS URL and sb_publishable_ key into web/config.mjs. Never commit a service_role, sb_secret_ key, database password or personal access token.
7. Deploy Pages. Test with two separate test accounts: signup, email confirmation, MFA enrollment, AAL1 denial, AAL2 access, cross-account denial, private storage, upload/download, backup and sync. Use synthetic data only.
8. Do not announce production readiness until these live checks pass.

The current client uses session-only authentication. Exported encrypted backups are not equivalent to end-to-end encryption of all cloud files. Device removal does not revoke sessions.
