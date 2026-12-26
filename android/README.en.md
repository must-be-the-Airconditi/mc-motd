# mc-motd for Android

A small native Kotlin app (no AndroidX, no Compose) that replicates the capabilities of the CLI / Web / Desktop versions:

- Supports both **Java Edition** (TCP 25565, Server List Ping) and **Bedrock Edition** (UDP 19132, RakNet unconnected ping)
- Reads MOTD (including colors/bold/italic/underline/strikethrough), player count, version, protocol number, and latency
- UI built entirely in code, Catppuccin Mocha color scheme, minSdk 26 (Android 8.0+)

## Build

Requires JDK 17+, Android SDK (platform 35 + build-tools 35.0.1), and Gradle 8.9+:

```bash
# 1) Set the SDK path
echo "sdk.dir=$HOME/android-sdk" > local.properties

# 2) Build the debug APK
gradle :app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

If you are in mainland China, it is recommended to replace `google()` / `mavenCentral()` in `settings.gradle.kts` with Aliyun mirrors
(`https://maven.aliyun.com/repository/google`, `.../public`). Android SDK packages can also be downloaded manually from the Tencent Cloud mirror at
`https://mirrors.cloud.tencent.com/AndroidSDK/`:

- `commandlinetools-linux-11076708_latest.zip` → `$ANDROID_SDK/cmdline-tools/latest`
- `platform-35_r02.zip` → `$ANDROID_SDK/platforms/android-35`
- `build-tools_r35.0.1_linux.zip` → `$ANDROID_SDK/build-tools/35.0.1`
- `platform-tools_r37.0.3-linux.zip` → `$ANDROID_SDK/platform-tools`

## Structure

```
app/src/main/java/dev/mcmotd/app/
  MainActivity.kt   # UI and state
  Slp.kt            # Java Edition SLP (handshake, VarInt, status JSON)
  Bedrock.kt        # Bedrock Edition RakNet ping
  Motd.kt           # chat component → Spannable
```
