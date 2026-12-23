# NightGram 1.0 Experimental

Native Android UI foundation. Chats, Calls, Contacts, Settings and Cloud task navigation; persistent monochrome/Sapphire preference. Cloud opens the official NightX Cloud site in the external browser.

Telegram transport, authentication, messaging and calling are NOT implemented. No credentials are collected. Next milestone: integrate a pinned, licensed Telegram client library (TDLib), implement authorization state handling, and test with a consenting test account. Do not publish a working-client claim until verified. API credentials belong in protected build configuration, not source; compiled client credentials cannot be treated as secret from APK recipients.
