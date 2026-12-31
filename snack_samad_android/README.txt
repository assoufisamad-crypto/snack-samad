SNACK SAMAD Android project (source)
======================================
Contents:
- www/: web app
- capacitor.config.json: Capacitor configuration
- package.json: build scripts

Requirements for APK build:
- Node.js 20+
- Android Studio with Android SDK and build-tools
- JDK 17

Build:
  npm install
  npx cap add android
  npx cap sync android
  npx cap open android

In Android Studio: Build > Build Bundle(s) / APK(s) > Build APK(s).
Debug APK output: android/app/build/outputs/apk/debug/app-debug.apk

Important:
- The admin panel is a local prototype. Its password and data are stored in client-side code/browser storage and are not secure or synchronized.
- Orders are handed off to WhatsApp number 0645403945.
- Prices and menu items should be confirmed by the shop owner before public use.