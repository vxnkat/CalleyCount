<div align="center">

<img src="docs/icon.png" width="120" alt="Calley Count icon">

# Calley Count

**Your events, countdowns and calendar with stickers, in a fast, native Android app.**  
No account. No ads. No internet permission. One small APK.

<p><img src="https://img.shields.io/badge/release-v1.0.1--Premium-2F63F2?style=flat-square&labelColor=6B7280" alt="release v1.0.1-Premium"> <img src="https://img.shields.io/badge/platform-Android%208.0%2B-2F63F2?style=flat-square&labelColor=6B7280" alt="platform Android 8.0+"> <img src="https://img.shields.io/badge/internet-not%20needed-2F63F2?style=flat-square&labelColor=6B7280" alt="internet not needed"> <img src="https://img.shields.io/badge/license-GPL--3.0-2F63F2?style=flat-square&labelColor=6B7280" alt="license GPL-3.0"> <img src="https://img.shields.io/badge/built%20with-Kotlin%20%2B%20Compose-2F63F2?style=flat-square&labelColor=6B7280" alt="built with Kotlin + Compose"></p>

</div>

---

## What is Calley Count?

Calley Count keeps track of the dates that matter. Add events with reminders, count the days since or until a date, and see everything on a built-in calendar where you can stick your own stickers on any day. It works completely offline.

## What is new in v1.0.1-Premium

- **Notification control.** Choose for each event whether it notifies you, when, how many times and how often. One bell at the top right turns every reminder on or off.
- **Full-screen calendar.** Big bordered date boxes with your events inside. Swipe up to read the day details, swipe down for the full month again.
- **Notes and favourites.** A Notes tab, and a star on events, counters and notes that collects them in Favourites.
- **New look.** A deep blue background with a soft glow, a new blue line logo and faster animations.
- **Fixed.** The + button and its close button no longer jump to the left.

## Features

| | |
| --- | --- |
| **Private by design** | Everything stays inside the app's own storage. Nothing is uploaded, and the app has **no internet permission**. |
| **Event tracker** | A timeline of your events with a time or all day, a category, an emoji and a note. |
| **Event notifier** | Pick when it rings (at the time or minutes, hours or days before), how many times and how often. Reminders come back after a restart. |
| **Bell** | See every coming alert, switch single ones off, or pause all reminders at the top right. |
| **Days count up** | See how many days have passed since a date. |
| **Days count down** | See how many days are left until a date. Repeat it every week, month or year. |
| **Built-in calendar** | Month and year views, with dots on days that have events. |
| **Days, months and years** | Tap any date to see it as years, months and days from today. |
| **Custom stickers** | Stick an emoji or a picture from your gallery on any date. |
| **Notes** | Write notes inside the app. |
| **Favourites** | Star events, counters and notes to find them in one place. |
| **Floating bottom bar** | Five tabs and a round + button that opens a menu of quick actions. |
| **Looks good** | System, Light and Dark themes, a deep blue design, and an About page. |
| **Backup and restore** | Export everything to one file and import it later. |
| **Check for updates** | A row in Settings and About that opens the Releases page. |
| **App tour** | New users get a short guide with a Skip button. |

## Install

1. Open the **Releases** page of this repository and download **CalleyCount-vX.Y.Z.apk**.
2. Open the file on your phone. If Android asks, allow installs from your browser or file manager.
3. Open **Calley Count** and add your first event.

> **Updating?** Just open the new APK. It installs over the old app and keeps all your data, because every release is signed with the same key.

## Build it yourself

You need JDK 17 or newer and the Android SDK, or just open the folder in Android Studio.

```bash
./gradlew :app:assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

To publish on GitHub, add four repository secrets (*Settings > Secrets and variables > Actions*): `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. Then run *Actions > Build APK* and type a tag such as `v1.0.0`. Always sign with the same key. The version comes from the tag.

## Privacy

Calley Count has no internet permission, no analytics and no accounts. Your data stays in the app's private storage on your phone. Backups go only where you save them.

## Support the project

If Calley Count is useful to you, you can buy me a coffee from *Settings > Buy me a coffee* inside the app. It shows a QR you can scan with any UPI app.

## Credits & license

Designed and developed by **VXNKAT** ([@vxnkat](https://github.com/vxnkat)).  
Released under the **GNU GPL v3** (see `LICENSE`).

Based on the feature set of [CountAway](https://github.com/santirodriguez/CountAway) (Apache 2.0), see `NOTICE.md`. Built with Jetpack Compose and Material 3, [Phosphor Icons](https://phosphoricons.com) (MIT), [ZXing](https://github.com/zxing/zxing) (Apache 2.0) and the Poppins font (SIL Open Font License).
