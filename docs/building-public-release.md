# Building a signed public release

The project intentionally does not contain a release signing key. Provide a
private keystore through environment variables:

```powershell
$env:JAVA_HOME = 'C:\path\to\jdk-17'
$env:ANDROID_HOME = 'C:\path\to\android-sdk'
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:ARTEMIS_KEYSTORE_FILE = 'C:\private\artemis-release.jks'
$env:ARTEMIS_KEYSTORE_PASSWORD = '<private>'
$env:ARTEMIS_KEY_ALIAS = 'artemis-dotgamsung'
$env:ARTEMIS_KEY_PASSWORD = '<private>'
.\gradlew.bat :app:assembleNonRoot_gameRelease --no-daemon
```

Keep the keystore and passwords private and backed up. Every future APK update
for `com.limelight.dotgamsung` must be signed with the same key.

The public release uses the universal APK from:

`app/build/outputs/apk/nonRoot_game/release/app-nonRoot_game-universal-release.apk`
