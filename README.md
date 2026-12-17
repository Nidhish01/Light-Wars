# Signal Duel for Android

A camera game for Android 8+ with a bundled HTML Canvas game in Android WebView, a Java camera permission handler, and a Java LAN match server. No desktop server or account is required for Android play.

## Play on two phones

1. Install the APK on both phones and join the same trusted Wi-Fi with client isolation disabled. Keep both apps open.
2. Wear bright red as the host. Tap Host and allow camera access.
3. Wear bright blue as the guest. Enter the displayed host IPv4 address and six-digit code, then tap Join and allow the camera.
4. Aim at the shirt, tap FIRE and reload as needed. Three hits earn a point. Play for 60 seconds in a safe, clear area.

The host uses TCP 39457. Match messages are unencrypted, so use a private network. Camera frames stay local. Similar background colors can trigger hits. Solo practice also works without camera permission. Android and browser rooms use separate protocols.

## Build

Use JDK 21, Android SDK 36 with build tools 35.0.0, and set ANDROID_HOME. Run gradlew.bat assembleDebug for development. If the shared Gradle cache is damaged, add -g .gradle/home. Run npm test with Node 24 for browser rules and a simulated solo round.

For signed builds use a private PKCS12 keystore at private/upload.p12 with alias upload and the same key/store password in private/password.txt. Keep both files outside source control and back them up securely. Run gradlew.bat assembleRelease bundleRelease. Outputs are under build/outputs. Without these secrets release builds are unsigned. Increment versionCode before every Play update.

## Browser edition



Use Node 24 and Git for Windows. In PowerShell run ./play.ps1 and keep the terminal open. For solo practice open http://127.0.0.1:8080 on the PC. Tap moving drones or use Space to fire at center. Practice works without a camera.

For a duel use a trusted private Wi-Fi network. Open the printed HTTPS address for the PC's Wi-Fi adapter on both phones. The development certificate is self-signed and expires after 30 days. Browsers may block camera access. Use a trusted HTTPS certificate for reliable phone play. Keep key.pem private. Stop with Ctrl+C.

Host wears saturated red, guest wears saturated blue. Join using the six digits on the host screen. Frame the other player's shirt inside the sight and tap FIRE. Avoid backgrounds matching either shirt. Three hits earn one point. Respawn protection lasts three seconds. Highest score after one minute wins.

Prototype limits include color false positives, client-reported hits, no reconnect, and screen-space drones with optional orientation input. Use only with trusted players. Run npm test for logic tests.

