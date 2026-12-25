# Changelog

All notable changes to NexText are documented here. Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versioning is [SemVer](https://semver.org/).

## [1.6.18] — 2026-12-26

### Fixed
- **Unsaved phone numbers truncated in `ThreadScreen` top bar.** Wrapped the contact capsule in `Box(Modifier.weight(1f), Alignment.CenterStart)` and removed the competing `Spacer(Modifier.weight(1f))` in `FloatingGlassTopBar`, so unsaved phone numbers and long contact/DLT names can use the full width between the back and overflow buttons instead of being capped at 50%.

### Changed
- **Repository, README & GitHub Pages redesign.** Added custom banner, showcase collage, Open Graph social preview, six privacy-safe `v1.6.17` illustrative UI previews (replacing outdated `v1.6.14` screenshots), SEO-structured landing page & privacy disclosure at `https://sayan201.github.io/NexText/`, issue templates, and `CONTRIBUTING.md`.

## [1.6.17] — 2026-12-21

### Changed
- **ThreadScreen chat UI redesigned.** Replaced the boxed top bar and composer with floating liquid-glass pills (circular back button, contact capsule with optional photo or theme-gradient initials, trailing overflow menu; `+` attach/schedule/SIM button, `Message` pill with schedule icon, camera circle, and theme-colored mic-to-send button using `ACTION_RECOGNIZE_SPEECH`), centered date divider pills, and tailed `ChatBubbleShape` bubbles with inline/bottom-right timestamps, read ticks, underlined clickable URLs, and attachment preview cards with share button. `WallpaperBackground` remains unchanged.
- **Theme-driven chat coloring.** Outgoing bubbles, attachment footers, avatar fallbacks, links, OTP/badge accents, selected quick replies, and the composer action button all follow the active theme (`primary`/`onPrimary` in light mode, `primaryContainer`/`onPrimaryContainer` in dark mode) across all accent swatches and Material 3 dynamic color.

### Fixed
- **Crash when opening conversations.** Removed the nested `.hazeChild(state = threadHazeState)` from `DateDividerPill` inside the `LazyColumn` that owns `threadHazeState`, and added a zero-size guard in `ChatBubbleShape.createOutline`.
- **Chat scrolling with keyboard.** Switched the thread `LazyColumn` to `reverseLayout = true` so the newest messages stay anchored above the composer and glide up smoothly with the keyboard.

## [1.6.16] — 2026-12-14

### Fixed
- **OTP notification & floating notification contrast.** Replaced `?android:attr/textColorPrimary` / `textColorSecondary` in `notification_otp.xml` with explicit Day/Night color resources (`values` and `values-night`), added `values-night/themes.xml` (`Theme.Material.NoActionBar`), and resolved explicit light/dark colors in `NotificationHelper` from system night mode so OTP codes and sender subtitles render crisp white on dark system shades and dark charcoal on light system shades.
- **Quick-reply chip bar scrolls edge-to-edge.** Moved the quick-reply strip in `Photo3SendBar` (`ThreadScreen`) outside the inner horizontally padded column with inner `14.dp` scroll padding so chips glide cleanly to the screen edges instead of clipping inside composer margins.

## [1.6.15] — 2026-12-07

### Changed
- **Search bar redesigned to match NexText's chrome.** Replaced the boxed `OutlinedTextField` in `TopAppBar` with a `48.dp` pill (`GlassSearchChromeSurface` in dark, pitch-black, and light glass themes; `CircleShape` `surfaceContainerHigh` in strict Material 3 mode), paired with `GlassSlabCard` / pitch-black result cards, `TopAmbientGlow`, and active `WallpaperBackground` support on Search.

### Fixed
- **Search screen edge-to-edge padding.** Added status bar, navigation bar, and IME insets so the search pill, empty state, and result list never sit under system bars or the keyboard.

## [1.6.14] — 2026-12-03

### Added
- **Quick replies, on-device.** A hybrid two-layer generator. The instant layer reads the incoming message for intent — location, ETA, call, plans, thanks, payment, greeting, acknowledgement — in English, Bengali and Hindi, including Banglish and Hinglish, and offers up to five replies above the composer with no model at all. The optional layer downloads a quantised Qwen 2.5 instruct model (0.5B, 521 MB, or 1.5B, 1.49 GB) and generates replies for the actual conversation through MediaPipe `tasks-genai` on the CPU. Your own `.task` / `.litertlm` files can be imported from storage, and the language can be pinned to Auto, English, বাংলা or हिन्दी.
- **Spam gets its own tab.** Spam is classified on-device from sender shape and message signals rather than a blocklist, appears as a chip in the inbox, and is offered as a category in the normal theme as well. Existing threads can be re-synced after the classifier changes.
- **Wallpapers.** Twelve presets — None, Cosmic, Horizon, Meteors, Milky Way, Midnight and Valley for dark, plus Sculpt, Origami, Pearl and Ocean for light — with the app background and the message box chosen independently, per-theme sets, a 45 % default dim slider, visual preview cards in Settings, and a custom photo from storage.
- **Strict Material 3 mode.** One toggle replaces the NexText AMOLED surfaces, the glass and the wallpapers with Material You while keeping the accent.

### Changed
- **Flyout menus refract the capsule.** Menus now carry the capsule's glass recipe with a capsule-refraction rim, 85 % frost and higher-contrast text; the same recipe was applied to Settings dialogs, the thread top bar and the bottom bar, and the lower capsule is see-through over the wallpaper.
- **Settings restructured.** Theme is collapsed by default and its chevrons rotate with the section; toggles are aligned on one edge, and the switch track uses the theme accent with capsule-drop physics.
- **App updater** gained a no-cache Atom fallback when the releases API is unavailable.

### Fixed
- RenderNode cycle crash in Settings.
- Finance cards clipping their content.
- Wallpaper not appearing on the main screens or in the thread, plus the Light theme background.
- ThreadScreen entry animation, and a stray closing brace in `Photo3SendBar`.

## [1.6.13] — 2026-12-02

First stable build of the 1.6.11–1.6.13 line; everything below was dev-only until now.

### Added
- **Photos go out over MMS.** A picked photo is copied into app-private storage, decoded, re-encoded to 1600 px at quality 88 — comfortably under the 600 KB–1 MB carrier ceiling — and handed to the platform as a multimedia message through `com.klinkerapps:android-smsmms`'s `Transaction.sendNewMessage`. The draft chip and the sent bubble render from that same copy, and `MmsSentReceiver` writes the outbox result back onto the message. Sending is gated on holding the default-SMS role.
- **Scheduled SMS.** The composer's clock icon queues a text message as a `OneTimeWorkRequest`, so it goes out even if the app is killed. The thread shows the message only once it actually leaves the phone. Photos cannot be scheduled yet, and the composer says so instead of silently dropping the attachment.
- **Blocked senders screen.** Reachable from the conversation list's overflow menu and from Settings.
- **Cosmic space wallpapers and a custom photo background.** The app chrome and the message box take their background independently, and Settings offers visual preview cards instead of a filename picker.
- **App-opening splash animation.** A vector overlay that runs from launch to first frame.
- **Call button in the conversation top bar.**

### Changed
- **One glass recipe everywhere.** Flyout menus, press-and-hold menus, the attach sheet and every Settings dialog now share the navigation capsule's optics: milky body, a film highlight across the top, an accent glow pooling at the leading edge, and a double-band bevel rim (outer hairline plus inner reflection). Light and dark each get their own body shade so a panel stays readable over arbitrary content.
- **Menus open out of the edge you pressed.** The pane's transform origin sits on the pressed edge and the whole pop is one spring — the leading edge races out along the pop axis while the pane thins across it, then overshoots and settles. The menu is a `Popup` rather than a Material3 `DropdownMenu`, so the overshoot is not clipped.
- **Settings rows are cards.** Switches and rows sit on their own rounded boxes; the dashed dividers are gone.
- **Lower capsule groups.** Personal / Transactions / Promotions, with the swap menu bar off by default.
- **Haptics extended** to the overflow menu, switches and dialog actions.

### Fixed
- **Startup crash after the schema change.** Room is at version 4 with `MIGRATION_1_2`, `MIGRATION_2_3` and `MIGRATION_3_4`, so installs from 1.6.9 and earlier upgrade in place instead of crashing on first launch.
- **The MMS role check** used the wrong `RoleManager` call and could refuse to send while the app already held the default-SMS role.
- **Compile fixes across the 1.6.11–1.6.13 line:** a stray brace at the end of `ThreadScreen`, and missing imports in `MainActivity`, `WallpaperBackground`, `SettingsScreen` and `ThreadScreen`.

### Known limits
- **Incoming MMS is not downloaded.** `MmsReceiver` acknowledges the WAP push and drops it, so a received photo does not appear in the thread yet. Sending is implemented; receiving is the missing half.
- **Scheduled sends are text-only.**

## [1.6.10-dev.4] — 2026-11-30

### Added
- **Haptic feedback on the interactions that need it.** Tabs, filter chips, the compose button and the sidebar toggles give a short tick; opening a press-and-hold menu gives the long-press thump; a swipe arms with one tick the moment it passes its threshold and confirms when the action fires. All of it goes through `View.performHapticFeedback`, so there is no `VIBRATE` permission and the system "touch feedback" switch plus per-device intensity still apply.
- **The flyout pops out of the side you pressed, as a stretchy bubble.** The pane's transform origin now sits on the pressed edge — a received message on the left grows out of the left, a sent one on the right grows out of the right, and the top-right overflow grows out of the right — instead of scaling out of its centre. The burst is a single spring: the leading edge races out along the pop axis while the pane thins across it, then overshoots and settles. The menu is now its own `Popup` rather than a Material3 `DropdownMenu`, so that overshoot is not clipped by the surface and the pane is painted edge to edge.
- **Press-and-hold menus wear the liquid glass.** Every long-press menu — a thread row, a message bubble, the conversation header, the SIM picker and the inbox overflow — now opens on a translucent frosted panel with the navigation capsule's optical recipe: milky white film, an accent glow pooling at the top edge, and a double-band bevel rim (outer hairline plus inner reflection). Light and dark each get their own body shade so the panel stays readable over arbitrary content, and the panel is rounded to the capsule's corner language instead of the platform's 4 dp menu rectangle.

### Fixed
- **Copy OTP from a notification now works.** The action used a broadcast receiver, and Android 10+ silently rejects `ClipboardManager.setPrimaryClip()` from any process that does not own the focused window — the toast appeared, the clipboard stayed unchanged. The action now opens a zero-UI activity (`CopyOtpActivity`) that writes the code as soon as it has focus, including over the lock screen, then hands dismissal and mark-as-read back to the receiver.
- **"Mark Read" is now actually shown on notifications.** The platform caps a notification at three actions; it was the fourth and never rendered. Copy (OTP only) / Reply / Delete / Mark Read now fit in three slots for both message types.
- **Swipe actions in the message list now work.** `swipeLeftAction` / `swipeRightAction` were persisted by Settings but nothing read them — the list had no swipe gesture at all. Rows now drag left/right, reveal the configured action (Archive, Delete, Mark Read or None) with its label, and fire it on release.

### Changed
- **One build, GitHub Releases only.** The `github` / `fdroid` product flavors are gone. `INTERNET` and `REQUEST_INSTALL_PACKAGES` now sit in the main manifest, `update/AppUpdater.kt` is a single implementation, and the CI workflow builds plain `debug` / `release` variants again.
- F-Droid store metadata under `fastlane/` was removed along with the flavor. The README's screenshots now live only in `docs/screenshots/`.

## [1.6.9] — 2026-11-28

### Added
- **Dev pre-release update channel.** Settings gains a toggle that points the updater at the `dev` pre-releases instead of stable, so test builds can be pulled without side-loading.
- **Finance reset and amount editing.** A passbook balance can be reset to zero, and individual recorded amounts can be corrected.

### Changed
- **Purple is the default accent.** Existing installs keep whatever accent they had.
- **Higher capsule text and icon contrast** in both themes.
- **Liquid-glass navigation polished:** the slab pops out as a 3D pane and refracts the capsule beneath it, the icon lens lerps colour and scale smoothly, the droplet is a tighter rectangular oval with symmetrical height, and the top ambient glow blends into the page without a seam.
- Droplet defaults: capsule rim brightness 1 % (0 % for the slab), 100 % height, 100 % width, 5 dp spacing, 50 % frost.

### Fixed
- AGSL NaN artifact on the droplet centreline.
- Dashed-divider moiré artifact.
- Droplet double-bounce on tab switches.

### Assets
- New app logo; the adaptive icon keeps the full rounded square inside the viewport.

## [1.6.8] — 2026-11-28

### Fixed
- **Startup crash introduced in 1.6.7.** The liquid-glass shader used `flat` as a local variable name, but `flat` is a reserved AGSL/SkSL keyword (the interpolation qualifier). `RuntimeShader` threw while compiling and the navigation bar took the process down on the first frame. Renamed to `flatness`.
- Shader compilation is now guarded. If an AGSL build ever fails on a device, the bar falls back to plain glass instead of crashing the app.

## [1.6.7] — 2026-11-28

### Fixed
- **The accent now applies in Light mode.** The light scheme had its own hardcoded blue palette and ignored the accent swatch, so every light screen came out default blue. Light is now built from the selected accent, exactly like Dark.
- **Text is readable in Light mode.** Menus, the overflow list, the glass-style sheet, the update dialog, onboarding cards, OTP cards and the navigation labels were painting literal white (or grey-300) on surfaces that turn near-white. They now read `onSurface` / `onSurfaceVariant`, and white is kept only where it sits on a saturated colour (FAB, filled buttons, ticket header bars, frost preview).
- **Glass has a visible edge on a light page.** The rim ink follows the theme, so the capsule and droplet draw a dark hairline in Light instead of an invisible white specular.

### Changed
- **The navigation droplet is a flat pane of glass.** The 3D bead shading, body gradient and the painted capsule bands are gone; the droplet is a thin-rimmed, clear pill inset inside the capsule, and the real capsule layer is composited through it. It still fades in on press / drag / travel and stretches with the jelly physics, but it no longer bulges vertically.
- The contact shadow under the droplet was removed — the indicator is inset, not elevated.
- The top accent glow is a tint in Light mode instead of the full AMOLED wash.

## [1.6.6] — 2026-11-28

### Fixed
- **The droplet reads as floating above the capsule.** It casts a soft contact shadow onto the slab before it draws, and the capsule's real top and bottom rims are painted through the glass at their true position. The slab is clear glass with a 1 dp rim, so a refracted sample alone was almost invisible — now you see the capsule edge pass behind the bubble.
- **Light theme reaches the message pages.** Inbox, Thread, Finance, Smart Hub, smart cards, menus and dialogs were painting literal `Color.Black` / `Color.White` and ignoring the scheme, so only Settings turned light. Every surface and foreground now reads from `MaterialTheme.colorScheme`.
- **Changing the theme colour repaints the app.** Because the screens no longer hardcode black, a new accent propagates to every screen instead of stopping at Settings.

### Changed
- **Pitch Black and Dark were the same theme; Pitch Black is gone.** Dark *is* the AMOLED black scheme. A stored `PITCH_BLACK` preference migrates to `DARK` on read, so nothing is lost on upgrade.
- The navigation bar carries a little more vertical padding, giving the droplet room to clear the capsule symmetrically instead of clipping at the screen edge.

## [1.6.5] — 2026-11-27

### Changed
- **The droplet pops symmetrically.** It is centred on the capsule now, so it breaks the top and bottom edges by the same margin on every frame. The one-sided upward lift is gone.
- **It only exists while you are touching the bar.** The droplet dissolves in on press, drag or travel and dissolves out once the bar settles, leaving the accent chip as the resting state — no resident bubble.

### Kept
- The glass-over-glass read: the droplet still refracts the capsule it sits on, so the slab's body and rim bend through it where the two overlap.

## [1.6.4] — 2026-11-27

### Fixed
- **The selection droplet leaves the capsule.** It was confined inside the glass slab; it now renders outside the bar's bounds. At rest it sits a little proud of the rim, and on tap, press or drag it inflates past the capsule's top and bottom edges on an overshooting spring (damping 0.42), so the bubble visibly pops out of the bar and settles back into it.
- **The droplet now refracts the capsule itself.** The glass slab is recorded into its own layer and composited *under* the screen backdrop inside the droplet's shader input, so the capsule's body and rim bend through the bubble where the two overlap. Previously the droplet's only sample was the content behind the bar, so it swallowed a bite out of the capsule's outline.
- **In-app update asset selection** prefers `app-github-release.apk` and ignores any asset with `debug` in the name, so a release carrying both APKs can no longer hand a debug build to an install.

### Changed
- The droplet's corner radius tracks its height, so the inflated state is a full stadium bubble instead of a stretched rounded rectangle.
- The droplet is always present rather than fading out to a flat accent chip, so the selected destination reads as glass at rest as well as mid-switch.

## [1.6.3] — 2026-11-27

### Changed
- **Selector is now a jelly lens, not a chip that sits.** Ported `IndicatorJellyPhysics` from the reference (measured from UIKit): the lifted lens dissolves in over the resting chip on press/drag/travel, stretches along the travel direction (+19% width, −10% height), and squashes/bulges on the rebound past the target. Velocity is sampled per frame from the sliding pill.
- **Selected content magnifies 1.16×** while the lens is lifted, matching the reference's `magnification`.
- **Frost slider now has a live swatch.** A 44 dp glass tile sits beside the descriptor and blurs "Aa" from sharp to milky as you drag, so the change is impossible to miss.

### Removed
- The icon scale-pop and indicator scale-pop guesses from 1.6.0/1.6.1 — the reference motion is the jelly lens, not a scale.

## [1.6.2] — 2026-11-27

### Added
- **`github` and `fdroid` product flavors.** The `fdroid` flavor ships no `INTERNET` and no `REQUEST_INSTALL_PACKAGES` permission — the AppUpdater is replaced by an offline stub, so the F-Droid build carries zero network and zero self-install code.
- **Fastlane metadata** under `fastlane/metadata/android/en-US/` — title, short and full descriptions, five phone screenshots, and per-versionCode changelogs.

### Changed
- CI builds and unit-tests both flavors (`testGithubDebugUnitTest`, `testFdroidDebugUnitTest`) and assembles both release variants.

## [1.6.1] — 2026-11-27

### Fixed
- Selector pop now fires on the actual tap (was keyed on the animation-derived active flag, so it rarely triggered). Icon springs 0.7 → 1.0 on selection, scales down to 0.82 while pressed, and the indicator chip pops 0.72 → 1.0.

## [1.6.0] — 2026-11-27

### Changed
- **Selector motion now matches Zangetsu.** The oversized glass droplet that sat under the tab is gone. The selected tab is a modest accent chip that slides, and the **icon springs from 0.7 to 1.0** with an overshoot (380 ms, easeOutBack) the moment the tab becomes selected — the same pop the reference app uses.
- **Frost slider is legible.** The settings preview now sits over high-contrast text and the blur range was widened (1 → 16 dp) with a stronger milky lift, so the difference between 0% and 100% is obvious. A live descriptor under the slider reads Crystal clear / Light frost / Frosted / Heavy frost.

### Fixed
- The droplet no longer overhangs the capsule at rest.

## [1.5.0] — 2026-11-27

### Added
- **Liquid Glass droplet on the nav bar.** The selected tab now sits inside a persistent glass pill that pops wider and taller on every switch. Rim refraction, a 12-tap frosted body, a milky film and a soft outer glow, ported from Zangetsu's `bodyMode: clear` glass settings.
- **Frost slider.** *Glass navigation bar size and style* now controls frost: **0% is crystal clear** — pure edge refraction, no blur — and **100% is heavy frost**. The pill's body is frosted from the inside out, never covered by a scrim.

### Changed
- **Opacity is gone, and so is the black tint.** The old slider darkened the glass toward black; frost now works by blurring and lifting the backdrop, so the bar keeps its colour and the content behind it stays readable.
- **The selected tab keeps its bubble at rest.** Previously the droplet only appeared mid-switch and collapsed to a flat accent tint. It is now always visible, so the active destination reads as glass even when the bar is idle.
- **Active icon uses the accent colour** on clear glass instead of flipping to white, matching the accent-on-glass look of the reference.
- The stored preference key is unchanged (`glass_opacity_pct`), so existing installs keep their saved value. New installs default to 35%.
- Settings copy and the summary row now say **Frost** instead of **Opacity**.

## [1.4.0] — 2026-11-27

### Added
- **HyperOS-style Smart SMS Cards** for tickets, OTP, banking, billing and delivery messages, with the action the message implies surfaced on the card.

### Changed
- **SMS list separator contrast raised to 85%** so threads separate cleanly on AMOLED instead of bleeding into one another.

## [1.3.0] — 2026-11-27

### Added
- **In-app updates from GitHub Releases.** On launch (and on demand from Settings) NexText fetches `api.github.com/repos/Sayan201/NexText/releases/latest`, compares the tag with the installed `versionName`, and shows the release notes in a flyout when a newer build exists. The APK downloads to cache with a progress bar and hands off to Android's package installer.
- **Update capsule.** Dismissing a version keeps a yellow **Update** capsule in the inbox header, so the release stays one tap away.

### Changed
- **`INTERNET` is now declared.** It is used by one file, `update/AppUpdater.kt`, for the release check and the APK download. Nothing else in the app opens a connection.
- **`REQUEST_INSTALL_PACKAGES` added** so a downloaded update can be handed to the package installer.
- `FileProvider` returns, scoped to `cache/updates/` only, to expose the downloaded APK to the installer.
- The Drive backup path is unchanged: it still writes through SAF and needs no network permission of its own.

### Documentation
- README rewritten around the real network surface: what stays on the device, every request the app can make, and what the update check does not send.

## [1.2.0] — 2026-11-26

### Added
- **Persistent Google Drive backup folder.** Pick a folder once via the system folder picker (`ACTION_OPEN_DOCUMENT_TREE`); NexText keeps the grant with `takePersistableUriPermission` and writes into it from then on. The URI is the account binding — backups go to the Google account chosen in the picker, and fail or queue if that account is signed out.
- **Automatic Drive upload.** The `AutoBackupWorker` now writes the backup straight into the linked Drive folder on the Daily / Weekly / Monthly schedule. The Google Drive app performs the sync, so this works with Android's device-backup toggle off.
- **Single-file overwrite.** Backups are serialized in memory and written to `nextext-backup.json` with `openOutputStream(doc, "wt")`. No timestamped files, no stacking — one file on the phone (none, actually) and one in Drive.
- **Drive status in Settings.** Linked folder name, last upload time, *Back up now*, *Restore*, *Change folder*, and *Unlink* actions. A warning appears when a schedule is enabled with no folder linked.
- **Self-healing link.** If the folder grant is revoked (Drive data cleared, app uninstalled, permission removed), the worker clears the link so Settings asks for a folder again instead of failing silently.

### Changed
- **Manual "Back up to Drive" is now a direct folder write.** It no longer creates a timestamped cache file and hands it to the Drive app via `ACTION_SEND`. Same single file, same overwrite semantics as the schedule.
- **Auto Backup subtitle corrected.** It previously claimed the local snapshot synced through Android's Google Drive device backup. `auto_backups/` was never in `backup_rules.xml`, so that was false. The schedule now genuinely uploads, and the text says how.
- **Restore from Drive** reads the linked folder directly instead of opening the SAF file picker.
- `BackupManager` refactored: `exportToBytes()` / `importFromBytes()` added so no intermediate file is ever written; `exportToUri()` and `importFromUri()` now share `buildPayload()` / `importPayload()`.

### Removed
- `FileProvider` (`${applicationId}.fileprovider`) and `res/xml/file_paths.xml`. Nothing shares a file URI any more.
- Legacy `files/auto_backups/` local snapshots — deleted on the first run of the new worker.

### Notes
- Still **no `INTERNET` permission**: the Drive app owns the network and the OAuth session.
- Requires the Google Drive app to be installed. De-Googled devices have no DocumentsProvider for Drive.
- There is no server-side confirmation, no programmatic account picker, and the backup file is visible in Drive. Hidden app-data storage (`drive.appdata`) requires the Drive REST API.

### Documentation
- README rebuilt around real screenshots (`docs/screenshots/`), a feature tour, the full Drive backup reference, a download table, and an FAQ.
- Release notes for `v1.2.0` mirror the same documentation.

## [1.1.0] — 2026-10-30

### Added
- Liquid Glass refinements, Starred overflow menu, swapped navigation bar positions, Quick Replies, About/Version/Check Updates.
- Auto Backup schedule (Daily / Weekly / Monthly).

### Changed
- README updated for the Liquid Glass design language.

## [1.0.0] — Initial release

- On-device SMS categorization, OTP extraction and auto-clean, finance/transaction tracking, reminders and delivery tracking, Dual-SIM support, FTS4 search, local JSON backup and restore.
