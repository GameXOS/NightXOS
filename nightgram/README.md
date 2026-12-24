# NightGram 2.0 Experimental

TDLib is pinned in tdlib.lock (Boost-1.0). The Android client implements Telegram phone/code/password authorization, chat history, text and attachment submission, contacts, and recent call history. Native voice/video calling is not implemented; see calls/README.md for source preparation. Sapphire and monochrome preferences and .attheme import are available. Cloud currently opens the project website, not a synchronized cloud account.

APK build success is not proof of live service functionality. Test with consenting test accounts before release. Do not log credentials, call keys, or personal content. API configuration is supplied through GitHub Actions secrets but compiled credentials are extractable. Screen capture protection uses Android FLAG_SECURE and is not a guarantee against external capture.
