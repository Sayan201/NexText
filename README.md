<div align="center">

<a href="https://sayan201.github.io/NexText/">
  <img src="docs/assets/banner.png" alt="NexText — Privacy-first Android SMS organizer with on-device AI, 1-tap OTP copy, bank passbook, and liquid glass UI" width="100%" />
</a>

<br/>

### A free, open-source, privacy-first Android SMS/MMS organizer that reads your messages on your phone — never on a server.

[![Latest Release](https://img.shields.io/github/v/release/Sayan201/NexText?style=flat-square&label=Release&color=A855F7&logo=github&logoColor=white)](https://github.com/Sayan201/NexText/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Sayan201/NexText/total?style=flat-square&color=7C3AED&logo=android&logoColor=white)](https://github.com/Sayan201/NexText/releases)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://github.com/Sayan201/NexText/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![License](https://img.shields.io/github/license/Sayan201/NexText?style=flat-square&color=A855F7)](LICENSE)
[![Website](https://img.shields.io/badge/Website-sayan201.github.io%2FNexText-5B86E5?style=flat-square)](https://sayan201.github.io/NexText/)

<br/>

**[⬇ Download Latest APK](https://github.com/Sayan201/NexText/releases/latest)** &nbsp;·&nbsp;
**[🌐 Website](https://sayan201.github.io/NexText/)** &nbsp;·&nbsp;
**[📸 Screenshots](#screenshots)** &nbsp;·&nbsp;
**[🔐 Privacy](#privacy--network-disclosure)** &nbsp;·&nbsp;
**[☁️ Drive Backup](#google-drive-backup)** &nbsp;·&nbsp;
**[❓ FAQ](#faq)**

</div>

---

## Why NexText?

**NexText** replaces your default Android SMS app with an inbox that actually understands banking alerts, OTP codes, bills, deliveries, and everyday chats — **100% locally on your device**:

- **Zero cloud backend** — no accounts, no analytics SDKs, no crash reporters, no telemetry.
- **Smart inbox sorting** — separates **Personal**, **Transactions**, **Promotions**, **Spam**, and **Starred**, including Indian DLT sender headers.
- **1-tap OTP copy** — lifts 4–8 digit verification codes into inline cards and notification actions, with optional 24-hour auto-cleanup.
- **Live bank SMS passbook** — tracks UPI, card, ATM, and transfer alerts across INR, USD, EUR, and GBP with monthly totals and category bars.
- **Bills, reminders & trips** — detects EMIs, recharges, credit card statements, IRCTC PNRs, flights, and courier tracking codes.
- **On-device AI replies** — instant replies in English, Bengali, and Hindi (plus Banglish/Hinglish), plus optional offline Qwen 2.5 models via MediaPipe.
- **Liquid glass & Material 3** — redesigned `v1.6.17` chat screen with theme-colored tailed bubbles, floating glass pills, 6 accents, 10 built-in wallpapers, custom photos, and an optional strict Material 3 switch.

---

## Screenshots

<p align="center">
  <img src="docs/assets/showcase.png" alt="NexText v1.6.17 overview showing Smart Inbox, Chat Thread, OTP & Banking cards, Passbook & Expenses, and Reminders" width="100%" />
</p>

<table align="center">
<tr>
<td align="center" width="33%">
  <img src="docs/screenshots/01-inbox-glass.png" alt="NexText Smart Inbox with Valley wallpaper and liquid glass bottom dock" width="230" />
  <br/><b>Smart Inbox &amp; Glass Dock</b>
  <br/><sub>Personal · Transactions · Promotions · DLT sorting</sub>
</td>
<td align="center" width="33%">
  <img src="docs/screenshots/02-chat-thread.png" alt="NexText v1.6.17 Chat Thread with floating glass pills, theme-colored tailed bubbles, PDF attachment card, and quick replies" width="230" />
  <br/><b>v1.6.17 Chat Thread</b>
  <br/><sub>Floating pills · Tailed bubbles · PDF footer · Share</sub>
</td>
<td align="center" width="33%">
  <img src="docs/screenshots/03-smart-otp-banking.png" alt="NexText Smart OTP copy card and banking credit/debit summary cards" width="230" />
  <br/><b>OTP &amp; Banking Cards</b>
  <br/><sub>1-tap COPY · Credit/Debit summary · Full SMS</sub>
</td>
</tr>
<tr>
<td align="center" width="33%">
  <img src="docs/screenshots/04-passbook-expenses.png" alt="NexText Passbook and Expenses tracker with monthly spend, accounts, and category bars" width="230" />
  <br/><b>Passbook &amp; Expenses</b>
  <br/><sub>Monthly overview · Accounts · Category filters</sub>
</td>
<td align="center" width="33%">
  <img src="docs/screenshots/05-reminders-trips.png" alt="NexText Reminders and Trips screen with bills, recharges, and PNR tracking" width="230" />
  <br/><b>Reminders &amp; Trips</b>
  <br/><sub>Bills · Recharges · EMIs · PNRs &amp; deliveries</sub>
</td>
<td align="center" width="33%">
  <img src="docs/screenshots/06-settings-ai-themes.png" alt="NexText Settings with 6 accent colors, wallpaper thumbnails, offline AI languages, and Google Drive backup" width="230" />
  <br/><b>Themes, AI &amp; Backup</b>
  <br/><sub>6 accents · Wallpapers · Offline LLM · Drive SAF</sub>
</td>
</tr>
</table>

<p align="center"><sub><i>Illustrative UI previews built with the NexText icon, bundled wallpapers, and v1.6.17 color tokens using synthetic sample data.</i></sub></p>

---

## Features

### Messaging & Smart Inbox
- **Automatic categorization** — sorts threads into **Personal**, **Transactions**, **Promotions**, and **Spam** (including Indian DLT headers like bank, telecom, and courier senders), with per-sender overrides, starring, archiving, and a dedicated **Blocked numbers** screen.
- **Redesigned `v1.6.17` chat thread** — floating liquid-glass top bar (back button, contact avatar/initials capsule, overflow menu), date divider pills, bottom-anchored `reverseLayout` scrolling that rides smoothly with the keyboard, theme-colored tailed bubbles, darkened media attachment footers with a share button, clickable underlined URLs, and a floating pill composer (`+` attach/schedule/SIM menu, schedule icon, camera, and mic-to-send speech input).
- **1-tap OTP copy & rich notifications** — extracts 4–8 digit OTP codes inline and in notification shade actions (`Copy OTP`, direct reply, mark read, delete), plus optional 24-hour OTP auto-cleanup.
- **MMS photos & scheduled SMS** — send images over MMS (`android-smsmms`) and schedule text messages through WorkManager.
- **Instant offline search** — powered by SQLite **FTS4** full-text indexing inside the local Room database.

### On-Device Quick Replies & AI
- **Instant rule-based layer** — detects intent (location, ETA, call, plans, thanks, payment, greeting) in **English**, **বাংলা (Bengali)**, and **हिन्दी (Hindi)**, including Banglish and Hinglish, with zero model download.
- **Optional local LLM layer** — download quantized **Qwen 2.5 0.5B (521 MB)** or **1.5B (1.49 GB)** models, or side-load any `.task` / `.litertlm` file. Runs strictly offline on CPU through MediaPipe `tasks-genai`.

### Passbook & Expense Tracker
- Parses **UPI**, card spends, ATM withdrawals, and bank transfers in **INR (`₹`/`Rs.`)**, **USD**, **EUR**, and **GBP**.
- Shows monthly spent vs. credited totals, per-account cards with last-4 digits and available balance, spend-by-category bars, and filter pills (`All`, `Debits`, `Credits`, `UPI`, `Cards`).
- Edit any parsed amount, reset balances, or expand **Full SMS** at any time.

### Reminders, Bills & Trips
- Automatically separates **Bills & Reminders** (utility bills, EMIs, recharges, card statements) and **Trips & Orders** (IRCTC PNRs, flight bookings, courier deliveries) with one-tap reference copying, local notification alarms, and manual reminder creation.

### Design, Themes & Wallpapers
- **Six accents** — **Purple** (default), **Blue**, **Green**, **Rose**, **Cyan**, and **Amber** drive buttons, chat bubbles, badges, top ambient glow, and navigation optics across **Dark** (true-black AMOLED), **Light**, and **System Default**.
- **Liquid Glass chrome** — frosted Haze blur, specular bevel rims, spring-driven lens indicator, customizable bar size/frost/rim, and left/right menu handedness.
- **Independent wallpapers** — separate app and chat wallpapers per theme with **10 built-in image presets** (Cosmic, Horizon, Meteors, Milky Way, Midnight, Valley for Dark; Sculpt, Origami, Pearl, Ocean for Light), **None**, **Custom photo**, and a readability dim slider (default 45%).
- **Strict Material 3 toggle** — opt out of AMOLED/glass chrome for standard Material You styling while keeping your accent color.

### In-App Updates (No Store Required)
- Silent launch check against GitHub Releases (8-second timeout, fails quietly offline) with an in-app **Update** flyout/capsule, download progress, and signature-verified handoff to Android's package installer.

---

## Download & Install

Get the latest signed build from **[GitHub Releases](https://github.com/Sayan201/NexText/releases/latest)**:

| Asset | Details |
| --- | --- |
| `app-release.apk` | Signed, R8-minified `arm64-v8a` release APK (**~32 MB** on `v1.6.17`) — the only asset attached to every release |

- **Requirements:** Android 8.0 (API 26) or newer. Set NexText as your default SMS app to send and receive SMS/MMS.
- **Updates:** Install once and future versions upgrade in-place via **Settings → Check for updates** (every release shares the same signing key so messages and settings are preserved).
- **Why ~32 MB?** Bundles the MediaPipe `tasks-genai` native runtime for offline AI. No model weights are embedded inside the APK.

---

## Privacy & Network Disclosure

Everything you send, receive, and organize stays on your phone in Android's SMS store, Room (`nextext.db`), SQLite FTS4, and DataStore. There are no accounts, no analytics, and no crash-reporting libraries.

| Request | When | What Is Sent |
| --- | --- | --- |
| `GET https://api.github.com/repos/Sayan201/NexText/releases/latest` | App launch & manual update check | Plain anonymous request (`User-Agent: NexText-Android`). No version, message, or ID. |
| `GET` release `app-release.apk` URL | Only when you tap **Download & install** | Anonymous download of the public signed APK. |
| `GET https://huggingface.co/litert-community/…/*.task` | Only when you tap a model download button | Static public model file (521 MB or 1.49 GB). Inference runs offline with zero sockets open. |
| Google Drive document write | On your backup schedule (1 / 7 / 30 days) | Handled by the Google Drive app through Android's Storage Access Framework (`ContentProvider`). |

All network calls live exclusively in [`AppUpdater.kt`](app/src/main/java/com/nextext/sms/update/AppUpdater.kt) and [`LocalLlmManager.kt`](app/src/main/java/com/nextext/sms/ai/LocalLlmManager.kt). See the full [Privacy Policy & Permissions Breakdown](https://sayan201.github.io/NexText/privacy.html).

### Permissions Summary

| Permission | Purpose |
| --- | --- |
| `READ_SMS`, `WRITE_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `RECEIVE_MMS`, `RECEIVE_WAP_PUSH` | Default SMS/MMS messaging |
| `READ_CONTACTS` | Thread contact names and optional avatar photos |
| `READ_PHONE_STATE` | Dual-SIM detection |
| `POST_NOTIFICATIONS`, `VIBRATE` | Message, 1-tap Copy OTP, and reminder alerts |
| `RECEIVE_BOOT_COMPLETED` | Reschedules reminders and backup worker after reboot |
| `INTERNET` | GitHub update check, APK download, and opt-in AI model download |
| `REQUEST_INSTALL_PACKAGES` | Launches Android's package installer for updates |

---

## Google Drive Backup

NexText backs up via Android's **Storage Access Framework (SAF)** — no OAuth client, Cloud project, or API key required:

1. Go to **Settings → Backup & restore → Choose Drive folder**, pick your Google account in the system drawer, and select a folder.
2. On each scheduled run (**1 / 7 / 30 days** via WorkManager), NexText serializes the database in memory and overwrites a **single** file (`nextext-backup.json`). No local cache copy and no timestamped backup pile.
3. **Local JSON Export / Restore** works independently if you prefer never using Google Drive.

---

## Tech Stack

| Layer | Technology |
| --- | --- |
| Language & Async | Kotlin 2.0.21, Coroutines + Flow, kotlinx-serialization |
| UI | Jetpack Compose (BOM `2024.12.01`), Material 3, Haze `1.1.1`, custom AGSL refraction |
| Database & Search | Room `2.6.1` (KSP, v4 with migrations) + SQLite **FTS4** |
| Messaging | Android `SmsManager` + `com.klinkerapps:android-smsmms:5.2.6` |
| On-Device AI | MediaPipe `tasks-genai:0.10.35` (optional Qwen 2.5 0.5B / 1.5B `.task`) + rule-based intent generator |
| Background & Prefs | WorkManager `2.10.0`, DataStore Preferences `1.1.1` |
| Networking | `HttpURLConnection` + `org.json` (zero HTTP client libraries) |
| CI/CD | GitHub Actions — unit tests, debug build, signed release APK, automated publish on tags |

---

## Build from Source

Requires **JDK 17**, **Android SDK (API 35)**, and **Gradle 8.10.2** (the repo does not commit `gradlew`):

```sh
git clone https://github.com/Sayan201/NexText.git
cd NexText
gradle --no-daemon testDebugUnitTest   # Runs KSP + unit tests
gradle --no-daemon assembleDebug       # Outputs app/build/outputs/apk/debug/app-debug.apk
```

See [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines and [AGENTS.md](AGENTS.md) for the codebase map.

---

## FAQ

<details>
<summary><b>Does NexText send my messages or OTPs anywhere?</b></summary>
<br/>
No. All parsing, search, and optional AI inference run locally on your device. Network traffic is strictly limited to anonymous GitHub release checks, user-initiated APK downloads, and opt-in static model downloads.
</details>

<details>
<summary><b>Is NexText good for Indian bank SMS and DLT headers?</b></summary>
<br/>
Yes. It classifies Indian DLT headers, separates Promotions and Spam, extracts 4–8 digit OTPs, tracks UPI/card/ATM spends in INR (plus USD, EUR, GBP), and captures bills, recharges, and IRCTC PNRs.
</details>

<details>
<summary><b>Do I need to download an AI model to use quick replies?</b></summary>
<br/>
No. Instant rule-based replies in English, Bengali, and Hindi (plus Banglish and Hinglish) work out of the box with no download. Optional Qwen 2.5 models only enable richer offline LLM generation.
</details>

<details>
<summary><b>Can I block update checks or use NexText without Google?</b></summary>
<br/>
Yes. Block <code>api.github.com</code> at your DNS/firewall to silence update checks, and use local JSON Export / Restore instead of Google Drive backup.
</details>

<details>
<summary><b>Can I switch away from the purple theme or liquid glass UI?</b></summary>
<br/>
Yes. Pick any of 6 accents (Purple, Blue, Green, Rose, Cyan, Amber), Dark/Light/System mode, 10 built-in wallpapers or your own photo, or enable <b>Strict Material 3</b> in Settings.
</details>

<details>
<summary><b>Will installing an update wipe my messages?</b></summary>
<br/>
No. Every release is signed with the same key and installs in-place, preserving messages, preferences, and Drive backup links.
</details>

---

## Contributing & License

Contributions, bug reports, and parser improvements are welcome! Check [CONTRIBUTING.md](CONTRIBUTING.md) or open an [issue](https://github.com/Sayan201/NexText/issues).

Copyright © 2026 **Sayan Chakraborty** · Released under the **[MIT License](LICENSE)**.

<div align="center">

<br/>

**[⭐ Star NexText](https://github.com/Sayan201/NexText)** &nbsp;•&nbsp;
**[⬇ Download](https://github.com/Sayan201/NexText/releases/latest)** &nbsp;•&nbsp;
**[🌐 Website](https://sayan201.github.io/NexText/)** &nbsp;•&nbsp;
**[🐛 Issues](https://github.com/Sayan201/NexText/issues)**

</div>
