# AGENTS.md — NexText

Privacy-first Android SMS/MMS organizer with on-device parsing (OTPs, banking/transactions, reminders, transit/orders), optional MediaPipe local LLM quick replies, and zero cloud backend.

- **Repo**: `Sayan201/NexText` (`main`) · **Package / appId**: `com.nextext.sms` · **License**: check `LICENSE`
- **Version**: `versionName = "1.6.18"`, `versionCode = 88` (`app/build.gradle.kts`) — must match release git tag (`v<version>` or `<version>`)
- **Stack**: Kotlin 2.0.21 · Jetpack Compose (BOM `2024.12.01`, Material3 + Haze `1.1.1`) · AGP 8.7.3 · Gradle 8.10.2 · JDK 17 · `minSdk 26` / `targetSdk 35` / `compileSdk 35`
- **Deps**: Navigation Compose `2.8.5`, Room `2.6.1` (KSP, `room.generateKotlin=true`), WorkManager `2.10.0`, DataStore Preferences `1.1.1`, kotlinx-serialization-json `1.7.3`, `android-smsmms:5.2.6`, MediaPipe `tasks-genai:0.10.35` (on-device LLM), JUnit `4.13.2` + `kotlinx-coroutines-test:1.9.0`

## Layout (`app/src/main/java/com/nextext/sms/`)

| Area | Key files |
| --- | --- |
| Entry & nav | `NexTextApplication.kt`, `MainActivity.kt` (`Routes`: `INBOX`, `FINANCE`, `SMART_HUB`, `SEARCH`, `BLOCKED_SENDERS`, `SETTINGS`, `COMPOSE`, `THREAD`) |
| State | `ui/viewmodel/MainViewModel.kt` |
| Screens | `ui/screens/` — `InboxScreen`, `ThreadScreen`, `ComposeScreen`, `FinanceScreen`, `SmartHubScreen`, `SearchScreen`, `SettingsScreen`, `BlockedSendersScreen` |
| UI & theme | `ui/theme/Theme.kt`, `ui/components/` (`LiquidGlassMenu`, `LiquidGlassSwitch`, `PitchBlackChrome`, `SmartMessageCards`, `NexTextSplashOverlay`, `UpdateFlyoutDialog`, `WallpaperBackground`), `ui/util/` (`Formatters`, `Haptics`) |
| Domain | `domain/model/Models.kt`, `domain/parser/` (`SmsClassifier`, `OtpExtractor`, `TransactionExtractor`, `ReminderExtractor`, `TransitOrderExtractor`, `QuickReplyGenerator`, `SenderIdUtils`) |
| Data & backup | `data/local/` (`NexTextDatabase`, `Entities`, `Daos`, `Converters`), `data/preferences/UserPreferencesRepository.kt`, `data/repository/SmsRepository.kt`, `data/backup/` (`BackupManager`, `DriveFolderBackup`) |
| SMS/MMS & system | `sms/` (`SmsReceiver`, `MmsReceiver`, `HeadlessSmsSendService`, `NotificationHelper`, `NotificationActionReceiver`, `CopyOtpActivity`, `ScheduledSmsWorker`), `mms/MmsSender.kt`, `worker/` (`BootReceiver`, `ReminderAndCleanupWorker`) |
| AI & updates | `ai/LocalLlmManager.kt`, `update/AppUpdater.kt` |
| Tests | `app/src/test/java/com/nextext/sms/domain/parser/` (`SmsParsingEngineTest.kt`, `QuickReplyGeneratorTest.kt`) |
| Other | `docs/` (GitHub Pages site: `index.html`, `privacy.html`, `sitemap.xml`, `robots.txt`, `.nojekyll`, `assets/`, `screenshots/`), `.github/ISSUE_TEMPLATE/`, `CONTRIBUTING.md`, `CHANGELOG.md`, `.github/workflows/build.yml` |

## Architecture & Gotchas

