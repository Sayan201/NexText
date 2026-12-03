<div align="center">

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:A855F7,100:0A0F12&height=220&section=header&text=NexText&fontSize=78&fontColor=ffffff&animation=fadeIn&fontAlignY=38&desc=Your%20inbox%2C%20finally%20intelligent.&descAlignY=60&descSize=20" />

### A privacy-first SMS organizer that reads your messages like a person would — on your phone, never on a server

<img src="https://readme-typing-svg.demolab.com?font=Fira+Code&size=21&pause=1200&color=A855F7&center=true&vCenter=true&width=760&lines=Sorts+every+SMS+into+Personal%2C+Transactions%2C+Promos%2C+Spam;Pulls+OTPs+out+with+a+one-tap+copy;Turns+bank+SMS+into+a+live+passbook;Finds+bills%2C+EMIs%2CPNRs+and+deliveries;Drafts+replies+on-device+in+English%2C+Bengali+and+Hindi;Updates+itself+straight+from+GitHub+Releases" alt="Typing SVG" />

<br/>

[![Latest Release](https://img.shields.io/github/v/release/Sayan201/NexText?style=for-the-badge&label=Release&color=A855F7&logo=github&logoColor=white)](https://github.com/Sayan201/NexText/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Sayan201/NexText/total?style=for-the-badge&color=A855F7&logo=android&logoColor=white)](https://github.com/Sayan201/NexText/releases)
[![Stars](https://img.shields.io/github/stars/Sayan201/NexText?style=for-the-badge&color=A855F7&logo=github&logoColor=white)](https://github.com/Sayan201/NexText/stargazers)
[![Forks](https://img.shields.io/github/forks/Sayan201/NexText?style=for-the-badge&color=A855F7&logo=github&logoColor=white)](https://github.com/Sayan201/NexText/network/members)
[![License](https://img.shields.io/github/license/Sayan201/NexText?style=for-the-badge&color=A855F7)](LICENSE)
[![Issues](https://img.shields.io/github/issues/Sayan201/NexText?style=for-the-badge&color=A855F7&logo=github&logoColor=white)](https://github.com/Sayan201/NexText/issues)

<br/>

![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)
![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
![On-device AI](https://img.shields.io/badge/AI-on--device%20%C2%B7%20MediaPipe-A855F7?style=for-the-badge&logo=google&logoColor=white)
![No accounts](https://img.shields.io/badge/accounts-none-A855F7?style=for-the-badge&logo=shield&logoColor=white)
![No analytics](https://img.shields.io/badge/analytics-none-A855F7?style=for-the-badge&logo=datadog&logoColor=white)

<br/>

<a href="https://github.com/Sayan201/NexText/releases/latest">
  <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F_DOWNLOAD_NEXTEXT-A855F7?style=for-the-badge&logo=android&logoColor=white&labelColor=0A0F12" alt="Download NexText" height="44"/>
</a>
&nbsp;
<a href="#-screenshots">
  <img src="https://img.shields.io/badge/%F0%9F%93%B8_SEE_IT_RUNNING-A855F7?style=for-the-badge&logo=android&logoColor=0A0F12" alt="See it running — screenshots" height="44"/>
</a>

<br/><br/>

<p align="center">
  <a href="#-overview"><b>Overview</b></a> ·
  <a href="#-screenshots"><b>Screenshots</b></a> ·
  <a href="#-features"><b>Features</b></a> ·
  <a href="#-privacy--network"><b>Privacy</b></a> ·
  <a href="#-google-drive-backup"><b>Drive Backup</b></a> ·
  <a href="#-download"><b>Download</b></a> ·
  <a href="#-tech-stack"><b>Tech Stack</b></a> ·
  <a href="#-faq"><b>FAQ</b></a> ·
  <a href="#-license"><b>License</b></a>
</p>

<img width="100%" src="https://capsule-render.vercel.app/api?type=rect&color=0:A855F7,100:0A0F12&height=3" />

</div>

## 🔭 Overview

**NexText** is a full replacement for your default SMS app — one that actually understands what lands in your inbox.

Banks send you a debit. NexText logs it in a passbook. A courier texts a tracking number. NexText files it under trips and deliveries. A bank reminds you about a card bill. NexText puts it in reminders with the amount and due date. An OTP arrives. NexText lifts the code out and hands you a copy button before you even open the thread. Someone asks where you are. NexText has three replies ready before you touch the keyboard.

Every message is parsed **on the device**. There is no account, no sync server, no analytics SDK, and no crash reporter. The network is used for exactly three things: the GitHub update check, the APK download, and — only if you ask for it — a one-time download of an optional local AI model. Messages, contacts and parsed data never leave the phone.

> [!NOTE]
> **Your messages never leave your phone.** Categorization, OTP extraction, transaction parsing, reminders, quick replies and search are local Kotlin. The optional language model runs on the CPU through MediaPipe and never opens a socket. The update check sends no message content, no identifiers and no telemetry — it is a `GET` for a public release tag.

<div align="center">

| 💬 Organize | 🔐 Extract | 💸 Track | ⏰ Remember | ✨ Reply | ☁️ Back up |
|:---:|:---:|:---:|:---:|:---:|:---:|
| Every thread, sorted | OTPs, one tap | Spend, live | Bills & deliveries | On-device, 3 languages | One file, no stacking |

</div>

---

## 📸 Screenshots

<div align="center">

<table>
<tr>
<td align="center">
<img src="docs/screenshots/inbox-messages.jpg" width="205" alt="Inbox"/>
<br/><b>💬 Inbox</b>
<br/><sub>Personal · Transactions · Promotions · Spam · Starred</sub>
</td>
<td align="center">
<img src="docs/screenshots/thread-banking.jpg" width="205" alt="Banking thread"/>
<br/><b>🏦 Banking thread</b>
<br/><sub>Amount, account and channel parsed into a card</sub>
</td>
<td align="center">
<img src="docs/screenshots/thread-otp.jpg" width="205" alt="OTP thread"/>
<br/><b>🔐 OTP thread</b>
<br/><sub>Code lifted out, one-tap COPY</sub>
</td>
</tr>
<tr>
<td align="center">
<img src="docs/screenshots/thread-quick-replies.jpg" width="205" alt="Quick replies"/>
<br/><b>✨ Quick replies</b>
<br/><sub>On-device suggestions above the composer</sub>
</td>
<td align="center">
<img src="docs/screenshots/reminders-trips.jpg" width="205" alt="Reminders &amp; Trips"/>
<br/><b>⏰ Reminders &amp; Trips</b>
<br/><sub>Bills, dues and orders with dates and amounts</sub>
</td>
<td align="center">
<img src="docs/screenshots/passbook.jpg" width="205" alt="Passbook &amp; Expenses"/>
<br/><b>💸 Passbook</b>
<br/><sub>Monthly spend, accounts, categories</sub>
</td>
</tr>
<tr>
<td align="center">
<img src="docs/screenshots/inbox-promotions.jpg" width="205" alt="Promotions tab"/>
<br/><b>🚫 Spam &amp; Promos</b>
<br/><sub>Sorted tabs, auto-detected spam</sub>
</td>
<td align="center">
<img src="docs/screenshots/settings-ai.jpg" width="205" alt="Quick replies &amp; AI settings"/>
<br/><b>🤖 Quick replies &amp; AI</b>
<br/><sub>Instant pills, or an optional local model</sub>
</td>
<td align="center">
<img src="docs/screenshots/settings-wallpaper.jpg" width="205" alt="Wallpaper picker"/>
<br/><b>🖼️ Wallpaper</b>
<br/><sub>App and message box, separately, with dim</sub>
</td>
</tr>
<tr>
<td align="center">
<img src="docs/screenshots/settings-theme.jpg" width="205" alt="Theme settings"/>
<br/><b>🎨 Theme</b>
<br/><sub>Dark · Light · System, five accents, M3 mode</sub>
</td>
<td align="center">
<img src="docs/screenshots/inbox-amoled.jpg" width="205" alt="AMOLED inbox"/>
<br/><b>🖤 AMOLED</b>
<br/><sub>True black, no wallpaper, no glass</sub>
</td>
<td align="center">
<a href="https://github.com/Sayan201/NexText/releases/latest">
<img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F_DOWNLOAD-A855F7?style=for-the-badge&logo=android&logoColor=white&labelColor=0A0F12" alt="Download NexText"/>
</a>
<br/><b>v1.6.14</b>
<br/><sub>Android 8.0+ · 32 MB</sub>
</td>
</tr>
</table>

<br/>

<a href="#-privacy--network"><img src="https://img.shields.io/badge/network-updates%20%2B%20optional%20AI%20model-A855F7?style=flat-square&labelColor=0A0F12" alt="Network used for updates and an optional model download"/></a>
<br/>
<sub>every request is listed below — no exceptions</sub>

</div>

---

## ✨ Features

### 💬 A messaging app that sorts itself

<table>
<tr>
<td width="50%" valign="top">

**Smart on-device categorization**

Every message is classified into **Personal**, **Transactions**, **Promotions** or **Spam** — including Indian DLT headers like `AD-HDFCBK`, `VK-SBIINB`, `AX-AXISBK`. Spam gets its own tab and is detected without a blocklist, using sender shape and message signals. Override any sender by hand, block the ones you never want to see, star the ones you do.

</td>
<td width="50%" valign="top">

**1-tap OTP copy**

Detects 4–8 digit verification codes, adds a **Copy OTP** button straight in the notification shade and inline in the thread, and can auto-delete old OTPs after 24 hours.

</td>
</tr>
<tr>
<td valign="top">

**Notifications that act**

Copy OTP, **direct reply**, mark read, or delete — right from the shade. Tapping a notification opens that exact conversation, not the inbox.

</td>
<td valign="top">

**Full-text search, offline**

SQLite FTS4 indexing across every message. Search is instant and never phones home.

</td>
</tr>
</table>

### 🤖 Quick replies & on-device AI

Two layers, both local.

- **Instant layer** — `QuickReplyGenerator` reads the incoming message for intent (location, ETA, call, plans, thanks, payment, greeting, acknowledgement) in English, Bengali and Hindi, including Banglish and Hinglish, then offers up to five ready replies above the composer. No model, no download, works on any device.
- **Optional model layer** — download a quantised Qwen 2.5 instruct model — **0.5B (521 MB)** for speed or **1.5B (1.49 GB)** for accuracy — and NexText generates replies for the actual conversation instead of picking from a list. Runs on the CPU through MediaPipe `tasks-genai`, fully offline; inference never opens a socket.
- **Bring your own** — side-load any `.task` or `.litertlm` file from storage.
- **Language control** — Auto / English / বাংলা / हिन्दी, and the whole feature can be switched off.

### 📷 Photos, scheduling & message rules

- **Send photos over MMS** — pick an image and it goes out as a multimedia message; the draft chip and the sent bubble render the same app-private copy. Requires the default-SMS role.
- **Scheduled SMS** — hold a text message for later through WorkManager; it sends even if the app is killed. Photos cannot be scheduled yet, and the composer says so rather than silently dropping the attachment.
- **Blocked numbers** — its own screen, reachable from the inbox overflow menu and from Settings.
- **Message rules** — auto-delete OTPs after a set window, plus per-sender category overrides and starring.

### 🖼️ Wallpapers

- **Twelve presets** — None, Cosmic, Horizon, Meteors, Milky Way, Midnight and Valley for dark, plus Sculpt, Origami, Pearl and Ocean for light
- **Two surfaces, chosen independently** — the app background and the message box each take their own wallpaper
- **Per-theme choices** — dark and light keep separate wallpapers instead of one setting forced on both
- **Dim / readability slider** — 45 % by default, so text stays legible over a bright sky
- **Custom photo** — any image from storage
- **Off under strict Material 3 mode**, where surfaces follow Material You instead

### 💸 Passbook & expense tracker

NexText reads the numbers out of bank SMS and builds a live picture of your money:

- **Multi-currency** — INR (`₹`/`Rs.`), USD, EUR, GBP
- **Every channel** — UPI, card spends, ATM withdrawals, transfers
- **Account awareness** — last-4 digits and available balance
- **Monthly dashboard** — spent vs credited, spend by category, per-account transaction counts
- **Filterable ledger** — All / Debits / Credits / UPI / Cards
- **Editable entries** — correct a parsed amount with the pencil on any row, or reset a balance to zero
- **Full SMS on demand** — every parsed card keeps the original message one tap away

### ⏰ Reminders, trips & deliveries

Bills, EMIs, recharges, IRCTC PNRs, flight bookings and courier updates are extracted automatically and split into **Bills & Reminders** and **Trips & Orders**, each with a live count. Every row carries its due date, its amount when the parser found one, and two actions: arm a notification, or delete it. Anything the parser misses, you can add by hand with the compose button.

### 🔄 Updates without a store

NexText updates itself from GitHub Releases:

- On launch it asks GitHub for the latest release tag (silent, 8-second timeout, fails quietly offline)
- If the tag is newer than the installed version, a flyout shows the release notes and a download button
- The APK downloads to cache with a progress bar, then hands off to Android's package installer
- If **Install unknown apps** isn't granted for NexText, the app opens that settings screen first
- **Don't show again** dismisses that specific version — an **Update** capsule stays in the inbox header until you take it

No store review queue, no staged rollout, no waiting. [Full network details below](#-privacy--network).

### 🫧 Liquid Glass design

- Translucent floating bottom capsule with **real refraction** — AGSL shaders and `GraphicsLayer` backdrop sampling, not a blur overlay
- **Liquid Glass indicator** that lifts out of the capsule as a flat slab on every switch, refracts the capsule and its labels, then settles back on landing
- **Morphing lens** — the tab icon lerps colour and scale as the droplet travels instead of snapping
- **One glass recipe everywhere** — flyout menus, press-and-hold menus, the attach sheet and every Settings dialog share the capsule's optics: milky body, top film highlight, accent glow at the leading edge, double-band bevel rim
- **Menus pop from the edge you pressed** — the pane's transform origin sits on the pressed edge and the whole burst is one spring, overshooting and settling instead of scaling out of its centre
- **Frost** control instead of opacity — slide from crystal clear to heavy frost without ever tinting the glass black
- **Size and style controls** for the glass bar: height, width, tab spacing, frost and rim. Defaults ship at 100 % height, 100 % width, 5 dp spacing, 50 % frost, 0 % rim
- Spring-driven tab transitions and outward glass magnification on touch
- **Swap menu bar positions** for left- or right-handed reach
- Glass is disabled in **strict Material 3 mode**, where surfaces and menus follow Material You

### 🟣 Purple by default

The accent is the theme. Pick a swatch and the whole app follows — buttons, selected chips, unread badges, progress bars, the top ambient glow, the navigation capsule, and the filled surfaces behind them.

- **Purple** is the default; **Blue**, **Green**, **Rose** and **Cyan** are one tap away
- **Dark**, **Light** and **System Default** — Dark is the true-black AMOLED scheme, Light is generated from the same swatch rather than a fixed palette
- Bright swatches are darkened slightly in Light so the accent stays readable as text on white, while Dark keeps the raw colour
- Gradient behaviour is identical in both modes, so switching modes never changes which pair of colours you are looking at
- Optional **strict Material 3** mode replaces the NexText AMOLED surfaces, wallpapers and glass with Material You while keeping your accent

### ☁️ Backup that behaves

One file in your Google Drive, overwritten on a schedule. No timestamped pile, no manual cleanup. [Full details below](#-google-drive-backup).

---

## 🔐 Privacy & network

NexText is not "offline" any more — it updates itself from GitHub, and it can download an optional language model if you ask it to. So here is the exact list of everything that touches the network, with no marketing gloss.

### What stays on the device

| Data | Where it lives |
|---|---|
| Every SMS and MMS body | Android's SMS database + NexText's Room database, on the phone |
| Sender names, categories, overrides, blocklists | Room database, on the phone |
| Extracted OTPs, transactions, balances, reminders | Room database, on the phone |
| Quick-reply history and generated drafts | Room database, on the phone |
| Downloaded AI model, if any | App-private storage, on the phone |
| Search index | SQLite FTS4, on the phone |
| Preferences, linked Drive folder URI | DataStore, on the phone |

Nothing in that table is uploaded. There is no account to sign into, no device ID, no advertising ID, and no analytics or crash-reporting dependency in the build.

### Every network request the app can make

| Request | When | What it carries |
|---|---|---|
| `GET https://api.github.com/repos/Sayan201/NexText/releases/latest` | App launch, and when you tap **Check for updates** | Nothing but the HTTP request itself. No version, no device info, no ID. GitHub sees your IP and the `NexText-Android` user agent, like any web request. |
| `GET` on the release APK URL | Only when you tap **Download & install** | Same — an anonymous download of a public file |
| `GET https://huggingface.co/litert-community/…/*.task` | **Only** when you tap a model download button in Settings | An anonymous download of a public model file (521 MB or 1.49 GB). No prompt, no message and no identifier is sent — the URL is static. |
| Drive document write | On the backup schedule | **Not NexText's network code.** The bytes go to a folder through Android's Storage Access Framework and the Google Drive app performs the upload |

That is the complete list. If you never download a model, the only host the app talks to is `api.github.com` — block it at the DNS or firewall level and the app still works exactly as before; the launch check fails silently and manual checks report "could not check for updates".

### What the model download is not

- It is **opt-in**. Nothing downloads until you press a button, and the app ships with zero model bytes inside the APK
- It is **not inference traffic**. Once the file is on disk, `LlmInference` runs on the CPU with no socket open — airplane mode generates replies just as well
- It carries **no prompt, no message and no device data** — a plain `GET` for a static file on `huggingface.co`
- You can skip it entirely and keep the instant, rule-based replies, which need no model at all

### What the update check does not do

- It does not send your version, your messages, your contacts, or any identifier
- It does not run in the background — no WorkManager job, no periodic ping. It fires when the app opens and when you ask
- It does not download anything until you press the button
- It cannot install a build signed with a different key: Android's package installer rejects signature mismatches, so a tampered APK fails at install time

### Permissions, in plain language

| Permission | Why |
|---|---|
| `READ_SMS`, `WRITE_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `RECEIVE_MMS`, `RECEIVE_WAP_PUSH` | Being a default SMS app — reading, sending, receiving, MMS |
| `READ_CONTACTS` | Names on threads and the compose screen |
| `READ_PHONE_STATE` | Dual-SIM detection |
| `POST_NOTIFICATIONS`, `VIBRATE` | Message, OTP and reminder notifications |
| `RECEIVE_BOOT_COMPLETED` | Reschedule reminders and the backup worker after a reboot |
| `INTERNET` | The GitHub update check, the APK download, and — only when you tap the button — the optional AI model download |
| `REQUEST_INSTALL_PACKAGES` | Handing a downloaded update to the package installer |

---

## ☁️ Google Drive Backup

NexText writes its backup through Android's **Storage Access Framework**, not the Google Drive REST API. The Google Drive app performs the upload, so NexText needs no OAuth client, no Cloud project and no API key.

### How it works

1. **Settings → Backup & restore → Choose Drive folder.**
2. The system folder picker opens. Switch to the Google account you want in its drawer, then pick or create a folder — for example `NexText Backups`.
3. NexText calls `takePersistableUriPermission` and stores the folder URI. That URI *is* the account binding: every later backup goes to the folder under whichever account you selected. If that account is signed out of the phone, the write fails or queues in the Drive app — it never silently lands in another account.
4. Each run serializes the database to bytes **in memory** and writes them into a single document, `nextext-backup.json`, using `openOutputStream(doc, "wt")`. Truncate-and-write means the previous backup is replaced, not appended.

### Guarantees and limits

| Property | Behavior |
|---|---|
| Local copies | **None.** The backup is built in memory; no cache file is created. Legacy `files/auto_backups/` is deleted on the next worker run. |
| Drive copies | **One.** The same `nextext-backup.json` is overwritten each run. |
| Schedule | WorkManager periodic work — 1 / 7 / 30 days — with exponential backoff, surviving reboot. |
| Immediate run | Linking a folder while a schedule is active fires one backup right away. |
| System backup toggle | **Irrelevant.** Android Auto Backup is a separate 25 MB system snapshot; this path does not use it. |
| Server confirmation | **None.** The app confirms the bytes were written to the provider, not that Google received them. |
| Requirements | The Google Drive app must be installed and the folder grant must still be valid. |
| Account change | Unlink, then pick a folder again. The app cannot enumerate accounts or query which one owns a URI. |

### Restoring

**Restore** reads `nextext-backup.json` from the linked folder and merges blocked senders, category overrides, messages and reminders — exactly like the local SAF restore. Local **Export / Restore** to any document provider is still there for people who don't want Drive at all.

### If an upload fails

| Failure | What happens |
|---|---|
| Grant revoked (Drive data cleared, app uninstalled, permission removed) | The write throws, the link is cleared automatically, and Settings asks for a folder again. |
| Account signed out / offline | WorkManager retries with exponential backoff; the link is kept. |
| Folder deleted | The next run recreates the document if the grant survives, otherwise the link is dropped. |

### Why the Drive path needs no network code

The Drive app holds the network access and the OAuth session. NexText only writes a document through a `ContentProvider` — the same mechanism used to save to a local file. The trade-off is that the backup file is visible in your Drive, and there is no programmatic account picker or hidden app-data folder (those require the Drive REST API with `drive.appdata`).

---

## ⬇️ Download

Get the latest build from the **[Releases page](https://github.com/Sayan201/NexText/releases/latest)**.

<div align="center">

| APK | What it is |
|---|---|
| 🟢 `app-release.apk` | Signed, minified release build — **the only asset on every release** (~32 MB) |

Every release carries exactly one APK. Debug builds stay in the Actions tab as workflow artifacts and are never attached to a release: a debug APK is signed with a different key, so an in-app update that landed on it would fail to install.

The APK is large because it bundles the MediaPipe `tasks-genai` runtime and its native libraries. No model weights are inside — those are downloaded separately, and only if you want them.

</div>

> [!TIP]
> Install once from the APK, and every later version arrives in-app: **Settings → Check for updates**, or the **Update** capsule in the inbox header.
>
> Requires **Android 8.0 (API 26)** or newer. Set NexText as your default SMS app to receive and send messages. Updates install over the top and keep your data — Android only accepts them because every release is signed with the same key.

---

## 🛠 Tech Stack

<div align="center">

<img src="https://skillicons.dev/icons?i=kotlin,androidstudio,gradle,git,github" alt="Tech Stack"/>

<br/><br/>

| Layer | What's used |
|---|---|
| **Language** | Kotlin 2.0, Coroutines + Flow |
| **UI** | Jetpack Compose, Material 3, Haze blur, custom AGSL refraction shaders |
| **Database** | Room (v4, with migrations) + SQLite **FTS4** full-text search |
| **Messaging** | Android `SmsManager` for text; `com.klinkerapps:android-smsmms` (`Transaction`) for MMS send |
| **On-device AI** | MediaPipe `tasks-genai` (`LlmInference`, CPU) + a rule-based intent generator; optional Qwen 2.5 0.5B / 1.5B `.task` models |
| **Background work** | WorkManager (reminders, OTP cleanup, scheduled SMS, Drive backup) |
| **Preferences** | Jetpack DataStore |
| **Networking** | `HttpURLConnection` + `org.json` — no HTTP client dependency; update checks in `update/AppUpdater.kt`, model downloads in `ai/LocalLlmManager.kt` |
| **Updates** | GitHub Releases API → APK download → `FileProvider` → Android package installer |
| **CI/CD** | GitHub Actions — tests, debug APK, signed release APK, then a separate publish job that only runs when the build is green |

</div>

---

## 🧱 Building

### GitHub Actions (recommended)

Every push to `main` runs `testDebugUnitTest` and builds the debug APK. Pushing a version tag (e.g. `v1.6.14`) also builds the **signed release APK** and publishes a GitHub Release — which is exactly what the in-app updater looks for.

The workflow checks one thing before it compiles: **the tag must equal `versionName`** in `app/build.gradle.kts`. A mismatch fails in seconds with a readable annotation instead of publishing an APK that reports a different version than its tag. Both `v1.6.14` and `1.6.14` are accepted.

Publishing lives in its own job, so a red test or a compile error shows up as `Publish GitHub Release — skipped` rather than a tag with no release and no explanation. To rebuild an existing tag without bumping the version:

```bash
gh workflow run build.yml -f tag=v1.6.14
```

### Local Gradle

```bash
gradle testDebugUnitTest assembleDebug
```

Release builds need the keystore environment variables used by the workflow:

```bash
export KEYSTORE_FILE=/path/to/release.jks
export KEYSTORE_PASSWORD=...
export KEY_ALIAS=...
export KEY_PASSWORD=...
gradle assembleRelease
```

> [!IMPORTANT]
> The updater accepts `app-release.apk` (the asset every release carries) or the legacy `app-github-release.apk`, and ignores any other `.apk` on the release. Keep every release signed with the same keystore — otherwise installed copies will refuse the update.

---

## ❓ FAQ

<details>
<summary><b>Does NexText send my messages anywhere?</b></summary>
<br/>
No. Messages are parsed on the device and stored in a local database. Network access is limited to the GitHub release check, the APK download when you tap update, and — only if you ask for it — the optional AI model file. None of them carry message content, device identifiers or telemetry.
</details>

<details>
<summary><b>Why does it need the INTERNET permission now?</b></summary>
<br/>
So it can update itself from GitHub instead of waiting on a store, and so you can optionally download an AI model. That permission is used by two files — <code>update/AppUpdater.kt</code> for the release check and APK, and <code>ai/LocalLlmManager.kt</code> for the model file. Nothing else in the app opens a connection.
</details>

<details>
<summary><b>Does the AI send my messages anywhere?</b></summary>
<br/>
No. Inference runs on the phone's CPU through MediaPipe <code>LlmInference</code>, with no socket open — airplane mode works. The only AI-related network request is the one-time model download, which is a plain <code>GET</code> for a static public file: no prompt, no message and no identifier goes with it. Skip the download and the rule-based instant replies still work, with no model at all.
</details>

<details>
<summary><b>Why is the APK 32 MB now?</b></summary>
<br/>
It bundles the MediaPipe <code>tasks-genai</code> runtime and its native libraries, which is what makes offline reply generation possible. No model weights are inside the APK — the 521 MB / 1.49 GB models are separate, optional downloads.
</details>

<details>
<summary><b>Do I need to download a model to get quick replies?</b></summary>
<br/>
No. The instant layer is rule-based: it reads the incoming message for intent in English, Bengali and Hindi and offers up to five replies with zero setup. The model is an upgrade for context-aware generation, not a requirement.
</details>

<details>
<summary><b>What exactly does the update check send?</b></summary>
<br/>
A plain <code>GET</code> to <code>api.github.com/repos/Sayan201/NexText/releases/latest</code>. No version, no ID, no payload. GitHub sees the request, your IP and the <code>NexText-Android</code> user agent, the same as any browser hitting a public page.
</details>

<details>
<summary><b>Can I stop it from checking?</b></summary>
<br/>
Block <code>api.github.com</code> with a DNS filter or firewall. The launch check fails silently and everything else works normally; manual checks will report that they couldn't reach GitHub.
</details>

<details>
<summary><b>How do updates install?</b></summary>
<br/>
The APK downloads into the app cache, then Android's package installer takes over. The first time, you'll be asked to allow <b>Install unknown apps</b> for NexText. Android verifies the signature against the installed copy, so an update signed with a different key is rejected.
</details>

<details>
<summary><b>Will an update wipe my messages or settings?</b></summary>
<br/>
No. It's an in-place upgrade of the same package, signed with the same key. The database, preferences and Drive folder link survive.
</details>

<details>
<summary><b>How does Drive backup work without OAuth?</b></summary>
<br/>
NexText writes a document into a folder you pick with the system folder chooser. The Google Drive app owns the network call and the account session. NexText only hands it bytes through a <code>ContentProvider</code> — the same path used to save a file locally.
</details>

<details>
<summary><b>Will backups pile up in my Drive?</b></summary>
<br/>
No. There is exactly one file, <code>nextext-backup.json</code>, and every run overwrites it. Nothing is timestamped, nothing accumulates, and nothing needs deleting.
</details>

<details>
<summary><b>Which Google account does it upload to?</b></summary>
<br/>
Whichever account you selected in the folder picker. The folder URI is bound to that account. If the account is removed from the phone, the upload fails or queues and NexText asks you to link a folder again — it will not switch to another account.
</details>

<details>
<summary><b>Do I need Android's device backup turned on?</b></summary>
<br/>
No. That toggle controls Android Auto Backup, a separate system-managed snapshot. NexText's Drive upload is independent of it and works with the toggle off.
</details>

<details>
<summary><b>What happens if I uninstall the Google Drive app?</b></summary>
<br/>
The folder grant stops resolving. NexText clears the link and shows <b>Choose Drive folder</b> again. Local JSON export/import keeps working.
</details>

<details>
<summary><b>Can I use NexText without Google at all?</b></summary>
<br/>
Yes. Leave Drive unlinked and use <b>Export Local</b> / <b>Restore Local</b> with any document provider, or no backup at all. Updates still come from GitHub, which you can block or ignore.
</details>

<details>
<summary><b>Can I change the purple theme?</b></summary>
<br/>
Yes. <b>Settings → Theme</b> has Dark, Light and System Default, plus five accents — Purple (default), Blue, Green, Rose and Cyan. The accent drives both modes: buttons, chips, badges, progress bars, the top glow and the navigation capsule. <b>Wallpaper</b> is a separate section with twelve presets and a custom-photo option. <b>Strict Material 3</b> is an optional toggle that replaces the NexText AMOLED surfaces, glass and wallpapers with Material You.
</details>

<details>
<summary><b>Is NexText free?</b></summary>
<br/>
Yes — MIT licensed, source included. See <a href="LICENSE">LICENSE</a>.
</details>

---

## 🗒️ Changelog

Full history in **[CHANGELOG.md](CHANGELOG.md)**.

**Latest — v1.6.14**

- ✨ **Quick replies, on-device** — instant intent-based pills in English, বাংলা and हिन्दी (Banglish and Hinglish included), plus optional Qwen 2.5 **0.5B (521 MB)** / **1.5B (1.49 GB)** models running through MediaPipe `tasks-genai`, and `.task` / `.litertlm` import for your own
- 🚫 **Spam is its own tab** — spam is classified on-device from sender shape and message signals, with a Spam option in the normal theme
- 🖼️ **Wallpapers** — twelve presets, the app background and the message box chosen separately, per-theme sets, a 45 % default dim slider and custom photos
- 🎨 **Strict Material 3 mode** — one toggle swaps the NexText AMOLED theme, the glass and the wallpapers for Material You
- 📷 **MMS photos** — pick an image and it goes out as a multimedia message, with the outbox result written back onto the bubble
- ⏰ **Scheduled SMS** — queue a text through WorkManager; it sends even if the app is killed
- 🚫 **Blocked numbers screen** and message rules — auto-delete OTPs, per-sender overrides
- 🫧 **Capsule-refraction flyout menus** and liquid-glass dialogs sharing the navigation capsule's recipe
- 🐛 **Fixes** — Room v4 migrations that stop the startup crash on old installs, the MMS role check, and the compile breaks across the 1.6.11–1.6.13 line

---

## 📜 License

Copyright © 2026 **Sayan Chakraborty**

NexText is released under the **[MIT License](LICENSE)**.

<div align="center">

<br/>

### NexText

*Your inbox, finally intelligent.*

<br/>

[⭐ Star the repository](https://github.com/Sayan201/NexText)
&nbsp;&nbsp;•&nbsp;&nbsp;
[⬇️ Download](https://github.com/Sayan201/NexText/releases/latest)
&nbsp;&nbsp;•&nbsp;&nbsp;
[🐛 Report an issue](https://github.com/Sayan201/NexText/issues)

<br/>

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:0A0F12,100:A855F7&height=120&section=footer" />

</div>
