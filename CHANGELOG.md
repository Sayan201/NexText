# Changelog

All notable changes to NexText are documented here. Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/); versioning is [SemVer](https://semver.org/).

## [1.6.10-dev.6] — 2026-11-30

### Added
- **In-app MMS sending.** Camera and Gallery picks no longer bounce out to another messenger. The photo is copied into app-private storage, shown as a thumbnail chip above the input, and sent as a real WAP MMS through the platform `MmsService`: the `android-smsmms` stack composes the `SendReq` PDU (text part, JPEG part, SMIL), writes it through `MmsFileProvider` into `content://mms/outbox`, and hands it to `SmsManager.sendMultimediaMessage` with the selected subscription. The image is decoded with `ImageDecoder` so EXIF orientation is applied, then capped at 1600 px / q88 to stay under carrier size limits.
- **Photo bubbles.** A message now carries `isMms`, `attachmentUri` (the app-private copy) and `attachmentMime`; the conversation renders the image inside the bubble and the transcript survives the picker grant expiring. Room goes to schema v3 with a `Migration(2, 3)` that adds the three columns.
- **MMS send results land in the outbox.** `MmsSentReceiver` flips `content://mms/outbox` to sent when the carrier answers, instead of leaving a phantom "sending" row after every photo.

### Changed
- **One glass recipe for every floating surface.** The flyout and the Settings dialogs now use the same optics as the navigation capsule — a real backdrop, not a painted gradient. Because a `Popup` is a separate window and cannot sample the capsule's recorded `GraphicsLayer`, the surface freezes the window behind it with `PixelCopy`, downscales it 7×, and draws that capture as the panel body under the capsule's milky film and double-band bevel rim. The capture happens once per opening; a failed grab degrades to the plain translucent body rather than a black rectangle.
- **Settings dialogs are glass.** About, Group Messaging, Swipe Actions and Menu side moved off `AlertDialog` (its own opaque window can't show a backdrop) onto the shared `LiquidGlassDialog`, centered at 380 dp with the panel's 26 dp corner.
- **Scheduling is text-only for now.** With a photo attached, the schedule icon says so instead of silently dropping the image from the queued row.

### Fixed
- The paperclip no longer hands the photo to a third-party app, so nothing leaves the phone to send a picture.

### Known limits
- **Incoming MMS still isn't downloaded.** `MmsReceiver` is the default-SMS-role component the platform requires but it does not fetch the notification PDU yet, so received picture messages are not shown. Sending is complete; receive needs the download/retrieve path wired to the same stack in a later build.

## [1.6.10-dev.5] — 2026-11-30

### Added
- **Attachments that actually do something.** The paperclip now opens Camera, Gallery and Contact. A photo is captured through a `FileProvider` URI (`cache/captures/`) or picked with the system photo picker, then handed to an installed app that can send an MMS — the chooser explicitly excludes NexText, which has no MMSC/PDU send stack and would otherwise bounce the photo back into a screen that cannot carry it. The contact picker reads the display name and first number and drops them into the draft as text.
- **Scheduled messages.** The calendar icon opens a real schedule sheet (date, then time) and the message is queued in a new `scheduled_messages` table. WorkManager fires it at the chosen minute through the same `SmsManager` path as a manual send, then posts a "sent"/"failed" notification and removes the row. The queue survives process death and reboot, and a failed send is never retried silently, so a message cannot be delivered twice.
- **Menu side preference.** Settings → Interface → Menu side chooses whether press-and-hold flyouts open from the right edge (right-handed, the default) or the left. The choice is stored in DataStore and read by every menu through a composition local.

### Changed
- **The flyout is a flyout again.** Menus no longer stretch from edge to edge: the pane is content-sized with a 300 dp cap and an 8 dp window inset, so it reads as a popover attached to the control that opened it. The entry is the earlier simple pop (0.8 → 1 with a fade, 140 ms) instead of the stretchy bubble, and the pane aligns its right edge to the anchor for right-handed users and its left edge for left-handed ones.
- **Flyout glass is neutral.** The accent glow that pooled at the top of the pane is gone; the menu now wears exactly the navigation capsule's recipe — translucent body, milky film, double-band bevel rim — with no theme-colour tint.
- **The SIM picker has its own icon.** The schedule icon now schedules. The SIM selector moved to a dedicated card icon and keeps its own menu and the "SIM 1/2" label.
- **Haptics reach the conversation and Settings.** Back, attach, schedule, SIM, every menu item, the OTP copy buttons and the smart-card copy actions now tick; sending confirms; the schedule sheet ticks on each picker and confirms on commit. In Settings every row, switch, radio choice and filter chip in the theme, glass, swipe, group-messaging and backup dialogs gives feedback.

### Fixed
- The paperclip no longer answers with a "coming soon" toast, and the schedule icon no longer opens the SIM menu. Each control now opens its own surface.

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
