# Panda House Android menu

Build a local debug APK: `cd android-menu && .\gradlew.bat assembleDebug`.
The output is `app/build/outputs/apk/debug/app-debug.apk`.

Restaurant URLs, app ID, version and update-manifest URL are configured in `app/build.gradle`. The wrapper loads the production customer menu and has an Android menu for the existing QR admin. Website changes are delivered from the server.

The update check expects an HTTPS JSON manifest on the configured origin, for example `{"versionCode": 2, "apkUrl": "https://menu.pandahouse2025.ge/android/panda-house-menu.apk"}`. The manifest and APK are not yet published. Android requires user confirmation to install an APK. A production signing key must be created and kept safe; all updates must be signed with the same key. Do not use the debug APK as the production update signing identity.
