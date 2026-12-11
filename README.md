# SwiftIDE

SwiftIDE is an Android-based workspace for iOS development. Android hosts the editor, project tools and IPA inspector. Real iOS compilation, signing and simulator testing require Apple's toolchain on macOS; this project includes a GitHub Actions macOS workflow starter.

## Included now
- Jetpack Compose + Material 3 dark UI
- Home, Projects, Code Editor, IPA Lab and Tools screens
- Swift source editor with local draft saving
- Import IPA through Android's file picker and inspect ZIP entries
- Read the app's `Info.plist` entry when present (binary plist decoding is not included yet)
- Java/Kotlin Android app, AIDL build-service contract, C++ NDK scaffold
- Swift, Objective-C and Python examples
- macOS Xcode archive workflow scaffold

## Open on Android
1. Download and extract `SwiftIDE.zip`.
2. In CodeAssist or Android Studio, open the extracted **SwiftIDE** folder (the folder containing `settings.gradle.kts`).
3. Allow Gradle sync. Use JDK 17+ and Android SDK Platform 35.
4. Build and run the `app` configuration.

The included Gradle wrapper scripts are not bundled. If your IDE asks for a Gradle version, use Gradle 8.11.1 or a compatible version for Android Gradle Plugin 8.9.2.

## IPA reality check
An IPA is an iOS app archive, not an Android APK. Android can inspect its ZIP structure but cannot run it as an iOS app. For real device builds, add an Xcode project and use a macOS runner with the correct Apple SDKs and signing credentials. Simulator testing also runs on macOS. Never commit signing certificates, private keys or provisioning profiles.

## GitHub Actions
The workflow `.github/workflows/ios-build.yml` is manually triggered. It expects an Xcode project/workspace and scheme. The starter repository does not include an iOS app project, so add one before triggering the workflow.

## Layout
- `app/` Android application
- `native/` C++ NDK library
- `samples/` Swift, Objective-C and Python examples
- `tools/` Python IPA listing helper
- `.github/workflows/` macOS build workflow
