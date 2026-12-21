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

- **Notification control.** Choose whether each event sends notifications, when they arrive, how many times they repeat and how often.
- **Full-screen calendar.** Bigger bordered date boxes with improved visibility. Swipe up to view day details and swipe down to return to the full month.
- **Notes and favourites.** A dedicated Notes tab and a star system for collecting your favourite events, counters and notes.
- **New look.** A deep blue background with a soft glow, an updated blue-line logo and smoother, faster animations.
- **Improved reminders.** A notification bell at the top right lets you view upcoming alerts and control individual reminders or pause them all.
- **Fixed.** The floating + button and its close button now stay correctly positioned when opening and closing the action menu.

## Features

| | |
| --- | --- |
| **Private by design** | Everything stays inside the app's own storage. Nothing is uploaded, and the app has **no internet permission**. |
| **Event tracker** | A timeline of your events with a time or all day, a category, an emoji and a note. |
| **Event notifier** | Pick when it rings (at the event time or minutes, hours or days before), how many times and how often. Reminders come back after a restart. |
| **Notification bell** | See upcoming alerts, switch individual reminders off or pause all notifications from one place. |
| **Days count up** | See how many days have passed since a date. |
| **Days count down** | See how many days are left until a date. Repeat it every week, month or year. |
| **Built-in calendar** | Month and year views, with dots on days that have events and improved date visibility. |
| **Days, months and years** | Tap any date to see it as years, months and days from today. |
| **Custom stickers** | Stick an emoji or a picture from your gallery on any date. |
| **Notes** | Write and manage your personal notes inside the app. |
| **Favourites** | Star events, counters and notes to find them together in one place. |
| **Floating bottom bar** | Five tabs and a round + button that opens a menu of quick actions. |
| **Looks good** | System, Light and Dark themes, a deep blue design, and an About page. |
| **Backup and restore** | Export everything to one file and import it later. |
| **Check for updates** | A row in Settings and About that opens the Releases page. |
| **App tour** | New users get a short guide with a Skip button. |

## Install

1. Open the **Releases** page of this repository and download **CalleyCount-v1.0.1-Premium.apk**.
2. Open the file on your phone. If Android asks, allow installs from your browser or file manager.
3. Open **Calley Count** and add your first event.

> **Updating?** Just open the new APK. It installs over the old app and keeps all your data, because every release is signed with the same key.

## Build it yourself

You need JDK 17 or newer and the Android SDK, or just open the folder in Android Studio.

```bash
./gradlew :app:assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

To publish on GitHub, add four repository secrets (*Settings > Secrets and variables > Actions*): `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`. Then run *Actions > Build APK* and type a tag such as `v1.0.1`. Always sign with the same key. The version comes from the tag.

## Privacy

Calley Count has no internet permission, no analytics and no accounts. Your data stays in the app's private storage on your phone. Backups go only where you save them.

## Support the project

If Calley Count is useful to you, you can buy me a coffee from *Settings > Buy me a coffee* inside the app. It shows a QR you can scan with any UPI app.

## Developer

<div align="center">

<a href="https://github.com/vxnkat">
  <img src="https://github.com/vxnkat.png" width="110" alt="Vxnkat GitHub avatar">
</a>

### Vxnkat

**Independent Developer · Android & Full-Stack Development**

Building digital experiences with a focus on privacy, functionality and thoughtful design.

[GitHub Profile](https://github.com/vxnkat) · [GitHub Projects](https://github.com/vxnkat?tab=repositories)

*Designed, customised and maintained by Vxnkat.*

</div>

## Credits & license

- **Original project:** [CalleyCount](https://github.com/vxnkat/CalleyCount)
- **Developer:** [Vxnkat](https://github.com/vxnkat)
- **License:** **GNU GPL v3** (see `LICENSE`).

Based on the feature set of [CountAway](https://github.com/santirodriguez/CountAway) (Apache 2.0), see `NOTICE.md`. Built with Jetpack Compose and Material 3, [Phosphor Icons](https://phosphoricons.com) (MIT), [ZXing](https://github.com/zxing/zxing) (Apache 2.0) and the Poppins font (SIL Open Font License).

---

<div align="center">

**Calley Count**

*Less noise. More clarity. Complete privacy.*

Made with care by **[Vxnkat](https://github.com/vxnkat)**.

</div>