- **Room DB (`nextext.db`)**: `NexTextDatabase` is `version = 4`, `exportSchema = false`, with explicit migrations (`1->2`, `2->3`, `3->4`). Bump version and add a `Migration` for any entity change.
- **Quirk — scheduled SMS**: `ScheduledMessageEntity` (in `Entities.kt`) and `ScheduledSmsWorker.kt` still exist in source, but `MIGRATION_3_4` ran `DROP TABLE IF EXISTS scheduled_messages` and `NexTextDatabase` no longer registers `ScheduledMessageEntity`. Check before modifying scheduling code.
- **Two UI chrome modes**: `prefs.useMaterial3Design` switches between Material3 bottom nav bar and custom chrome (`PitchBlackChrome` / `LiquidGlass*`). Check both light/dark and system contrast (see notification contrast commit `3b92861`).
- **`ThreadScreen` chat UI**: Uses floating liquid-glass pill top bar (circular back button, contact capsule inside `Box(Modifier.weight(1f), Alignment.CenterStart)` so full numbers/names aren't capped at 50% width, with optional contact photo or theme-gradient initials, trailing overflow button), bottom-anchored `reverseLayout = true` `LazyColumn` (so messages ride up smoothly with the keyboard), date divider pills (no `hazeChild` inside `LazyColumn` — `hazeChild` inside its own `haze(threadHazeState)` source crashes Haze 1.1.1), tailed `ChatBubbleShape` bubbles (theme-colored outgoing: `primary`/`onPrimary` in light, `primaryContainer`/`onPrimaryContainer` in dark, darkened `lerp` attachment footer, share button beside media, clickable underlined URLs), and floating pill composer (`+` attach/schedule/SIM menu, input pill with schedule icon, camera circle, `primary`/`onPrimary` mic-to-send button using `ACTION_RECOGNIZE_SPEECH`). Background stays on `WallpaperBackground`.
- **Release ABI & signing**: Release builds enable R8 minify + resource shrinking and set `ndk.abiFilters += "arm64-v8a"`. Signing reads env vars `KEYSTORE_FILE`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`. Never commit `.jks`/`.keystore`.
- **In-app updater contract**: Release APKs are published as `app-release.apk` only (debug APKs break update installs due to signing mismatch). Prerelease tags contain `-dev`, `-alpha`, `-beta`, or `-rc`.
- **Network privacy**: Keep network calls strictly limited to explicit user-triggered features (on-device model download, GitHub release update check); SMS content stays on-device.
- **GitHub Pages & assets (`docs/`)**: `docs/` serves `https://sayan201.github.io/NexText/` (`.nojekyll`, `index.html` with JSON-LD `SoftwareApplication` + `FAQPage`, `privacy.html`, `sitemap.xml`, `robots.txt`). `docs/assets/` holds version-free `banner.png`, `logo.png`, `showcase.png`, and `social-preview.png` (1280×640 Open Graph); `docs/screenshots/` holds 6 illustrative UI previews (`01-*.png`–`06-*.png`) shared by `README.md` and the site. Keep internal planning notes out of `docs/` so Pages stays clean.

## Conventions

- `kotlin.code.style=official`, `android.nonTransitiveRClass=true`, `android.enableJetifier=false`, JVM 17.
- No spotless/ktlint configured — match surrounding Kotlin/Compose style and keep unit tests green.
- Releases: bump `versionName` + `versionCode` in `app/build.gradle.kts`, commit, then tag `v<versionName>` on that exact commit (CI fails if tag ≠ `versionName`).
- Docs-only commits to `main`: append `[skip ci]` to avoid unnecessary CI APK builds.

## Build, Test & CI

```sh
gradle --no-daemon testDebugUnitTest   # Also runs kspDebugKotlin (first compile gate)
gradle --no-daemon assembleDebug       # Debug APK -> app/build/outputs/apk/debug/app-debug.apk
gradle --no-daemon assembleRelease     # Needs KEYSTORE_* env vars for signed APK
```

- **Note**: Repo has no `gradlew` wrapper checked in — CI installs Gradle `8.10.2` via `gradle/actions/setup-gradle@v4`.
- **CI (`.github/workflows/build.yml`)**: Runs on push/PR to `main`, tags (`v*`, `[0-9]*`), and `workflow_dispatch` (optional `tag` input). Publishes GitHub Release via separate `publish` job on tags only.

## Maintenance Rule (Required)

- **Always keep `AGENTS.md` up to date**: Any modification to this repo — including `-dev` / prerelease bumps, code/layout/DB changes, dependency updates, new screens, or CI/workflow edits — MUST update this file in the same commit with the latest verified info (version, files, gotchas, commands). Keep it compact and token-efficient.
