# Android preview

Build using JDK 17, Android SDK 35 and Gradle 8.9: `gradle -p _android assembleDebug`. The preview uses the existing HTTPS PWA in a hardened WebView with native navigation and sharing. Saved data is separate from browser storage. Verify offline access, audio, search, subscriptions, dark mode and navigation on a physical device before release. Debug signing is for testing only; production signing must use a persistent private key. The underscore directory keeps Android source out of Jekyll output.
