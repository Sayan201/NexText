# Contributing to NexText

Thanks for your interest in improving **NexText**, a privacy-first, open-source Android SMS/MMS organizer.

## Quick Setup

- **JDK:** 17
- **Gradle:** 8.10.2 (the repository does not bundle `gradlew`; install Gradle 8.10.2 locally or use Android Studio)
- **Android SDK:** `compileSdk 35`, `targetSdk 35`, `minSdk 26`

## Build & Test

```sh
gradle --no-daemon testDebugUnitTest   # Runs KSP + JVM unit tests
gradle --no-daemon assembleDebug       # Builds debug APK
```

Note: release APKs are signed exclusively in GitHub Actions CI. Do not commit `.jks` or `.keystore` files.

## Guidelines

- **Privacy first:** Never send SMS content, contacts, OTPs, or identifiers over the network. Keep network calls limited strictly to explicit user-triggered features (GitHub update check, APK download, optional local model download).
- **Database changes:** Bump `NexTextDatabase` version and add an explicit Room `Migration`.
- **UI modes:** Test changes across both Dark/Light Liquid Glass mode and Strict Material 3 mode.
- **Formatting & tests:** Match existing Kotlin/Compose conventions (`kotlin.code.style=official`) and keep `testDebugUnitTest` passing.
- **Docs:** Update `AGENTS.md` when changing repo layout, versions, dependencies, or CI workflows. Append `[skip ci]` to docs-only commits on `main`.

## Reporting Bugs

Please open an issue using the [Bug Report template](.github/ISSUE_TEMPLATE/bug_report.yml) and **redact any personal SMS data, phone numbers, OTPs, or account numbers**.

## License

By contributing, you agree that your contributions will be licensed under the [MIT License](LICENSE).
